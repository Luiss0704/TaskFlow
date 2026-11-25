package com.lfgns.taskflow.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import com.lfgns.taskflow.R

// Campo de búsqueda con lupa y X para cerrarlo.
@Composable
fun CampoBusqueda(
    consulta: String,
    onConsultaChange: (String) -> Unit,
    onCerrar: () -> Unit,
    @StringRes pista: Int,
    modifier: Modifier = Modifier
) {
    val foco = remember { FocusRequester() }
    LaunchedEffect(Unit) { foco.requestFocus() }

    OutlinedTextField(
        value = consulta,
        onValueChange = onConsultaChange,
        placeholder = { Text(stringResource(pista)) },
        leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = onCerrar) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_cerrar_busqueda)
                )
            }
        },
        singleLine = true,
        shape = CircleShape,
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(foco)
    )
}