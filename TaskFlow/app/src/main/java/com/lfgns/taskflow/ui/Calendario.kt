package com.lfgns.taskflow.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.lfgns.taskflow.R
import com.lfgns.taskflow.data.EstadoTarea
import com.lfgns.taskflow.data.Prioridad
import com.lfgns.taskflow.data.TareaConMateria
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private enum class VistaCalendario(@StringRes val etiqueta: Int) {
    MES(R.string.cal_vista_mes),
    SEMANA(R.string.cal_vista_semana)
}

private val LOCALE_ES: Locale = Locale.forLanguageTag("es-MX")

private fun tituloMes(mes: YearMonth): String =
    mes.month.getDisplayName(TextStyle.FULL, LOCALE_ES).replaceFirstChar { it.uppercase() } +
            " " + mes.year

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarioScreen(
    navController: NavController,
    viewModel: TareasViewModel = viewModel()
) {
    val tareas by viewModel.tareas.collectAsStateWithLifecycle()

    var vista by rememberSaveable { mutableStateOf(VistaCalendario.MES) }
    var seleccionadaIso by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var mesVisibleTxt by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }

    val hoy = LocalDate.now()
    val seleccionada = LocalDate.parse(seleccionadaIso)
    val mesVisible = YearMonth.parse(mesVisibleTxt)

    val porFecha = remember(tareas) { tareas.groupBy { it.tarea.fechaLimite } }
    // Tareas vencidas sin completar van al final del día
    val delDia = porFecha[seleccionada.toString()].orEmpty()
        .sortedWith(compareBy({ it.tarea.vencidaSinCompletar() }, { it.tarea.horaLimite }))

    fun seleccionar(fecha: LocalDate) {
        seleccionadaIso = fecha.toString()
        mesVisibleTxt = YearMonth.from(fecha).toString()
    }

    // Días que se dibujan: 6 semanas del mes o la semana de la fecha seleccionada
    val dias: List<LocalDate> = if (vista == VistaCalendario.MES) {
        val primero = mesVisible.atDay(1)
        val inicio = primero.minusDays((primero.dayOfWeek.value - 1).toLong())
        List(42) { inicio.plusDays(it.toLong()) }
    } else {
        val lunes = seleccionada.with(DayOfWeek.MONDAY)
        List(7) { lunes.plusDays(it.toLong()) }
    }
    val tituloCalendario = if (vista == VistaCalendario.MES) tituloMes(mesVisible)
    else tituloMes(YearMonth.from(seleccionada))

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.ttl_calendario),
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                actions = {
                    AvatarUsuario()
                    Spacer(modifier = Modifier.width(16.dp))
                }
            )
        },
        bottomBar = {
            BarraInferior(
                seleccionado = DestinoInferior.CALENDARIO,
                onNavegar = { navController.irA(it) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mes / Semana y botón Hoy
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SingleChoiceSegmentedButtonRow {
                        VistaCalendario.entries.forEachIndexed { indice, opcion ->
                            SegmentedButton(
                                selected = vista == opcion,
                                onClick = {
                                    vista = opcion
                                    mesVisibleTxt = YearMonth.from(seleccionada).toString()
                                },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = indice,
                                    count = VistaCalendario.entries.size
                                )
                            ) { Text(stringResource(opcion.etiqueta)) }
                        }
                    }
                    AssistChip(
                        onClick = { seleccionar(hoy) },
                        label = { Text(stringResource(R.string.cal_hoy)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Today,
                                contentDescription = null,
                                modifier = Modifier.size(AssistChipDefaults.IconSize)
                            )
                        },
                        shape = CircleShape
                    )
                }
            }

            // Tarjeta del calendario
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        // Título y flechas
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tituloCalendario,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            Row {
                                IconButton(onClick = {
                                    if (vista == VistaCalendario.MES) {
                                        mesVisibleTxt = mesVisible.minusMonths(1).toString()
                                    } else {
                                        seleccionar(seleccionada.minusWeeks(1))
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                        contentDescription = stringResource(R.string.cal_anterior)
                                    )
                                }
                                IconButton(onClick = {
                                    if (vista == VistaCalendario.MES) {
                                        mesVisibleTxt = mesVisible.plusMonths(1).toString()
                                    } else {
                                        seleccionar(seleccionada.plusWeeks(1))
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = stringResource(R.string.cal_siguiente)
                                    )
                                }
                            }
                        }

                        // Nombres de los días
                        Row(modifier = Modifier.fillMaxWidth()) {
                            DayOfWeek.values().forEach { dia ->
                                Text(
                                    text = dia.getDisplayName(TextStyle.SHORT, LOCALE_ES)
                                        .removeSuffix(".")
                                        .replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 8.dp)
                                )
                            }
                        }

                        // Días
                        dias.chunked(7).forEach { semana ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                semana.forEach { fecha ->
                                    val prioridades = porFecha[fecha.toString()].orEmpty()
                                        .filter { it.tarea.estado == EstadoTarea.PENDIENTE }
                                        .map { it.tarea.prioridad }
                                        .distinct()
                                        .sortedBy { it.ordinal }
                                        .take(3)
                                    CeldaDia(
                                        fecha = fecha,
                                        delMes = vista == VistaCalendario.SEMANA ||
                                                YearMonth.from(fecha) == mesVisible,
                                        seleccionado = fecha == seleccionada,
                                        esHoy = fecha == hoy,
                                        prioridades = prioridades,
                                        onClick = { seleccionar(fecha) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Encabezado de las tareas del día
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.cal_tareas_del_dia),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    EtiquetaEstado(
                        texto = if (seleccionada == hoy) stringResource(R.string.cal_en_curso)
                        else seleccionada.formatoCorto(),
                        colorFondo = MaterialTheme.colorScheme.primaryContainer,
                        colorContenido = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            if (delDia.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.cal_sin_tareas),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            }

            items(delDia, key = { it.tarea.idTarea }) { item ->
                TarjetaTareaDia(
                    item = item,
                    onCompletadaChange = { viewModel.cambiarCompletada(item.tarea, it) }
                )
            }
        }
    }
}

