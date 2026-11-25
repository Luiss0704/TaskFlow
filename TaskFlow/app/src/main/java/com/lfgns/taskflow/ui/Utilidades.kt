package com.lfgns.taskflow.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Science
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.lfgns.taskflow.R
import com.lfgns.taskflow.data.Categorias
import com.lfgns.taskflow.data.EstadoTarea
import com.lfgns.taskflow.data.TareaEntity
import com.lfgns.taskflow.data.UrgenciaFecha
import com.lfgns.taskflow.ui.theme.errorContainerLight
import com.lfgns.taskflow.ui.theme.onBackgroundLight
import com.lfgns.taskflow.ui.theme.onPrimaryLight
import com.lfgns.taskflow.ui.theme.primaryContainerLight
import com.lfgns.taskflow.ui.theme.primaryLight
import com.lfgns.taskflow.ui.theme.surfaceVariantLight
import com.lfgns.taskflow.ui.theme.tertiaryLight
import java.text.Normalizer
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle


// ---------- Categorías ----------

@Composable
fun etiquetaCategoria(id: String): String = when (id) {
    Categorias.CIENCIAS -> stringResource(R.string.chip_ciencias)
    Categorias.MATEMATICAS -> stringResource(R.string.chip_matematicas)
    "" -> stringResource(R.string.cat_sin_categoria)   // categoría borrada
    else -> id
}

fun iconoCategoria(id: String): ImageVector = when (id) {
    Categorias.CIENCIAS -> Icons.Outlined.Science
    Categorias.MATEMATICAS -> Icons.Outlined.Functions
    else -> Icons.Outlined.Category
}




// ---------- Búsqueda ----------

fun normalizar(texto: String): String =
    Normalizer.normalize(texto, Normalizer.Form.NFD)
        .replace("\\p{M}+".toRegex(), "")
        .lowercase()

fun coincide(texto: String, consulta: String): Boolean =
    consulta.isBlank() || normalizar(texto).contains(normalizar(consulta.trim()))




// ---------- Colores de las materias ----------

fun Color.aHex(): String = "#%06X".format(toArgb() and 0xFFFFFF)

fun String.aColor(): Color =
    runCatching { Color(android.graphics.Color.parseColor(this)) }
        .getOrDefault(primaryContainerLight)

// Colores base que se ofrecen en el formulario de materia
val coloresMateria: List<String> = listOf(
    primaryContainerLight,
    errorContainerLight,
    surfaceVariantLight,
    primaryLight,
    tertiaryLight
).map { it.aHex() }

// Color de texto o ícono
fun colorSobre(fondo: Color): Color =
    if (fondo.luminance() > 0.5f) onBackgroundLight else onPrimaryLight




// ---------- Fechas ----------

fun milisAFecha(milis: Long): LocalDate =
    Instant.ofEpochMilli(milis).atZone(ZoneOffset.UTC).toLocalDate()

fun LocalDate.formatoCorto(): String =
    format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

// Urgente: vence hoy, mañana o ya pasó.
fun esUrgente(fechaIso: String): Boolean {
    val fecha = runCatching { LocalDate.parse(fechaIso) }.getOrNull() ?: return false
    return !fecha.isAfter(LocalDate.now().plusDays(1))
}

@Composable
fun textoFechaLimite(fechaIso: String, hora: String): String {
    val fecha = runCatching { LocalDate.parse(fechaIso) }.getOrNull()
        ?: return "$fechaIso $hora"
    val hoy = LocalDate.now()
    return when (fecha) {
        hoy -> stringResource(R.string.fecha_hoy, hora)
        hoy.plusDays(1) -> stringResource(R.string.fecha_manana, hora)
        else -> stringResource(R.string.fecha_general, fecha.formatoCorto(), hora)
    }
}

// En qué grupo de urgencia cae una fecha límite
fun urgenciaDe(fechaIso: String): UrgenciaFecha? {
    val fecha = runCatching { LocalDate.parse(fechaIso) }.getOrNull() ?: return null
    val dias = ChronoUnit.DAYS.between(LocalDate.now(), fecha)
    return when {
        dias < 0 -> UrgenciaFecha.VENCIDAS
        dias == 0L -> UrgenciaFecha.HOY
        dias == 1L -> UrgenciaFecha.MANANA
        dias <= 7 -> UrgenciaFecha.SEMANA
        dias <= 14 -> UrgenciaFecha.DOS_SEMANAS
        dias <= 21 -> UrgenciaFecha.TRES_SEMANAS
        dias <= 30 -> UrgenciaFecha.UN_MES
        else -> UrgenciaFecha.MAS_ADELANTE
    }
}

// Ya pasó la fecha y hora límite.
fun estaVencida(fechaIso: String, hora: String): Boolean = runCatching {
    LocalDateTime.of(LocalDate.parse(fechaIso), LocalTime.parse(hora)).isBefore(LocalDateTime.now())
}.getOrDefault(false)

// Vencida y sin completar: en gris y al final de la lista.
fun TareaEntity.vencidaSinCompletar(): Boolean =
    estado == EstadoTarea.PENDIENTE && estaVencida(fechaLimite, horaLimite)