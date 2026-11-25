package com.lfgns.taskflow.data

sealed class AppScreens(val route: String) {
    object Materias : AppScreens("materias")

    object Tareas : AppScreens("tareas?idMateria={idMateria}") {
        const val ARG_ID_MATERIA = "idMateria"

        fun crearRuta(idMateria: Long? = null): String =
            if (idMateria == null) "tareas" else "tareas?idMateria=$idMateria"
    }

    object Calendario : AppScreens("calendario")
    object Perfil : AppScreens("perfil")
}