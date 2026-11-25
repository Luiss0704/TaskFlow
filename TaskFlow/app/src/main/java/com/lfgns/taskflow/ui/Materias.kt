package com.lfgns.taskflow.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.lfgns.taskflow.R
import com.lfgns.taskflow.data.AppScreens
import com.lfgns.taskflow.data.Categorias
import com.lfgns.taskflow.data.EstadoTarea
import com.lfgns.taskflow.data.MateriaConTareas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MateriasScreen(
    navController: NavController,
    viewModel: MateriasViewModel = viewModel()
) {
    val materias by viewModel.materias.collectAsStateWithLifecycle()
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()
    val categoriasPersonalizadas by viewModel.categoriasPersonalizadas.collectAsStateWithLifecycle()
    val coloresPersonalizados by viewModel.coloresPersonalizados.collectAsStateWithLifecycle()
    val seleccionadas by viewModel.seleccionadas.collectAsStateWithLifecycle()
    val nombreUsuario by viewModel.nombreUsuario.collectAsStateWithLifecycle()

    var filtro by rememberSaveable { mutableStateOf<String?>(null) }
    var buscando by rememberSaveable { mutableStateOf(false) }
    var consulta by rememberSaveable { mutableStateOf("") }

    var mostrarFormulario by rememberSaveable { mutableStateOf(false) }
    var materiaEditando by rememberSaveable { mutableStateOf<Long?>(null) }
    var mostrarConfirmacion by rememberSaveable { mutableStateOf(false) }

    var mostrarDialogoCategoria by rememberSaveable { mutableStateOf(false) }
    var mostrarAdministrar by rememberSaveable { mutableStateOf(false) }
    var categoriaEditando by rememberSaveable { mutableStateOf<String?>(null) }
    var categoriaPorEliminar by rememberSaveable { mutableStateOf<String?>(null) }
    var mostrarDialogoColor by rememberSaveable { mutableStateOf(false) }
    var mostrarAdministrarColores by rememberSaveable { mutableStateOf(false) }
    var colorEditando by rememberSaveable { mutableStateOf<String?>(null) }

    val haptic = LocalHapticFeedback.current
    val enSeleccion = seleccionadas.isNotEmpty()

    val etiquetas: Map<String, String> = (categorias + "").associateWith { etiquetaCategoria(it) }

    LaunchedEffect(categorias) {
        if (filtro != null && filtro !in categorias) filtro = null
    }

    BackHandler(enabled = enSeleccion || buscando) {
        if (enSeleccion) {
            viewModel.limpiarSeleccion()
        } else {
            buscando = false
            consulta = ""
        }
    }

    Scaffold(
        topBar = {
            when {
                enSeleccion -> TopAppBar(
                    title = {
                        Text(
                            text = pluralStringResource(
                                R.plurals.lbl_seleccionadas,
                                seleccionadas.size,
                                seleccionadas.size
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { viewModel.limpiarSeleccion() }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_cerrar_seleccion)
                            )
                        }
                    },
                    actions = {
                        // Editar solo con una materia seleccionada; con más se deshabilita
                        IconButton(
                            enabled = seleccionadas.size == 1,
                            onClick = { materiaEditando = seleccionadas.first() }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.cd_editar)
                            )
                        }
                        IconButton(onClick = { mostrarConfirmacion = true }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.cd_eliminar_seleccion)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                )

                buscando -> TopAppBar(
                    title = {
                        CampoBusqueda(
                            consulta = consulta,
                            onConsultaChange = { consulta = it },
                            onCerrar = {
                                buscando = false
                                consulta = ""
                            },
                            pista = R.string.buscar_materias_hint,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                )

                else -> TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.lbl_materias),
                            style = MaterialTheme.typography.headlineSmall
                        )
                    },
                    actions = {
                        IconButton(onClick = { buscando = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.cd_buscar)
                            )
                        }
                        AvatarUsuario()
                        Spacer(modifier = Modifier.width(16.dp))
                    }
                )
            }
        },
        bottomBar = {
            BarraInferior(
                seleccionado = DestinoInferior.MATERIAS,
                onNavegar = { navController.irA(it) }
            )
        },
        floatingActionButton = {
            if (!enSeleccion) BotonNueva(onClick = { mostrarFormulario = true })
        }
    ) { innerPadding ->
        ContenidoMaterias(
            materias = materias,
            categorias = categorias,
            etiquetas = etiquetas,
            filtro = filtro,
            consulta = consulta,
            onFiltroChange = { filtro = it },
            onAgregarCategoria = { mostrarDialogoCategoria = true },
            seleccionadas = seleccionadas,
            nombreUsuario = nombreUsuario,
            onMateriaClick = { item ->
                if (enSeleccion) {
                    viewModel.alternarSeleccion(item.materia.idMateria)
                } else {
                    // Tareas solo de esta materia
                    navController.navigate(AppScreens.Tareas.crearRuta(item.materia.idMateria))
                }
            },
            onMateriaLongClick = { item ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.alternarSeleccion(item.materia.idMateria)
            },
            modifier = Modifier.padding(innerPadding)
        )
    }




    // ---------- Formularios y diálogos ----------

    if (mostrarFormulario) {
        FormularioMateria(
            materiaInicial = null,
            categorias = categorias,
            coloresPersonalizados = coloresPersonalizados,
            onAgregarCategoria = { mostrarDialogoCategoria = true },
            onAdministrarCategorias = { mostrarAdministrar = true },
            onAgregarColor = { mostrarDialogoColor = true },
            onAdministrarColores = { mostrarAdministrarColores = true },
            onDismiss = { mostrarFormulario = false },
            onGuardar = { nombre, docente, categoria, colorHex ->
                viewModel.crearMateria(nombre, docente, categoria, colorHex)
                mostrarFormulario = false
            }
        )
    }

    // Editar la materia seleccionada
    val materiaParaEditar = materias.firstOrNull { it.materia.idMateria == materiaEditando }?.materia
    if (materiaParaEditar != null) {
        FormularioMateria(
            materiaInicial = materiaParaEditar,
            categorias = categorias,
            coloresPersonalizados = coloresPersonalizados,
            onAgregarCategoria = { mostrarDialogoCategoria = true },
            onAdministrarCategorias = { mostrarAdministrar = true },
            onAgregarColor = { mostrarDialogoColor = true },
            onAdministrarColores = { mostrarAdministrarColores = true },
            onDismiss = { materiaEditando = null },
            onGuardar = { nombre, docente, categoria, colorHex ->
                viewModel.actualizarMateria(
                    materiaParaEditar.copy(
                        nombre = nombre,
                        docente = docente,
                        categoria = categoria,
                        colorHex = colorHex
                    )
                )
                materiaEditando = null
                viewModel.limpiarSeleccion()
            }
        )
    }

    if (mostrarDialogoCategoria) {
        DialogoCategoria(
            titulo = R.string.dlg_categoria_titulo,
            valorInicial = "",
            existentes = etiquetas.values.toList(),
            onDismiss = { mostrarDialogoCategoria = false },
            onGuardar = {
                viewModel.agregarCategoria(it)
                mostrarDialogoCategoria = false
            }
        )
    }

    if (mostrarAdministrar) {
        DialogoAdministrarCategorias(
            personalizadas = categoriasPersonalizadas,
            onEditar = { categoriaEditando = it },
            onEliminar = { categoriaPorEliminar = it },
            onDismiss = { mostrarAdministrar = false }
        )
    }

    categoriaEditando?.let { anterior ->
        DialogoCategoria(
            titulo = R.string.dlg_categoria_editar_titulo,
            valorInicial = anterior,
            existentes = etiquetas.values.filter { !it.equals(anterior, ignoreCase = true) },
            onDismiss = { categoriaEditando = null },
            onGuardar = {
                viewModel.renombrarCategoria(anterior, it)
                categoriaEditando = null
            }
        )
    }

    categoriaPorEliminar?.let { nombre ->
        AlertDialog(
            onDismissRequest = { categoriaPorEliminar = null },
            title = { Text(stringResource(R.string.dlg_categoria_eliminar_titulo, nombre)) },
            text = { Text(stringResource(R.string.dlg_categoria_eliminar_mensaje)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarCategoria(nombre)
                    categoriaPorEliminar = null
                }) { Text(stringResource(R.string.accion_eliminar)) }
            },
            dismissButton = {
                TextButton(onClick = { categoriaPorEliminar = null }) {
                    Text(stringResource(R.string.accion_cancelar))
                }
            }
        )
    }

    if (mostrarDialogoColor) {
        DialogoColor(
            titulo = R.string.dlg_color_titulo,
            valorInicial = null,
            existentes = coloresMateria + coloresPersonalizados,
            onDismiss = { mostrarDialogoColor = false },
            onGuardar = {
                viewModel.agregarColor(it)
                mostrarDialogoColor = false
            }
        )
    }

    if (mostrarAdministrarColores) {
        DialogoAdministrarColores(
            personalizados = coloresPersonalizados,
            onEditar = { colorEditando = it },
            onEliminar = { viewModel.eliminarColor(it) },
            onDismiss = { mostrarAdministrarColores = false }
        )
    }

    colorEditando?.let { anterior ->
        DialogoColor(
            titulo = R.string.dlg_color_editar_titulo,
            valorInicial = anterior,
            existentes = (coloresMateria + coloresPersonalizados).filter { it != anterior },
            onDismiss = { colorEditando = null },
            onGuardar = {
                viewModel.editarColor(anterior, it)
                colorEditando = null
            }
        )
    }

    if (mostrarConfirmacion && enSeleccion) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacion = false },
            title = {
                Text(
                    pluralStringResource(
                        R.plurals.dlg_eliminar_titulo,
                        seleccionadas.size,
                        seleccionadas.size
                    )
                )
            },
            text = { Text(stringResource(R.string.dlg_eliminar_mensaje)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarSeleccionadas()
                    mostrarConfirmacion = false
                }) { Text(stringResource(R.string.accion_eliminar)) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmacion = false }) {
                    Text(stringResource(R.string.accion_cancelar))
                }
            }
        )
    }
}

