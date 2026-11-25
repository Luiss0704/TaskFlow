package com.lfgns.taskflow.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.lfgns.taskflow.R
import com.lfgns.taskflow.data.Categorias
import com.lfgns.taskflow.data.EstadoTarea
import com.lfgns.taskflow.data.FiltroTarea
import com.lfgns.taskflow.data.MateriaEntity
import com.lfgns.taskflow.data.Prioridad
import com.lfgns.taskflow.data.TareaConMateria
import com.lfgns.taskflow.data.UrgenciaFecha

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TareasScreen(
    navController: NavController,
    viewModel: TareasViewModel = viewModel()
) {
    val materiaFiltro by viewModel.materiaFiltro.collectAsStateWithLifecycle()
    val materias by viewModel.materias.collectAsStateWithLifecycle()
    val tareas by viewModel.tareas.collectAsStateWithLifecycle()
    val filtrada = viewModel.idMateriaFiltro != null

    // Filtros
    var filtro by rememberSaveable { mutableStateOf(FiltroTarea.TODAS) }
    var filtroPrioridad by rememberSaveable { mutableStateOf<Prioridad?>(null) }
    var filtroUrgencia by rememberSaveable { mutableStateOf<UrgenciaFecha?>(null) }
    var filtroCategoria by rememberSaveable { mutableStateOf<String?>(null) }
    var filtroMateria by rememberSaveable { mutableStateOf<Long?>(null) }
    var mostrarFiltros by rememberSaveable { mutableStateOf(false) }
    val filtrosActivos = listOfNotNull(filtroPrioridad, filtroUrgencia, filtroCategoria, filtroMateria).size

    // Búsqueda
    var buscando by rememberSaveable { mutableStateOf(false) }
    var consulta by rememberSaveable { mutableStateOf("") }

    // Formulario
    var mostrarFormulario by rememberSaveable { mutableStateOf(false) }
    var tareaEditando by rememberSaveable { mutableStateOf<Long?>(null) }

    BackHandler(enabled = buscando) {
        buscando = false
        consulta = ""
    }

    val visibles = tareas.filter { item ->
        val tarea = item.tarea
        val estadoOk = when (filtro) {
            FiltroTarea.TODAS -> true
            FiltroTarea.PENDIENTES -> tarea.estado == EstadoTarea.PENDIENTE
            FiltroTarea.COMPLETADAS -> tarea.estado == EstadoTarea.COMPLETADA
        }
        val prioridadOk = filtroPrioridad == null || tarea.prioridad == filtroPrioridad
        val urgenciaOk = filtroUrgencia == null || urgenciaDe(tarea.fechaLimite) == filtroUrgencia
        val categoriaOk = filtroCategoria == null || item.materia.categoria == filtroCategoria
        val materiaOk = filtroMateria == null || item.materia.idMateria == filtroMateria
        val busquedaOk = consulta.isBlank() ||
                coincide(tarea.titulo, consulta) ||
                coincide(item.materia.nombre, consulta)
        estadoOk && prioridadOk && urgenciaOk && categoriaOk && materiaOk && busquedaOk
    }
        // Las tareas vencidas sin completar se van al final de la lista
        .sortedBy { it.tarea.vencidaSinCompletar() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.ttl_tareas),
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    if (filtrada) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_volver)
                            )
                        }
                    }
                },
                actions = {
                    AvatarUsuario()
                    Spacer(modifier = Modifier.width(16.dp))
                }
            )
        },
        bottomBar = {
            BarraInferior(
                seleccionado = DestinoInferior.TAREAS,
                onNavegar = { navController.irA(it) }
            )
        },
        floatingActionButton = { BotonNueva(onClick = { mostrarFormulario = true }) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Campo de búsqueda
            item {
                if (buscando) {
                    CampoBusqueda(
                        consulta = consulta,
                        onConsultaChange = { consulta = it },
                        onCerrar = {
                            buscando = false
                            consulta = ""
                        },
                        pista = R.string.buscar_tareas_hint
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = materiaFiltro?.nombre
                                ?: stringResource(R.string.ttl_todas_las_tareas),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { buscando = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.cd_buscar)
                            )
                        }
                    }
                }
            }

            // Chips de estado y filtros
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(FiltroTarea.entries) { opcion ->
                            ChipFiltro(
                                texto = stringResource(opcion.etiqueta),
                                seleccionado = filtro == opcion,
                                onClick = { filtro = opcion }
                            )
                        }
                    }
                    IconButton(onClick = { mostrarFiltros = true }) {
                        BadgedBox(
                            badge = {
                                if (filtrosActivos > 0) Badge { Text(filtrosActivos.toString()) }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FilterAlt,
                                contentDescription = stringResource(R.string.cd_filtrar),
                                tint = if (filtrosActivos > 0) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (visibles.isEmpty()) {
                item {
                    val hayFiltros = consulta.isNotBlank() || filtrosActivos > 0
                    Text(
                        text = stringResource(
                            if (hayFiltros) R.string.msg_sin_resultados else R.string.msg_sin_tareas
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }

            items(visibles, key = { it.tarea.idTarea }) { item ->
                TarjetaTarea(
                    item = item,
                    mostrarMateria = !filtrada,
                    onCompletadaChange = { viewModel.cambiarCompletada(item.tarea, it) },
                    onEditar = { tareaEditando = item.tarea.idTarea },
                    onEliminar = { viewModel.eliminarTarea(item.tarea) }
                )
            }
        }
    }

    // Hoja del embudo
    if (mostrarFiltros) {
        HojaFiltros(
            materias = materias,
            mostrarMaterias = !filtrada,
            prioridad = filtroPrioridad,
            urgencia = filtroUrgencia,
            categoria = filtroCategoria,
            materia = filtroMateria,
            onPrioridad = { filtroPrioridad = it },
            onUrgencia = { filtroUrgencia = it },
            onCategoria = { filtroCategoria = it },
            onMateria = { filtroMateria = it },
            onLimpiar = {
                filtroPrioridad = null
                filtroUrgencia = null
                filtroCategoria = null
                filtroMateria = null
            },
            onDismiss = { mostrarFiltros = false }
        )
    }

    // Tarea nueva
    if (mostrarFormulario) {
        FormularioTarea(
            tareaInicial = null,
            materias = materias,
            materiaFija = viewModel.idMateriaFiltro,
            onDismiss = { mostrarFormulario = false },
            onGuardar = { idMateria, titulo, descripcion, fecha, hora, prioridad, recordatorio, minutos ->
                viewModel.crearTarea(
                    idMateria, titulo, descripcion, fecha, hora, prioridad, recordatorio, minutos
                )
                mostrarFormulario = false
            }
        )
    }

    // Editar tarea
    val tareaParaEditar = tareas.firstOrNull { it.tarea.idTarea == tareaEditando }?.tarea
    if (tareaParaEditar != null) {
        FormularioTarea(
            tareaInicial = tareaParaEditar,
            materias = materias,
            materiaFija = viewModel.idMateriaFiltro,
            onDismiss = { tareaEditando = null },
            onGuardar = { idMateria, titulo, descripcion, fecha, hora, prioridad, recordatorio, minutos ->
                viewModel.actualizarTarea(
                    tareaParaEditar.copy(
                        idMateria = idMateria,
                        titulo = titulo,
                        descripcion = descripcion,
                        fechaLimite = fecha,
                        horaLimite = hora,
                        prioridad = prioridad,
                        recordatorioActivo = recordatorio,
                        tiempoRecordatorio = minutos
                    )
                )
                tareaEditando = null
            }
        )
    }
}




// ======================= Filtros =======================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun HojaFiltros(
    materias: List<MateriaEntity>,
    mostrarMaterias: Boolean,
    prioridad: Prioridad?,
    urgencia: UrgenciaFecha?,
    categoria: String?,
    materia: Long?,
    onPrioridad: (Prioridad?) -> Unit,
    onUrgencia: (UrgenciaFecha?) -> Unit,
    onCategoria: (String?) -> Unit,
    onMateria: (Long?) -> Unit,
    onLimpiar: () -> Unit,
    onDismiss: () -> Unit
) {
    // Categorias predefinidas primero
    val categoriasEnUso = remember(materias) {
        val usadas = materias.map { it.categoria }.distinct()
        Categorias.predefinidas.filter { it in usadas } +
                usadas.filter { it !in Categorias.predefinidas }.sortedBy { normalizar(it) }
    }
    val hayFiltros = prioridad != null || urgencia != null || categoria != null || materia != null

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.filtro_titulo),
                style = MaterialTheme.typography.titleLarge
            )

            // Prioridad
            Text(
                text = stringResource(R.string.filtro_prioridad),
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Prioridad.entries.forEach { opcion ->
                    ChipFiltro(
                        texto = stringResource(
                            when (opcion) {
                                Prioridad.ALTA -> R.string.prio_alta
                                Prioridad.MEDIA -> R.string.prio_media
                                Prioridad.BAJA -> R.string.prio_baja
                            }
                        ),
                        seleccionado = prioridad == opcion,
                        onClick = { onPrioridad(if (prioridad == opcion) null else opcion) }
                    )
                }
            }

            // Fecha límite
            Text(
                text = stringResource(R.string.filtro_fecha_limite),
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UrgenciaFecha.entries.forEach { opcion ->
                    ChipFiltro(
                        texto = stringResource(opcion.etiqueta),
                        seleccionado = urgencia == opcion,
                        onClick = { onUrgencia(if (urgencia == opcion) null else opcion) }
                    )
                }
            }

            // Categoría
            if (categoriasEnUso.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.filtro_categoria),
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoriasEnUso.forEach { opcion ->
                        ChipFiltro(
                            texto = etiquetaCategoria(opcion),
                            seleccionado = categoria == opcion,
                            onClick = { onCategoria(if (categoria == opcion) null else opcion) }
                        )
                    }
                }
            }

            // Materia
            if (mostrarMaterias && materias.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.filtro_materia),
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    materias.forEach { opcion ->
                        ChipFiltro(
                            texto = opcion.nombre,
                            seleccionado = materia == opcion.idMateria,
                            onClick = {
                                onMateria(if (materia == opcion.idMateria) null else opcion.idMateria)
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                TextButton(onClick = onLimpiar, enabled = hayFiltros) {
                    Text(stringResource(R.string.filtro_limpiar))
                }
                Button(onClick = onDismiss) {
                    Text(stringResource(R.string.accion_listo))
                }
            }
        }
    }
}




