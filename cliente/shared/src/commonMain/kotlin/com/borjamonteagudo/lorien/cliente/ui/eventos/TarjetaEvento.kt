package com.borjamonteagudo.lorien.cliente.ui.eventos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.Evento
import com.borjamonteagudo.lorien.cliente.modelo.Modalidad
import com.borjamonteagudo.lorien.cliente.ui.PortadaEvento
import com.borjamonteagudo.lorien.cliente.ui.diaDe
import com.borjamonteagudo.lorien.cliente.ui.horaDe
import com.borjamonteagudo.lorien.cliente.ui.mesCortoDe
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Fila de la lista de eventos.
 * Imagen con fecha , categoria - modalidad, titulo, horario y fecha
 */
@Composable
fun TarjetaEvento(evento: Evento, modifier: Modifier = Modifier) {

    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Imagen
            Box(
                modifier = Modifier
                    .size(width = 108.dp, height = 148.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                //Capa 1 portada del libro o foto del taller
                PortadaEvento(evento, Modifier.matchParentSize())
                //Capa 2 RecuadroFecha
                RecuadroFecha(evento.fechaHoraFin, Modifier.padding(7.dp))
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${evento.categoria.nombre} · ${textoModalidad(evento.modalidad)}".uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.72.sp),
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = evento.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 5.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.icono_reloj),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "${horaDe(evento.fechaHoraInicio)} — ${horaDe(evento.fechaHoraFin)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

            }
            Icon(
                painter = painterResource(Res.drawable.icono_flecha),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

/**
 * Recuadro blanco con el dia y el mes
 */
@Composable
private fun RecuadroFecha(fecha: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .size(width = 44.dp, height = 50.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(diaDe(fecha), style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, lineHeight = 19.sp))
        Text(
            text = mesCortoDe(fecha),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 1.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Texto de la modalidad
 */
@Composable
private fun textoModalidad(modalidad: Modalidad): String = when (modalidad) {
    Modalidad.PRESENCIAL -> stringResource(Res.string.modalidad_presencial)
    Modalidad.ONLINE -> stringResource(Res.string.modalidad_en_linea)
}