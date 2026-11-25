package com.lfgns.taskflow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.lfgns.taskflow.R
import com.lfgns.taskflow.data.Perfil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    navController: NavController,
    viewModel: PerfilViewModel = viewModel()
) {
    val perfil by viewModel.perfil.collectAsStateWithLifecycle()
    val estadisticas by viewModel.estadisticas.collectAsStateWithLifecycle()

    var mostrarEditar by rememberSaveable { mutableStateOf(false) }
    var mostrarBorrar by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.ttl_perfil),
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            )
        },
        bottomBar = {
            BarraInferior(
                seleccionado = DestinoInferior.PERFIL,
                onNavegar = { navController.irA(it) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TarjetaPerfil(perfil = perfil, onEditar = { mostrarEditar = true })
            SeccionProgreso(estadisticas = estadisticas)
            SeccionConfiguracion(onBorrar = { mostrarBorrar = true })
        }
    }

    if (mostrarEditar) {
        DialogoEditarPerfil(
            perfilActual = perfil,
            onDismiss = { mostrarEditar = false },
            onGuardar = {
                viewModel.guardarPerfil(it)
                mostrarEditar = false
            }
        )
    }

    if (mostrarBorrar) {
        AlertDialog(
            onDismissRequest = { mostrarBorrar = false },
            title = { Text(stringResource(R.string.dlg_borrar_titulo)) },
            text = { Text(stringResource(R.string.dlg_borrar_mensaje)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.borrarTodo()
                    mostrarBorrar = false
                }) { Text(stringResource(R.string.accion_borrar)) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarBorrar = false }) {
                    Text(stringResource(R.string.accion_cancelar))
                }
            }
        )
    }
}




// ---------------- Tarjeta con los datos del usuario ----------------

@Composable
private fun TarjetaPerfil(perfil: Perfil, onEditar: () -> Unit) {
    val colores = MaterialTheme.colorScheme
    val carreraYPeriodo = listOf(perfil.carrera, perfil.periodo)
        .filter { it.isNotBlank() }
        .joinToString(" · ")

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colores.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(96.dp),
                    shape = CircleShape,
                    color = colores.secondaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = stringResource(R.string.cd_perfil),
                            modifier = Modifier.size(56.dp),
                            tint = colores.onSecondaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = perfil.nombre.ifBlank { stringResource(R.string.perfil_nombre_vacio) },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (carreraYPeriodo.isNotBlank()) {
                        Text(
                            text = carreraYPeriodo,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colores.onSurfaceVariant
                        )
                    }
                    if (perfil.matricula.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Verified,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = colores.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.perfil_matricula, perfil.matricula),
                                style = MaterialTheme.typography.labelMedium,
                                color = colores.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            FilledTonalButton(
                onClick = onEditar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.perfil_editar),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}




// ---------------- Progreso de tareas ----------------

@Composable
private fun SeccionProgreso(estadisticas: EstadisticasPerfil) {
    val colores = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colores.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.TrendingUp,
                    contentDescription = null,
                    tint = colores.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.perfil_progreso),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaEstadistica(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Outlined.CheckCircle,
                    valor = estadisticas.entregadas,
                    etiqueta = stringResource(R.string.perfil_entregadas)
                )
                TarjetaEstadistica(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Outlined.Schedule,
                    valor = estadisticas.activas,
                    etiqueta = stringResource(R.string.perfil_activas)
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colores.surfaceContainerLowest)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.perfil_rendimiento),
                        style = MaterialTheme.typography.labelSmall,
                        color = colores.onSurfaceVariant
                    )

                    if (estadisticas.rendimiento.isEmpty()) {
                        Text(
                            text = stringResource(R.string.perfil_sin_rendimiento),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colores.onSurfaceVariant
                        )
                    }

                    estadisticas.rendimiento.forEach { materia ->
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = materia.nombre,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = stringResource(
                                        R.string.lbl_porcentaje,
                                        (materia.avance * 100).toInt()
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colores.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { materia.avance },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(CircleShape),
                                color = colores.primary,
                                trackColor = colores.surfaceContainerHighest,
                                strokeCap = StrokeCap.Round,
                                gapSize = 0.dp,
                                drawStopIndicator = {}
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaEstadistica(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    valor: Int,
    etiqueta: String,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = colores.surfaceContainerLowest)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = colores.primaryContainer,
                contentColor = colores.onPrimaryContainer
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = valor.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = etiqueta,
                    style = MaterialTheme.typography.labelMedium,
                    color = colores.onSurfaceVariant
                )
            }
        }
    }
}




// ---------------- Configuración general ----------------

@Composable
private fun SeccionConfiguracion(onBorrar: () -> Unit) {
    val colores = MaterialTheme.colorScheme

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.perfil_config),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Card(
            onClick = onBorrar,
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colores.surfaceContainerLowest),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = colores.errorContainer,
                    contentColor = colores.onErrorContainer
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.perfil_borrar_titulo),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colores.error
                    )
                    Text(
                        text = stringResource(R.string.perfil_borrar_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = colores.error
                )
            }
        }
    }
}




// ---------------- Diálogo para editar el perfil ----------------

@Composable
private fun DialogoEditarPerfil(
    perfilActual: Perfil,
    onDismiss: () -> Unit,
    onGuardar: (Perfil) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf(perfilActual.nombre) }
    var carrera by rememberSaveable { mutableStateOf(perfilActual.carrera) }
    var periodo by rememberSaveable { mutableStateOf(perfilActual.periodo) }
    var matricula by rememberSaveable { mutableStateOf(perfilActual.matricula) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.perfil_form_titulo)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text(stringResource(R.string.perfil_form_nombre)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = carrera,
                    onValueChange = { carrera = it },
                    label = { Text(stringResource(R.string.perfil_form_carrera)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = periodo,
                    onValueChange = { periodo = it },
                    label = { Text(stringResource(R.string.perfil_form_periodo)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = matricula,
                    onValueChange = { matricula = it },
                    label = { Text(stringResource(R.string.perfil_form_matricula)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onGuardar(
                    Perfil(
                        nombre = nombre.trim(),
                        carrera = carrera.trim(),
                        periodo = periodo.trim(),
                        matricula = matricula.trim()
                    )
                )
            }) { Text(stringResource(R.string.accion_guardar)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.accion_cancelar)) }
        }
    )
}