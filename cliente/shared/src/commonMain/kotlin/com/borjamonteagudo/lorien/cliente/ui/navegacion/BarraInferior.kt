package com.borjamonteagudo.lorien.cliente.ui.navegacion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.borjamonteagudo.lorien.cliente.ui.tema.TextoTerciario
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun BarraInferior(
    secciones: List<SeccionNav>, //Lista secciones
    seleccionada: SeccionNav?, //Activa
    alPulsar: (SeccionNav) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding() // Evita barra quede tapada
                .padding(horizontal = 8.dp, vertical = 9.dp)
        ) {
            secciones.forEach { seccion ->
                val activa = seccion == seleccionada
                val color = if (activa) MaterialTheme.colorScheme.primary else TextoTerciario

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .clickable { alPulsar(seccion) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                ) {
                    Icon(
                        painter = painterResource(seccion.icono),
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(seccion.nombre),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            lineHeight = 13.5.sp,
                            letterSpacing = 0.sp, //LabelSmall trae 1.5, lo anulamos
                            fontWeight = if (activa) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = color,
                        maxLines = 1
                    )
                }
            }

        }
    }
}