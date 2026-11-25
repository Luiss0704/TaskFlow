package com.lfgns.taskflow.data

import android.content.Context

/*
 * Categorías de materia. Solo Ciencias y Matemáticas vienen por defecto,
 * el usuario puede agregar más hasta llegar a 10 en total.
 * En la tabla Materias se guarda el id de la predefinida o el nombre de la personalizada.
 */
object Categorias {
    const val CIENCIAS = "CIENCIAS"
    const val MATEMATICAS = "MATEMATICAS"
    val predefinidas = listOf(CIENCIAS, MATEMATICAS)

    const val MAXIMO = 10
    const val MAX_LARGO_NOMBRE = 20
}

// Guarda las categorías personalizadas en SharedPreferences.
class RepositorioCategorias(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("categorias", Context.MODE_PRIVATE)

    fun leer(): List<String> =
        prefs.getString(CLAVE, "").orEmpty().split("\n").filter { it.isNotBlank() }

    fun guardar(lista: List<String>) {
        prefs.edit().putString(CLAVE, lista.joinToString("\n")).apply()
    }

    private companion object {
        const val CLAVE = "personalizadas"
    }
}