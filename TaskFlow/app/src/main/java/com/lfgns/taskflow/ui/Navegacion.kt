package com.lfgns.taskflow.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lfgns.taskflow.data.AppScreens
import com.lfgns.taskflow.data.RepositorioLegal

private enum class Etapa { BIENVENIDA, TERMINOS, APP }


@Composable
fun AppNavegacion() {
    val contexto = LocalContext.current
    val repoLegal = remember { RepositorioLegal(contexto) }

    var bienvenidaTerminada by rememberSaveable { mutableStateOf(false) }
    var terminosAceptados by rememberSaveable { mutableStateOf(repoLegal.estaAceptado()) }

    val etapa = when {
        !bienvenidaTerminada -> Etapa.BIENVENIDA
        !terminosAceptados -> Etapa.TERMINOS
        else -> Etapa.APP
    }

    // Transición entre etapas
    Crossfade(
        targetState = etapa,
        animationSpec = tween(durationMillis = 600),
        label = "etapa"
    ) { actual ->
        when (actual) {
            Etapa.BIENVENIDA -> PantallaBienvenida(onTerminar = { bienvenidaTerminada = true })
            Etapa.TERMINOS -> PantallaTerminos(
                onAceptar = {
                    repoLegal.aceptar()
                    terminosAceptados = true
                }
            )
            Etapa.APP -> ContenidoApp()
        }
    }
}

@Composable
private fun ContenidoApp() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = AppScreens.Materias.route
    ) {
        composable(route = AppScreens.Materias.route) {
            MateriasScreen(navController)
        }
        composable(
            route = AppScreens.Tareas.route,
            arguments = listOf(
                navArgument(AppScreens.Tareas.ARG_ID_MATERIA) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            TareasScreen(navController)
        }
        composable(route = AppScreens.Calendario.route) {
            CalendarioScreen(navController)
        }
        composable(route = AppScreens.Perfil.route) {
            PerfilScreen(navController)
        }
    }
}