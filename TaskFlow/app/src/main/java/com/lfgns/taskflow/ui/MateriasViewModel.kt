package com.lfgns.taskflow.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lfgns.taskflow.data.BaseDeDatos
import com.lfgns.taskflow.data.Categorias
import com.lfgns.taskflow.data.ColoresPersonalizados
import com.lfgns.taskflow.data.MateriaConTareas
import com.lfgns.taskflow.data.MateriaEntity
import com.lfgns.taskflow.data.RepositorioCategorias
import com.lfgns.taskflow.data.RepositorioColores
import com.lfgns.taskflow.data.RepositorioPerfil
import com.lfgns.taskflow.recordatorios.ProgramadorRecordatorios
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MateriasViewModel(application: Application) : AndroidViewModel(application) {

    private val materiaDao = BaseDeDatos.obtener(application).materiaDao()
    private val repoCategorias = RepositorioCategorias(application)
    private val repoColores = RepositorioColores(application)
    private val repoPerfil = RepositorioPerfil.obtener(application)

    // Primer nombre del usuario para el saludo
    val nombreUsuario: StateFlow<String> =
        repoPerfil.perfil
            .map { it.nombre.trim().substringBefore(" ") }
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                repoPerfil.perfil.value.nombre.trim().substringBefore(" ")
            )

    val materias: StateFlow<List<MateriaConTareas>> =
        materiaDao.observarMateriasConTareas()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())




    // ---------- Categorías ----------

    private val personalizadas = MutableStateFlow(repoCategorias.leer())

    val categoriasPersonalizadas: StateFlow<List<String>> = personalizadas

    val categorias: StateFlow<List<String>> =
        personalizadas
            .map { Categorias.predefinidas + it }
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                Categorias.predefinidas + personalizadas.value
            )

    fun agregarCategoria(nombre: String) {
        val limpio = nombre.trim()
        val actuales = personalizadas.value
        val yaHayMaximo = Categorias.predefinidas.size + actuales.size >= Categorias.MAXIMO
        val repetida = actuales.any { it.equals(limpio, ignoreCase = true) }
        if (limpio.isBlank() || yaHayMaximo || repetida) return

        val nuevas = actuales + limpio
        repoCategorias.guardar(nuevas)
        personalizadas.value = nuevas
    }

    // Cambia el nombre de una categoría y la de todas las materias que la usaban.
    fun renombrarCategoria(anterior: String, nuevo: String) {
        val limpio = nuevo.trim()
        val actuales = personalizadas.value
        val repetida = actuales.any { it != anterior && it.equals(limpio, ignoreCase = true) }
        if (limpio.isBlank() || anterior !in actuales || repetida) return

        val nuevas = actuales.map { if (it == anterior) limpio else it }
        repoCategorias.guardar(nuevas)
        personalizadas.value = nuevas
        viewModelScope.launch { materiaDao.reasignarCategoria(anterior, limpio) }
    }

    // Borra una categoría. Las materias que la usaban quedan "sin categoría"
    fun eliminarCategoria(nombre: String) {
        val actuales = personalizadas.value
        if (nombre !in actuales) return

        val nuevas = actuales - nombre
        repoCategorias.guardar(nuevas)
        personalizadas.value = nuevas
        viewModelScope.launch { materiaDao.reasignarCategoria(nombre, "") }
    }




    // ---------- Colores propios (hasta 5) ----------

    private val _coloresPersonalizados = MutableStateFlow(repoColores.leer())
    val coloresPersonalizados: StateFlow<List<String>> = _coloresPersonalizados

    fun agregarColor(hex: String) {
        val actuales = _coloresPersonalizados.value
        if (actuales.size >= ColoresPersonalizados.MAXIMO) return
        if (hex in actuales || hex in coloresMateria) return

        val nuevos = actuales + hex
        repoColores.guardar(nuevos)
        _coloresPersonalizados.value = nuevos
    }

    // Cambia un color propio y el de todas las materias que lo usaban.
    fun editarColor(anterior: String, nuevo: String) {
        val actuales = _coloresPersonalizados.value
        val repetido = nuevo in coloresMateria || actuales.any { it != anterior && it == nuevo }
        if (anterior !in actuales || repetido) return

        val nuevos = actuales.map { if (it == anterior) nuevo else it }
        repoColores.guardar(nuevos)
        _coloresPersonalizados.value = nuevos
        viewModelScope.launch { materiaDao.reasignarColor(anterior, nuevo) }
    }

    // Quita un color de la lista. Las materias que lo usaban conservan su color.
    fun eliminarColor(hex: String) {
        val actuales = _coloresPersonalizados.value
        if (hex !in actuales) return

        val nuevos = actuales - hex
        repoColores.guardar(nuevos)
        _coloresPersonalizados.value = nuevos
    }




    // ---------- Selección múltiple ----------

    private val _seleccionadas = MutableStateFlow<Set<Long>>(emptySet())
    val seleccionadas: StateFlow<Set<Long>> = _seleccionadas

    fun alternarSeleccion(idMateria: Long) {
        _seleccionadas.update { if (idMateria in it) it - idMateria else it + idMateria }
    }

    fun limpiarSeleccion() {
        _seleccionadas.value = emptySet()
    }




    // ---------- Acciones sobre la base de datos ----------

    // Insertar materia
    fun crearMateria(nombre: String, docente: String, categoria: String, colorHex: String) {
        viewModelScope.launch {
            materiaDao.insertar(
                MateriaEntity(
                    nombre = nombre,
                    docente = docente,
                    categoria = categoria,
                    colorHex = colorHex
                )
            )
        }
    }

    // Editar materia
    fun actualizarMateria(materia: MateriaEntity) {
        viewModelScope.launch { materiaDao.actualizar(materia) }
    }

    // Eliminar las materias seleccionadas
    fun eliminarSeleccionadas() {
        val ids = _seleccionadas.value.toList()
        if (ids.isEmpty()) return

        // Si se borra una tarea, el recordatorio también
        val idsTareas = materias.value
            .filter { it.materia.idMateria in ids }
            .flatMap { it.tareas }
            .map { it.idTarea }

        viewModelScope.launch {
            idsTareas.forEach { ProgramadorRecordatorios.cancelar(getApplication(), it) }
            materiaDao.eliminarPorIds(ids)
            _seleccionadas.value = emptySet()
        }
    }
}