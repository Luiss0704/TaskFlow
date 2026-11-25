package com.lfgns.taskflow.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lfgns.taskflow.R

private val seccionesTerminos = listOf(
    R.string.terminos_s1_titulo to R.string.terminos_s1_texto,
    R.string.terminos_s2_titulo to R.string.terminos_s2_texto,
    R.string.terminos_s3_titulo to R.string.terminos_s3_texto,
    R.string.terminos_s4_titulo to R.string.terminos_s4_texto,
    R.string.terminos_s5_titulo to R.string.terminos_s5_texto,
    R.string.terminos_s6_titulo to R.string.terminos_s6_texto,
    R.string.terminos_s7_titulo to R.string.terminos_s7_texto
)

private val seccionesAviso = listOf(
    R.string.aviso_s1_titulo to R.string.aviso_s1_texto,
    R.string.aviso_s2_titulo to R.string.aviso_s2_texto,
    R.string.aviso_s3_titulo to R.string.aviso_s3_texto,
    R.string.aviso_s4_titulo to R.string.aviso_s4_texto,
    R.string.aviso_s5_titulo to R.string.aviso_s5_texto
)

@Composable
fun PantallaTerminos(onAceptar: () -> Unit) {
    val actividad = LocalContext.current.buscarActividad()
    var acepta by rememberSaveable { mutableStateOf(false) }
    var mostrarAviso by rememberSaveable { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.terminos_titulo),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.terminos_subtitulo),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.terminos_intro),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    seccionesTerminos.forEach { (titulo, texto) ->
                        SeccionLegal(titulo = titulo, texto = texto)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { acepta = !acepta },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = acepta, onCheckedChange = { acepta = it })
                Text(
                    text = stringResource(R.string.terminos_acepto),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // No acepto cierra la aplicación
                OutlinedButton(
                    onClick = { actividad?.finish() },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.terminos_no_acepto)) }

                Button(
                    onClick = { mostrarAviso = true },
                    enabled = acepta,
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.terminos_continuar)) }
            }
        }
    }

    if (mostrarAviso) {
        AvisoPrivacidadDialogo(
            textoConfirmar = R.string.aviso_aceptar,
            onConfirmar = onAceptar,
            onDismiss = { mostrarAviso = false },
            textoCancelar = R.string.terminos_no_acepto,
            onCancelar = { actividad?.finish() }
        )
    }
}


@Composable
fun AvisoPrivacidadDialogo(
    @StringRes textoConfirmar: Int,
    onConfirmar: () -> Unit,
    onDismiss: () -> Unit,
    @StringRes textoCancelar: Int? = null,
    onCancelar: () -> Unit = {}
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.8f)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.aviso_titulo),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.aviso_intro),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    seccionesAviso.forEach { (titulo, texto) ->
                        SeccionLegal(titulo = titulo, texto = texto)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    if (textoCancelar != null) {
                        TextButton(onClick = onCancelar) {
                            Text(stringResource(textoCancelar))
                        }
                    }
                    Button(onClick = onConfirmar) {
                        Text(stringResource(textoConfirmar))
                    }
                }
            }
        }
    }
}

@Composable
private fun SeccionLegal(@StringRes titulo: Int, @StringRes texto: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(titulo),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = stringResource(texto),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun Context.buscarActividad(): Activity? {
    var contexto = this
    while (contexto is ContextWrapper) {
        if (contexto is Activity) return contexto
        contexto = contexto.baseContext
    }
    return null
}