// ======================= Tarjeta de tarea =======================

@Composable
private fun TarjetaTarea(
    item: TareaConMateria,
    mostrarMateria: Boolean,
    onCompletadaChange: (Boolean) -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val tarea = item.tarea
    val colores = MaterialTheme.colorScheme
    val completada = tarea.estado == EstadoTarea.COMPLETADA
    // Vencida = ya pasó su fecha límite y no está completada
    val vencida = tarea.vencidaSinCompletar()
    val gris = colores.onSurface.copy(alpha = 0.38f)
    val prioridad = if (vencida) {
        ColoresPrioridad(gris, colores.onSurface.copy(alpha = 0.12f), gris)
    } else {
        tarea.prioridad.colores()
    }
    val urgente = !completada && !vencida && esUrgente(tarea.fechaLimite)

    val colorTexto = when {
        vencida -> gris
        completada -> colores.onSurfaceVariant
        else -> colores.onSurface
    }
    val colorFecha = when {
        vencida -> gris
        urgente -> colores.error
        else -> colores.onSurfaceVariant
    }
    val colorSecundario = if (vencida) gris else colores.onSurfaceVariant
    val iconoFecha = when {
        completada -> Icons.Rounded.DoneAll
        urgente || vencida -> Icons.Outlined.Schedule
        else -> Icons.Outlined.Event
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
            // Barra lateral de prioridad
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(if (completada) Color.Transparent else prioridad.barra)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(checked = completada, onCheckedChange = onCompletadaChange)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 4.dp, end = 8.dp)
                ) {
                    // Nombre de la materia
                    if (mostrarMateria) {
                        Text(
                            text = item.materia.nombre,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (vencida) gris else colores.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    if (completada) {
                        EtiquetaEstado(
                            texto = stringResource(R.string.estado_completada),
                            colorFondo = colores.secondaryContainer,
                            colorContenido = colores.onSecondaryContainer,
                            icono = Icons.Outlined.CheckCircle
                        )
                    } else {
                        EtiquetaEstado(
                            texto = stringResource(tarea.prioridad.etiqueta),
                            colorFondo = prioridad.fondo,
                            colorContenido = prioridad.contenido,
                            icono = tarea.prioridad.icono
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = tarea.titulo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorTexto,
                        textDecoration = if (completada) TextDecoration.LineThrough else null
                    )

                    if (tarea.descripcion.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tarea.descripcion,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorSecundario,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = iconoFecha,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = colorFecha
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = textoFechaLimite(tarea.fechaLimite, tarea.horaLimite),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorFecha
                        )
                    }
                }

                // Menú de tres puntos: editar y eliminar
                var menuAbierto by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { menuAbierto = true }) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = stringResource(R.string.cd_mas_opciones)
                        )
                    }
                    DropdownMenu(
                        expanded = menuAbierto,
                        onDismissRequest = { menuAbierto = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.accion_editar)) },
                            leadingIcon = {
                                Icon(Icons.Outlined.Edit, contentDescription = null)
                            },
                            onClick = {
                                menuAbierto = false
                                onEditar()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.accion_eliminar)) },
                            leadingIcon = {
                                Icon(Icons.Outlined.Delete, contentDescription = null)
                            },
                            onClick = {
                                menuAbierto = false
                                onEliminar()
                            }
                        )
                    }
                }
            }
        }
    }
}

private data class ColoresPrioridad(val barra: Color, val fondo: Color, val contenido: Color)

@Composable
private fun Prioridad.colores(): ColoresPrioridad {
    val c = MaterialTheme.colorScheme
    return when (this) {
        Prioridad.ALTA -> ColoresPrioridad(c.error, c.errorContainer, c.onErrorContainer)
        Prioridad.MEDIA -> ColoresPrioridad(c.tertiary, c.tertiaryContainer, c.onTertiaryContainer)
        Prioridad.BAJA -> ColoresPrioridad(c.primary, c.primaryContainer, c.onPrimaryContainer)
    }
}