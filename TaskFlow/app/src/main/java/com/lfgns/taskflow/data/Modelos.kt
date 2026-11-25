package com.lfgns.taskflow.data

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.ui.graphics.vector.ImageVector
import com.lfgns.taskflow.R


enum class Prioridad(@StringRes val etiqueta: Int, val icono: ImageVector) {
    ALTA(R.string.prioridad_alta, Icons.Outlined.PriorityHigh),
    MEDIA(R.string.prioridad_media, Icons.Outlined.Flag),
    BAJA(R.string.prioridad_baja, Icons.Outlined.BookmarkBorder)
}

enum class FiltroTarea(@StringRes val etiqueta: Int) {
    TODAS(R.string.chip_todas),
    PENDIENTES(R.string.chip_pendientes),
    COMPLETADAS(R.string.chip_completadas)
}


// Filtro de prioridad en Tareas: va de la más urgente a la menos urgente.
enum class UrgenciaFecha(@StringRes val etiqueta: Int) {
    VENCIDAS(R.string.urg_vencidas),
    HOY(R.string.urg_hoy),
    MANANA(R.string.urg_manana),
    SEMANA(R.string.urg_semana),
    DOS_SEMANAS(R.string.urg_dos_semanas),
    TRES_SEMANAS(R.string.urg_tres_semanas),
    UN_MES(R.string.urg_un_mes),
    MAS_ADELANTE(R.string.urg_mas_adelante)
}


data class TareaConMateria(
    val tarea: TareaEntity,
    val materia: MateriaEntity
)