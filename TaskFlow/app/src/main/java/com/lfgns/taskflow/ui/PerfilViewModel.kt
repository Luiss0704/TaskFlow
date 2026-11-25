package com.lfgns.taskflow.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lfgns.taskflow.data.BaseDeDatos
import com.lfgns.taskflow.data.EstadoTarea
import com.lfgns.taskflow.data.Perfil
import com.lfgns.taskflow.data.RepositorioPerfil
import com.lfgns.taskflow.recordatorios.ProgramadorRecordatorios
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RendimientoMateria(val nombre: String, val avance: Float)

data class EstadisticasPerfil(
    val entregadas: Int = 0,
    val activas: Int = 0,
    val rendimiento: List<RendimientoMateria> = emptyList()
)

class PerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val materiaDao = BaseDeDatos.obtener(application).materiaDao()
    private val repoPerfil = RepositorioPerfil.obtener(application)

    val perfil: StateFlow<Perfil> = repoPerfil.perfil

    val estadisticas: StateFlow<EstadisticasPerfil> =
        materiaDao.observarMateriasConTareas()
            .map { lista ->
                val tareas = lista.flatMap { it.tareas }
                EstadisticasPerfil(
                    entregadas = tareas.count { it.estado == EstadoTarea.COMPLETADA },
                    activas = tareas.count { it.estado == EstadoTarea.PENDIENTE },
                    rendimiento = lista
                        .filter { it.tareas.isNotEmpty() }
                        .map { item ->
                            val hechas = item.tareas.count { it.estado == EstadoTarea.COMPLETADA }
                            RendimientoMateria(item.materia.nombre, hechas.toFloat() / item.tareas.size)
                        }
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadisticasPerfil())

    fun guardarPerfil(nuevo: Perfil) = repoPerfil.guardar(nuevo)


    // Borra todas las materias
    fun borrarTodo() {
        viewModelScope.launch {
            val lista = materiaDao.observarMateriasConTareas().first()
            lista.flatMap { it.tareas }.forEach {
                ProgramadorRecordatorios.cancelar(getApplication(), it.idTarea)
            }
            val ids = lista.map { it.materia.idMateria }
            if (ids.isNotEmpty()) materiaDao.eliminarPorIds(ids)
        }
    }
}