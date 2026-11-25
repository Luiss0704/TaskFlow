package com.lfgns.taskflow.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lfgns.taskflow.R
import com.lfgns.taskflow.data.Categorias
import com.lfgns.taskflow.data.ColoresPersonalizados
import com.lfgns.taskflow.data.MateriaEntity
import com.lfgns.taskflow.data.Prioridad
import com.lfgns.taskflow.data.TareaEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset


// ======================= Formulario de materia (crear y editar) =======================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormularioMateria(
    materiaInicial: MateriaEntity?,
    categorias: List<String>,
    coloresPersonalizados: List<String>,
    onAgregarCategoria: () -> Unit,
    onAdministrarCategorias: () -> Unit,
    onAgregarColor: () -> Unit,
    onAdministrarColores: () -> Unit,
    onDismiss: () -> Unit,
    onGuardar: (nombre: String, docente: String, categoria: String, colorHex: String) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf(materiaInicial?.nombre ?: "") }
    var docente by rememberSaveable { mutableStateOf(materiaInicial?.docente ?: "") }
    var categoria by rememberSaveable {
        mutableStateOf(materiaInicial?.categoria ?: categorias.first())
    }
    var colorHex by rememberSaveable {
        mutableStateOf(materiaInicial?.colorHex ?: coloresMateria.first())
    }

    LaunchedEffect(categorias) {
        if (categoria.isNotEmpty() && categoria !in categorias) categoria = categorias.first()
    }

    LaunchedEffect(coloresPersonalizados, materiaInicial?.colorHex) {
        val paleta = coloresMateria + coloresPersonalizados
        if (colorHex !in paleta && colorHex != materiaInicial?.colorHex) {
            colorHex = materiaInicial?.colorHex ?: coloresMateria.first()
        }
    }

    val opcionesColor = (coloresMateria + coloresPersonalizados + listOfNotNull(materiaInicial?.colorHex))
        .distinct()
    val hayPersonalizadas = categorias.size > Categorias.predefinidas.size

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(
                    if (materiaInicial == null) R.string.form_materia_titulo
                    else R.string.form_materia_editar
                ),
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text(stringResource(R.string.form_materia_nombre)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = docente,
                onValueChange = { docente = it },
                label = { Text(stringResource(R.string.form_materia_docente)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Categorías
            Text(
                text = stringResource(R.string.form_materia_categoria),
                style = MaterialTheme.typography.labelLarge
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categorias.forEach { opcion ->
                    ChipFiltro(
                        texto = etiquetaCategoria(opcion),
                        seleccionado = categoria == opcion,
                        onClick = { categoria = opcion }
                    )
                }
                if (categorias.size < Categorias.MAXIMO) {
                    ChipAgregarCategoria(onClick = onAgregarCategoria)
                }
                // Editar o borrar las categorías que creó el usuario
                if (hayPersonalizadas) {
                    AssistChip(
                        onClick = onAdministrarCategorias,
                        label = { Text(stringResource(R.string.chip_categoria_editar)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(AssistChipDefaults.IconSize)
                            )
                        },
                        shape = CircleShape
                    )
                }
            }

            // Colores
            Text(
                text = stringResource(R.string.form_materia_color),
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                opcionesColor.forEach { hex ->
                    val color = hex.aColor()
                    val seleccionado = hex == colorHex
                    Surface(
                        onClick = { colorHex = hex },
                        shape = CircleShape,
                        color = color,
                        border = BorderStroke(
                            width = if (seleccionado) 3.dp else 1.dp,
                            color = if (seleccionado) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.size(40.dp)
                    ) {
                        if (seleccionado) {
                            Icon(
                                imageVector = Icons.Rounded.Done,
                                contentDescription = null,
                                tint = colorSobre(color),
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
                // Botón para agregar un color propio (hasta 5)
                if (coloresPersonalizados.size < ColoresPersonalizados.MAXIMO) {
                    Surface(
                        onClick = onAgregarColor,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cd_agregar_color),
                            modifier = Modifier.padding(8.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                // Modificar o borrar los colores propios
                if (coloresPersonalizados.isNotEmpty()) {
                    AssistChip(
                        onClick = onAdministrarColores,
                        label = { Text(stringResource(R.string.chip_colores_editar)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(AssistChipDefaults.IconSize)
                            )
                        },
                        shape = CircleShape
                    )
                }
            }

            BotonesFormulario(
                guardarHabilitado = nombre.isNotBlank(),
                onCancelar = onDismiss,
                onGuardar = {
                    onGuardar(nombre.trim(), docente.trim(), categoria, colorHex)
                }
            )
        }
    }
}




// ======================= Diálogos de categorías =======================

// Crea una categoría nueva o cambia el nombre a una existente.
@Composable
fun DialogoCategoria(
    titulo: Int,
    valorInicial: String,
    existentes: List<String>,
    onDismiss: () -> Unit,
    onGuardar: (String) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf(valorInicial) }
    val limpio = nombre.trim()
    val repetida = existentes.any { it.equals(limpio, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(titulo)) },
        text = {
            OutlinedTextField(
                value = nombre,
                onValueChange = { if (it.length <= Categorias.MAX_LARGO_NOMBRE) nombre = it },
                label = { Text(stringResource(R.string.dlg_categoria_nombre)) },
                singleLine = true,
                isError = repetida,
                supportingText = {
                    if (repetida) Text(stringResource(R.string.err_categoria_repetida))
                },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onGuardar(limpio) },
                enabled = limpio.isNotBlank() && !repetida
            ) { Text(stringResource(R.string.accion_guardar)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.accion_cancelar)) }
        }
    )
}

@Composable
fun DialogoAdministrarCategorias(
    personalizadas: List<String>,
    onEditar: (String) -> Unit,
    onEliminar: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dlg_categorias_titulo)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Categorias.predefinidas.forEach { id ->
                    Text(
                        text = etiquetaCategoria(id),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 14.dp)
                    )
                }
                personalizadas.forEach { nombre ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = nombre,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onEditar(nombre) }) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.cd_editar_categoria)
                            )
                        }
                        IconButton(onClick = { onEliminar(nombre) }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.cd_eliminar_categoria),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.accion_listo)) }
        }
    )
}




