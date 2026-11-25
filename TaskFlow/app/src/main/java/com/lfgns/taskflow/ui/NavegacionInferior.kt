package com.lfgns.taskflow.ui

import androidx.navigation.NavController
import com.lfgns.taskflow.data.AppScreens

fun NavController.irA(destino: DestinoInferior) {
    val entrada = currentBackStackEntry
    val rutaActual = entrada?.destination?.route

    when (destino) {
        DestinoInferior.TAREAS -> {
            val idActual = entrada?.arguments?.getLong(AppScreens.Tareas.ARG_ID_MATERIA, -1L) ?: -1L
            val yaEstaEnTodas = rutaActual == AppScreens.Tareas.route && idActual == -1L
            if (yaEstaEnTodas) return
            irASeccion(AppScreens.Tareas.crearRuta())
        }

        DestinoInferior.MATERIAS -> {
            if (rutaActual == AppScreens.Materias.route) return
            irASeccion(AppScreens.Materias.route)
        }

        DestinoInferior.CALENDARIO -> {
            if (rutaActual == AppScreens.Calendario.route) return
            irASeccion(AppScreens.Calendario.route)
        }

        DestinoInferior.PERFIL -> {
            if (rutaActual == AppScreens.Perfil.route) return
            irASeccion(AppScreens.Perfil.route)
        }
    }
}

private fun NavController.irASeccion(ruta: String) {
    navigate(ruta) {
        popUpTo(AppScreens.Materias.route)
        launchSingleTop = true
    }
}