@Composable
private fun ContenidoMaterias(
    materias: List<MateriaConTareas>,
    categorias: List<String>,
    etiquetas: Map<String, String>,
    filtro: String?,
    consulta: String,
    onFiltroChange: (String?) -> Unit,
    onAgregarCategoria: () -> Unit,
    seleccionadas: Set<Long>,
    nombreUsuario: String,
    onMateriaClick: (MateriaConTareas) -> Unit,
    onMateriaLongClick: (MateriaConTareas) -> Unit,
    modifier: Modifier = Modifier
) {
    // Filtra por categoría y por lo que se escribe en la búsqueda
    val visibles = remember(materias, filtro, consulta, etiquetas) {
        materias.filter { item ->
            val categoria = item.materia.categoria
            val categoriaOk = filtro == null || categoria == filtro
            val busquedaOk = consulta.isBlank() ||
                    coincide(item.materia.nombre, consulta) ||
                    coincide(etiquetas[categoria] ?: categoria, consulta)
            categoriaOk && busquedaOk
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = if (nombreUsuario.isBlank()) {
                    stringResource(R.string.lbl_saludo_sin_nombre)
                } else {
                    stringResource(R.string.lbl_saludo, nombreUsuario)
                },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Chips de categorías
        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    ChipFiltro(
                        texto = stringResource(R.string.chip_todas),
                        seleccionado = filtro == null,
                        onClick = { onFiltroChange(null) }
                    )
                }
                items(categorias) { categoria ->
                    ChipFiltro(
                        texto = etiquetaCategoria(categoria),
                        seleccionado = filtro == categoria,
                        onClick = { onFiltroChange(categoria) }
                    )
                }
                if (categorias.size < Categorias.MAXIMO) {
                    item { ChipAgregarCategoria(onClick = onAgregarCategoria) }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.lbl_mis_asignaturas),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(R.string.lbl_en_curso, visibles.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (visibles.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(
                        if (materias.isEmpty()) R.string.msg_sin_materias
                        else R.string.msg_sin_resultados
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        }

        items(visibles, key = { it.materia.idMateria }) { item ->
            TarjetaMateria(
                item = item,
                seleccionada = item.materia.idMateria in seleccionadas,
                onClick = { onMateriaClick(item) },
                onLongClick = { onMateriaLongClick(item) }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TarjetaMateria(
    item: MateriaConTareas,
    seleccionada: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val colores = MaterialTheme.colorScheme

    val tareas = item.tareas
    val pendientes = tareas.filter { it.estado == EstadoTarea.PENDIENTE }
    val proxima = pendientes.minByOrNull { "${it.fechaLimite} ${it.horaLimite}" }
    val avance = if (tareas.isEmpty()) 0f
    else (tareas.size - pendientes.size).toFloat() / tareas.size
    val urgente = proxima != null && esUrgente(proxima.fechaLimite)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionada) colores.secondaryContainer
            else colores.surfaceContainerLowest
        ),
        border = if (seleccionada) BorderStroke(2.dp, colores.primary) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                IconoMateria(item)
                when {
                    seleccionada -> Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = colores.primary
                    )
                    tareas.isNotEmpty() -> EtiquetaPendientes(
                        cantidad = pendientes.size,
                        urgente = urgente
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = item.materia.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (tareas.isEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.lbl_sin_tareas),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colores.onSurfaceVariant
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (proxima != null) {
                        Icon(
                            imageVector = Icons.Outlined.Event,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (urgente) colores.error else colores.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = proxima.titulo,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = colores.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.lbl_al_dia),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colores.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.lbl_avance),
                        style = MaterialTheme.typography.labelMedium,
                        color = colores.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.lbl_porcentaje, (avance * 100).toInt()),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { avance },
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

@Composable
private fun IconoMateria(item: MateriaConTareas) {
    val fondo = item.materia.colorHex.aColor()
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = fondo,
        contentColor = colorSobre(fondo)
    ) {
        Icon(
            imageVector = iconoCategoria(item.materia.categoria),
            contentDescription = null,
            modifier = Modifier
                .padding(8.dp)
                .size(24.dp)
        )
    }
}

@Composable
private fun EtiquetaPendientes(cantidad: Int, urgente: Boolean) {
    val colores = MaterialTheme.colorScheme
    val texto = stringResource(R.string.lbl_pendientes_corto, cantidad)
    when {
        cantidad == 0 -> EtiquetaEstado(
            texto = texto,
            colorFondo = colores.primaryContainer,
            colorContenido = colores.onPrimaryContainer,
            icono = Icons.Rounded.DoneAll
        )
        urgente -> EtiquetaEstado(
            texto = texto,
            colorFondo = colores.errorContainer,
            colorContenido = colores.onErrorContainer
        )
        else -> EtiquetaEstado(
            texto = texto,
            colorFondo = colores.surfaceContainerHighest,
            colorContenido = colores.onSurfaceVariant
        )
    }
}