@Composable
private fun CeldaDia(
    fecha: LocalDate,
    delMes: Boolean,
    seleccionado: Boolean,
    esHoy: Boolean,
    prioridades: List<Prioridad>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    val fondo = when {
        seleccionado -> colores.primary
        esHoy -> colores.primaryContainer
        else -> Color.Transparent
    }
    val colorTexto = when {
        seleccionado -> colores.onPrimary
        esHoy -> colores.onPrimaryContainer
        !delMes -> colores.onSurfaceVariant.copy(alpha = 0.4f)
        else -> colores.onSurface
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(fondo),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = fecha.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = colorTexto,
                fontWeight = if (seleccionado || esHoy) FontWeight.Bold else FontWeight.Normal
            )
        }
        Row(
            modifier = Modifier.height(8.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            prioridades.forEach { prioridad ->
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(prioridad.colorDia().barra)
                )
            }
        }
    }
}

@Composable
private fun TarjetaTareaDia(
    item: TareaConMateria,
    onCompletadaChange: (Boolean) -> Unit
) {
    val tarea = item.tarea
    val colores = MaterialTheme.colorScheme
    val completada = tarea.estado == EstadoTarea.COMPLETADA
    // Vencida y sin completar: gris
    val vencida = tarea.vencidaSinCompletar()
    val gris = colores.onSurface.copy(alpha = 0.38f)
    val prioridad = if (vencida) {
        ColoresDia(gris, colores.onSurface.copy(alpha = 0.12f), gris)
    } else {
        tarea.prioridad.colorDia()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (completada || vencida) colores.surfaceContainerLow
            else colores.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (completada || vencida) 0.dp else 2.dp)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(if (completada) Color.Transparent else prioridad.barra)
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(checked = completada, onCheckedChange = onCompletadaChange)

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EtiquetaEstado(
                            texto = stringResource(tarea.prioridad.etiqueta),
                            colorFondo = prioridad.fondo,
                            colorContenido = prioridad.contenido,
                            icono = tarea.prioridad.icono
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = colores.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.cal_hora, tarea.horaLimite),
                                style = MaterialTheme.typography.labelMedium,
                                color = colores.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = tarea.titulo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = when {
                            vencida -> gris
                            completada -> colores.onSurfaceVariant
                            else -> colores.onSurface
                        },
                        textDecoration = if (completada) TextDecoration.LineThrough else null
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = iconoCategoria(item.materia.categoria),
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (vencida) gris else colores.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = item.materia.nombre,
                            style = MaterialTheme.typography.bodySmall,
                            color = colores.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private data class ColoresDia(val barra: Color, val fondo: Color, val contenido: Color)

@Composable
private fun Prioridad.colorDia(): ColoresDia {
    val c = MaterialTheme.colorScheme
    return when (this) {
        Prioridad.ALTA -> ColoresDia(c.error, c.errorContainer, c.onErrorContainer)
        Prioridad.MEDIA -> ColoresDia(c.tertiary, c.tertiaryContainer, c.onTertiaryContainer)
        Prioridad.BAJA -> ColoresDia(c.primary, c.primaryContainer, c.onPrimaryContainer)
    }
}