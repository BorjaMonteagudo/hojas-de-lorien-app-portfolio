package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.ui.tema.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

/**
 * Pantalla de arranque del móvil con el logo y la frase del día
 * Pasa sola a los 5 segundos o antes si se toca
 */
@Composable
fun ArranquePantalla(alContinuar: () -> Unit) {
    val frases = stringArrayResource(Res.array.arranque_frases)
    val autores = stringArrayResource(Res.array.arranque_autores)
    //Cada día del año toca una frase distinta
    val numero = (hoy().dayOfYear - 1) % frases.size

    LaunchedEffect(Unit) {
        delay(5000)
        alContinuar()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(FondoArranque)
            .pointerInput(Unit) { detectTapGestures { alContinuar() } }
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        //Logo en un círculo
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(120.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clip(CircleShape)
                .drawBehind {
                    drawCircle(
                        color = OroClaro,
                        radius = size.minDimension / 2 - 8.dp.toPx(),
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
                        )
                    )
                }
        ) {
            Image(
                painter = painterResource(Res.drawable.logo_icono),
                contentDescription = null,
                modifier = Modifier.size(84.dp)
            )
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(Res.string.marca_nombre),
            style = TextStyle(fontFamily = cinzel(), fontWeight = FontWeight.Bold, fontSize = 28.sp),
            color = Color.White
        )
        Text(
            text = stringResource(Res.string.marca_lugar).uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
            color = OroClaro,
            modifier = Modifier.padding(top = 8.dp)
        )

        //Tarjeta con la frase
        Spacer(Modifier.height(40.dp))
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp)
        ) {
            Text(
                text = stringResource(Res.string.arranque_frase_titulo).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = Ocre
            )
            Text(
                text = frases[numero],
                style = TextStyle(fontFamily = lora(), fontSize = 21.sp, lineHeight = 30.sp),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 10.dp)
            )
            Text(
                text = autores[numero],
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}