// ======================= Diálogos de colores propios =======================

// Crea un color nuevo o modifica uno existente.
@Composable
fun DialogoColor(
    titulo: Int,
    valorInicial: String?,
    existentes: List<String>,
    onDismiss: () -> Unit,
    onGuardar: (String) -> Unit
) {
    val inicial = (valorInicial ?: "#415F91").aColor()
    var rojo by rememberSaveable { mutableFloatStateOf(inicial.red * 255f) }
    var verde by rememberSaveable { mutableFloatStateOf(inicial.green * 255f) }
    var azul by rememberSaveable { mutableFloatStateOf(inicial.blue * 255f) }

    val color = Color(red = rojo / 255f, green = verde / 255f, blue = azul / 255f)
    val hex = color.aHex()
    val repetido = hex in existentes

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(titulo)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = color,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(56.dp)
                    ) {}
                    Column {
                        Text(text = hex, style = MaterialTheme.typography.titleMedium)
                        if (repetido) {
                            Text(
                                text = stringResource(R.string.err_color_repetido),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                Text(stringResource(R.string.dlg_color_rojo), style = MaterialTheme.typography.labelMedium)
                Slider(value = rojo, onValueChange = { rojo = it }, valueRange = 0f..255f)
                Text(stringResource(R.string.dlg_color_verde), style = MaterialTheme.typography.labelMedium)
                Slider(value = verde, onValueChange = { verde = it }, valueRange = 0f..255f)
                Text(stringResource(R.string.dlg_color_azul), style = MaterialTheme.typography.labelMedium)
                Slider(value = azul, onValueChange = { azul = it }, valueRange = 0f..255f)
            }
        },
        confirmButton = {
            TextButton(onClick = { onGuardar(hex) }, enabled = !repetido) {
                Text(stringResource(R.string.accion_guardar))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.accion_cancelar)) }
        }
    )
}

