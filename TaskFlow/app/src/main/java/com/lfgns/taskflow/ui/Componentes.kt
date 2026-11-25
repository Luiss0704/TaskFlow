package com.lfgns.taskflow.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.lfgns.taskflow.R
import com.lfgns.taskflow.data.AppScreens

// Avatar circular.
@Composable
fun AvatarUsuario(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(40.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Icon(
            imageVector = Icons.Outlined.Person,
            contentDescription = stringResource(R.string.cd_perfil),
            modifier = Modifier.padding(8.dp),
            tint = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

// Chip de filtro (Todas, Pendientes, categorías, etc.).
@Composable
fun ChipFiltro(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        label = { Text(texto) },
        leadingIcon = if (seleccionado) {
            {
                Icon(
                    imageVector = Icons.Rounded.Done,
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            }
        } else null,
        shape = CircleShape,
        border = null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = colores.surfaceContainerHigh,
            labelColor = colores.onSurfaceVariant,
            selectedContainerColor = colores.primary,
            selectedLabelColor = colores.onPrimary,
            selectedLeadingIconColor = colores.onPrimary
        )
    )
}

// Chip "+ Nueva categoría"
@Composable
fun ChipAgregarCategoria(onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(stringResource(R.string.chip_categoria_nueva)) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(AssistChipDefaults.IconSize)
            )
        },
        shape = CircleShape
    )
}

// Etiquetas pequeñas
@Composable
fun EtiquetaEstado(
    texto: String,
    colorFondo: Color,
    colorContenido: Color,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = colorFondo,
        contentColor = colorContenido
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icono != null) {
                Icon(imageVector = icono, contentDescription = null, modifier = Modifier.size(14.dp))
            }
            Text(text = texto, style = MaterialTheme.typography.labelSmall)
        }
    }
}



// Botón "+ Nueva"
@Composable
fun BotonNueva(onClick: () -> Unit) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        icon = { Icon(imageVector = Icons.Rounded.Add, contentDescription = null) },
        text = { Text(stringResource(R.string.btn_nueva)) },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    )
}



// ---------- Barra de navegación inferior ----------

enum class DestinoInferior(@StringRes val etiqueta: Int, val icono: ImageVector) {
    MATERIAS(R.string.nav_materias, Icons.Outlined.Book),
    TAREAS(R.string.nav_tareas, Icons.Outlined.CheckBox),
    CALENDARIO(R.string.nav_calendario, Icons.Outlined.CalendarToday),
    PERFIL(R.string.nav_perfil, Icons.Outlined.Person)
}

@Composable
fun BarraInferior(
    seleccionado: DestinoInferior,
    onNavegar: (DestinoInferior) -> Unit
) {
    NavigationBar {
        DestinoInferior.entries.forEach { destino ->
            NavigationBarItem(
                selected = destino == seleccionado,
                onClick = { onNavegar(destino) },
                icon = { Icon(imageVector = destino.icono, contentDescription = null) },
                label = { Text(stringResource(destino.etiqueta)) }
            )
        }
    }
}
