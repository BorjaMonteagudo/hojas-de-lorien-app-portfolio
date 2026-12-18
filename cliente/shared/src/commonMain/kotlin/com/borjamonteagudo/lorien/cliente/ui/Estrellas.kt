package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.borjamonteagudo.lorien.cliente.ui.tema.Ocre

/**
 * Estrellas para la puntuación
 */
@Composable
fun Estrellas(
    puntuacion: Int,
    tamano: TextUnit = 16.sp,
    espacio: Dp = 2.dp,
    alPulsar: ((Int) -> Unit)? = null
) {
    Row(horizontalArrangement = Arrangement.spacedBy(espacio)) {
        for (numero in 1..5) {
            Text(
                text = "★",
                fontSize = tamano,
                color = if (numero <= puntuacion) Ocre else MaterialTheme.colorScheme.outlineVariant,
                modifier = if (alPulsar != null) Modifier.clickable { alPulsar(numero) } else Modifier
            )
        }
    }
}