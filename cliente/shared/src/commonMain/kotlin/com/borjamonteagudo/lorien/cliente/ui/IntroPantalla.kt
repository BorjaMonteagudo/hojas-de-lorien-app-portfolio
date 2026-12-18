package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.borjamonteagudo.lorien.cliente.esEscritorio

/**
 * Cabecera de las pantallas principales
 */
@Composable
fun IntroPantalla(
    etiqueta: String, titulo: String, subtitulo: String, modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(top = 20.dp, bottom = 10.dp)) {
        if (!esEscritorio) {
            Marca()
        }
        Text(
            text = etiqueta.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(top = 38.dp)
        )
        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier
                .padding(top = 7.dp)
                .widthIn(max = 350.dp)
        )
        if (subtitulo.isNotEmpty()) {
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}