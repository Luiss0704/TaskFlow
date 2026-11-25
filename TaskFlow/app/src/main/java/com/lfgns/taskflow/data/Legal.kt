package com.lfgns.taskflow.data

import android.content.Context

object Legal {
    const val VERSION = 1
}

class RepositorioLegal(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("legal", Context.MODE_PRIVATE)

    fun estaAceptado(): Boolean = prefs.getInt(CLAVE, 0) >= Legal.VERSION

    fun aceptar() {
        prefs.edit().putInt(CLAVE, Legal.VERSION).apply()
    }

    private companion object {
        const val CLAVE = "version_aceptada"
    }
}