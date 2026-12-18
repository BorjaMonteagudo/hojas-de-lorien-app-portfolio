package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.icono_diario
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.painterResource

/**
 * Portada pequeña de un libro, si no tiene se muestra una caja gris con un icono
 */
@Composable
fun PortadaLibro(url: String?, modifier: Modifier = Modifier) {
    val forma = RoundedCornerShape(8.dp)
    if (url != null) {
        AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.size(width = 48.dp, height = 68.dp).clip(forma)
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(width = 48.dp, height = 68.dp)
                .clip(forma)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Icon(
                painter = painterResource(Res.drawable.icono_diario),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}