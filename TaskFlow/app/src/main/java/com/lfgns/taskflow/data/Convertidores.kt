package com.lfgns.taskflow.data

import androidx.room3.ColumnTypeConverter

class Convertidores {
    @ColumnTypeConverter
    fun prioridadATexto(valor: Prioridad): String = valor.name

    @ColumnTypeConverter
    fun textoAPrioridad(valor: String): Prioridad = Prioridad.valueOf(valor)

    @ColumnTypeConverter
    fun estadoATexto(valor: EstadoTarea): String = valor.name

    @ColumnTypeConverter
    fun textoAEstado(valor: String): EstadoTarea = EstadoTarea.valueOf(valor)
}