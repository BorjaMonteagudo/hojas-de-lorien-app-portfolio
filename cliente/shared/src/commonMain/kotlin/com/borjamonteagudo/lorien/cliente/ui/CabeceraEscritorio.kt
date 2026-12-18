package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Cabecera para las pantallas de escitorio
 */
@Composable
fun CabeceraEscritorio(
    etiqueta: String,
    titulo: String,
    subtitulo: String,
    modifier: Modifier = Modifier,
    accion: (@Composable () -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(start = 42.dp, end = 42.dp, top = 30.dp, bottom = 26.dp),
    ) {
        Column(
            modifier = modifier.weight(1f)
        ) {
            Text(
                text = etiqueta.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 40.sp, lineHeight = 60.sp, letterSpacing = (-1.2).sp
                ),
                modifier = Modifier.padding(top = 5.dp)
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        if (accion != null) {
            accion()
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}