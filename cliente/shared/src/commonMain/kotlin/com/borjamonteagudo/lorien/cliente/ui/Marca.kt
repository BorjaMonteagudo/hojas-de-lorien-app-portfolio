package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.ui.tema.Contenedor
import com.borjamonteagudo.lorien.cliente.ui.tema.cinzel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource


@Composable
fun Marca(sobreOscuro: Boolean = false, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        // Icono del logo dentro del cuadrado verde
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (sobreOscuro) Color.White else MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(if (sobreOscuro) Res.drawable.logo_marca_claro else Res.drawable.logo_icono),
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(Modifier.width(10.dp))

        Column {
            Text(
                text = stringResource(Res.string.marca_nombre),
                style = TextStyle(
                    fontFamily = cinzel(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    lineHeight = 18.sp
                ),
                color = if (sobreOscuro) Color.White else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(Res.string.marca_lugar).uppercase(),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.sp,
                    lineHeight = 13.5.sp,
                    letterSpacing = 0.81.sp
                ),
                color = if (sobreOscuro) Contenedor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 3.dp)
            )
        }
    }
}