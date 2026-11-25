package com.lfgns.taskflow.data

import android.content.Context

object ColoresPersonalizados {
    const val MAXIMO = 5
}

class RepositorioColores(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("colores", Context.MODE_PRIVATE)

    fun leer(): List<String> =
        prefs.getString(CLAVE, "").orEmpty().split("\n").filter { it.isNotBlank() }

    fun guardar(lista: List<String>) {
        prefs.edit().putString(CLAVE, lista.joinToString("\n")).apply()
    }

    private companion object {
        const val CLAVE = "personalizados"
    }
}