@Composable
fun DialogoAdministrarColores(
    personalizados: List<String>,
    onEditar: (String) -> Unit,
    onEliminar: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dlg_colores_titulo)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                personalizados.forEach { hex ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = hex.aColor(),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.size(32.dp)
                        ) {}
                        Text(
                            text = hex,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 16.dp)
                        )
                        IconButton(onClick = { onEditar(hex) }) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.cd_editar_color)
                            )
                        }
                        IconButton(onClick = { onEliminar(hex) }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.cd_eliminar_color),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.accion_listo)) }
        }
    )
}




// ======================= Formulario de tarea (crear y editar) =======================

private val opcionesRecordatorio = listOf(
    5 to R.string.rec_5_min,
    15 to R.string.rec_15_min,
    30 to R.string.rec_30_min,
    60 to R.string.rec_60_min,
    1440 to R.string.rec_1_dia
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioTarea(
    tareaInicial: TareaEntity?,
    materias: List<MateriaEntity>,
    materiaFija: Long?,
    onDismiss: () -> Unit,
    onGuardar: (
        idMateria: Long,
        titulo: String,
        descripcion: String,
        fechaLimite: String,
        horaLimite: String,
        prioridad: Prioridad,
        recordatorioActivo: Boolean,
        tiempoRecordatorio: Int
    ) -> Unit
) {
    val contexto = LocalContext.current

    var idMateria by rememberSaveable {
        mutableStateOf(
            materiaFija ?: tareaInicial?.idMateria ?: materias.firstOrNull()?.idMateria ?: -1L
        )
    }
    var titulo by rememberSaveable { mutableStateOf(tareaInicial?.titulo ?: "") }
    var descripcion by rememberSaveable { mutableStateOf(tareaInicial?.descripcion ?: "") }
    var fechaIso by rememberSaveable {
        mutableStateOf(tareaInicial?.fechaLimite ?: LocalDate.now().toString())
    }
    var hora by rememberSaveable { mutableStateOf(tareaInicial?.horaLimite ?: "23:59") }
    var prioridad by rememberSaveable { mutableStateOf(tareaInicial?.prioridad ?: Prioridad.MEDIA) }
    var recordatorio by rememberSaveable { mutableStateOf(tareaInicial?.recordatorioActivo ?: false) }
    var minutosAviso by rememberSaveable { mutableIntStateOf(tareaInicial?.tiempoRecordatorio ?: 30) }

    var mostrarFecha by rememberSaveable { mutableStateOf(false) }
    var mostrarHora by rememberSaveable { mutableStateOf(false) }

    val fecha = LocalDate.parse(fechaIso)

    // La fecha y hora límite no pueden estar en el pasado.
    val cambioFechaHora = tareaInicial == null ||
            fechaIso != tareaInicial.fechaLimite || hora != tareaInicial.horaLimite
    val fechaHoraElegida = runCatching { LocalDateTime.of(fecha, LocalTime.parse(hora)) }.getOrNull()
    val fechaHoraPasada = cambioFechaHora &&
            fechaHoraElegida != null && fechaHoraElegida.isBefore(LocalDateTime.now())

    // En Android 13 o superior hay que pedir el permiso para que los recordatorios lleguen
    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        recordatorio = concedido
        if (!concedido) {
            Toast.makeText(contexto, R.string.perm_notif_denegado, Toast.LENGTH_LONG).show()
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(
                    if (tareaInicial == null) R.string.form_tarea_titulo
                    else R.string.form_tarea_editar
                ),
                style = MaterialTheme.typography.titleLarge
            )

            // Selector de materia
            if (materiaFija == null) {
                Text(
                    text = stringResource(R.string.form_tarea_materia),
                    style = MaterialTheme.typography.labelLarge
                )
                if (materias.isEmpty()) {
                    Text(
                        text = stringResource(R.string.form_tarea_sin_materias),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        materias.forEach { materia ->
                            ChipFiltro(
                                texto = materia.nombre,
                                seleccionado = idMateria == materia.idMateria,
                                onClick = { idMateria = materia.idMateria }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text(stringResource(R.string.form_tarea_nombre)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text(stringResource(R.string.form_tarea_descripcion)) },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            // Fecha y hora límite
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.form_tarea_fecha),
                        style = MaterialTheme.typography.labelLarge
                    )
                    OutlinedButton(
                        onClick = { mostrarFecha = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(text = fecha.formatoCorto(), modifier = Modifier.padding(start = 8.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.form_tarea_hora),
                        style = MaterialTheme.typography.labelLarge
                    )
                    OutlinedButton(
                        onClick = { mostrarHora = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(text = hora, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }

            if (fechaHoraPasada) {
                Text(
                    text = stringResource(R.string.form_tarea_fecha_pasada),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Prioridad
            Text(
                text = stringResource(R.string.form_tarea_prioridad),
                style = MaterialTheme.typography.labelLarge
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Prioridad.entries.forEach { opcion ->
                    ChipFiltro(
                        texto = stringResource(opcion.etiqueta),
                        seleccionado = prioridad == opcion,
                        onClick = { prioridad = opcion }
                    )
                }
            }

            // Recordatorio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.form_tarea_recordatorio),
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = recordatorio,
                    onCheckedChange = { activar ->
                        val faltaPermiso = activar &&
                                Build.VERSION.SDK_INT >= 33 &&
                                ContextCompat.checkSelfPermission(
                                    contexto, Manifest.permission.POST_NOTIFICATIONS
                                ) != PackageManager.PERMISSION_GRANTED
                        if (faltaPermiso) {
                            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            recordatorio = activar
                        }
                    }
                )
            }
            if (recordatorio) {
                Text(
                    text = stringResource(R.string.form_tarea_aviso),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    opcionesRecordatorio.forEach { (minutos, etiqueta) ->
                        ChipFiltro(
                            texto = stringResource(etiqueta),
                            seleccionado = minutosAviso == minutos,
                            onClick = { minutosAviso = minutos }
                        )
                    }
                }
            }

            BotonesFormulario(
                guardarHabilitado = titulo.isNotBlank() && idMateria != -1L && !fechaHoraPasada,
                onCancelar = onDismiss,
                onGuardar = {
                    onGuardar(
                        idMateria,
                        titulo.trim(),
                        descripcion.trim(),
                        fechaIso,
                        hora,
                        prioridad,
                        recordatorio,
                        minutosAviso
                    )
                }
            )
        }
    }

    // Selector de fecha
    if (mostrarFecha) {
        val hoyUtc = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val estadoFecha = rememberDatePickerState(
            initialSelectedDateMillis = fecha.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= hoyUtc
                override fun isSelectableYear(year: Int): Boolean = year >= LocalDate.now().year
            }
        )
        DatePickerDialog(
            onDismissRequest = { mostrarFecha = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoFecha.selectedDateMillis?.let { milis ->
                        fechaIso = milisAFecha(milis).toString()
                    }
                    mostrarFecha = false
                }) { Text(stringResource(R.string.accion_aceptar)) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarFecha = false }) {
                    Text(stringResource(R.string.accion_cancelar))
                }
            }
        ) {
            DatePicker(state = estadoFecha)
        }
    }

    // Selector de hora
    if (mostrarHora) {
        val estadoHora = rememberTimePickerState(
            initialHour = hora.substringBefore(":").toInt(),
            initialMinute = hora.substringAfter(":").toInt(),
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { mostrarHora = false },
            confirmButton = {
                TextButton(onClick = {
                    hora = "%02d:%02d".format(estadoHora.hour, estadoHora.minute)
                    mostrarHora = false
                }) { Text(stringResource(R.string.accion_aceptar)) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarHora = false }) {
                    Text(stringResource(R.string.accion_cancelar))
                }
            },
            text = { TimePicker(state = estadoHora) }
        )
    }
}

@Composable
private fun BotonesFormulario(
    guardarHabilitado: Boolean,
    onCancelar: () -> Unit,
    onGuardar: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
    ) {
        TextButton(onClick = onCancelar) {
            Text(stringResource(R.string.accion_cancelar))
        }
        Button(onClick = onGuardar, enabled = guardarHabilitado) {
            Text(stringResource(R.string.accion_guardar))
        }
    }
}