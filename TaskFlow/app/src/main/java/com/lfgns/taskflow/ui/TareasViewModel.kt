package com.lfgns.taskflow.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lfgns.taskflow.data.AppScreens
import com.lfgns.taskflow.data.BaseDeDatos
import com.lfgns.taskflow.data.EstadoTarea
import com.lfgns.taskflow.data.MateriaEntity
import com.lfgns.taskflow.data.Prioridad
import com.lfgns.taskflow.data.TareaConMateria
import com.lfgns.taskflow.data.TareaEntity
import com.lfgns.taskflow.recordatorios.ProgramadorRecordatorios
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TareasViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    val idMateriaFiltro: Long? =
        savedStateHandle.get<Long>(AppScreens.Tareas.ARG_ID_MATERIA)?.takeIf { it != -1L }

    private val db = BaseDeDatos.obtener(application)
    private val materiaDao = db.materiaDao()
    private val tareaDao = db.tareaDao()


    val materias: StateFlow<List<MateriaEntity>> =
        materiaDao.observarTodas()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    val materiaFiltro: StateFlow<MateriaEntity?> =
        (if (idMateriaFiltro != null) materiaDao.observarMateria(idMateriaFiltro) else flowOf(null))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val tareas: StateFlow<List<TareaConMateria>> =
        combine(
            if (idMateriaFiltro != null) tareaDao.observarPorMateria(idMateriaFiltro)
            else tareaDao.observarTodas(),
            materiaDao.observarTodas()
        ) { listaTareas, listaMaterias ->
            val porId = listaMaterias.associateBy { it.idMateria }
            listaTareas.mapNotNull { tarea ->
                porId[tarea.idMateria]?.let { TareaConMateria(tarea, it) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private fun nombreMateria(idMateria: Long): String =
        materias.value.firstOrNull { it.idMateria == idMateria }?.nombre.orEmpty()

    // Insertar tarea
    fun crearTarea(
        idMateria: Long,
        titulo: String,
        descripcion: String,
        fechaLimite: String,
        horaLimite: String,
        prioridad: Prioridad,
        recordatorioActivo: Boolean,
        tiempoRecordatorio: Int
    ) {
        viewModelScope.launch {
            val nueva = TareaEntity(
                idMateria = idMateria,
                titulo = titulo,
                descripcion = descripcion,
                fechaLimite = fechaLimite,
                horaLimite = horaLimite,
                prioridad = prioridad,
                estado = EstadoTarea.PENDIENTE,
                recordatorioActivo = recordatorioActivo,
                tiempoRecordatorio = tiempoRecordatorio
            )
            val id = tareaDao.insertar(nueva)
            ProgramadorRecordatorios.programar(getApplication(), nueva.copy(idTarea = id), nombreMateria(idMateria))
        }
    }

    // Editar la información de una tarea
    fun actualizarTarea(tarea: TareaEntity) {
        viewModelScope.launch {
            tareaDao.actualizar(tarea)
            ProgramadorRecordatorios.programar(getApplication(), tarea, nombreMateria(tarea.idMateria))
        }
    }

    // Actualizar
    fun cambiarCompletada(tarea: TareaEntity, completada: Boolean) {
        viewModelScope.launch {
            val estado = if (completada) EstadoTarea.COMPLETADA else EstadoTarea.PENDIENTE
            tareaDao.cambiarEstado(tarea.idTarea, estado)
            ProgramadorRecordatorios.programar(
                getApplication(),
                tarea.copy(estado = estado),
                nombreMateria(tarea.idMateria)
            )
        }
    }

    // Eliminar tarea
    fun eliminarTarea(tarea: TareaEntity) {
        viewModelScope.launch {
            ProgramadorRecordatorios.cancelar(getApplication(), tarea.idTarea)
            tareaDao.eliminar(tarea)
        }
    }
}