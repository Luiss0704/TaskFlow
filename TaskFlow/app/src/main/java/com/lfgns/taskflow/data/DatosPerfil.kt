package com.lfgns.taskflow.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class Perfil(
    val nombre: String = "",
    val carrera: String = "",
    val periodo: String = "",
    val matricula: String = ""
)

class RepositorioPerfil private constructor(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("perfil", Context.MODE_PRIVATE)

    private val _perfil = MutableStateFlow(leer())
    val perfil: StateFlow<Perfil> = _perfil

    fun guardar(nuevo: Perfil) {
        prefs.edit()
            .putString("nombre", nuevo.nombre)
            .putString("carrera", nuevo.carrera)
            .putString("periodo", nuevo.periodo)
            .putString("matricula", nuevo.matricula)
            .apply()
        _perfil.value = nuevo
    }

    private fun leer() = Perfil(
        nombre = prefs.getString("nombre", "").orEmpty(),
        carrera = prefs.getString("carrera", "").orEmpty(),
        periodo = prefs.getString("periodo", "").orEmpty(),
        matricula = prefs.getString("matricula", "").orEmpty()
    )

    companion object {
        @Volatile
        private var instancia: RepositorioPerfil? = null

        fun obtener(context: Context): RepositorioPerfil =
            instancia ?: synchronized(this) {
                instancia ?: RepositorioPerfil(context).also { instancia = it }
            }
    }
}