package com.borjamonteagudo.lorien.cliente.ui.valoraciones

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.Valoracion
import com.borjamonteagudo.lorien.cliente.modelo.ValoracionesEvento
import com.borjamonteagudo.lorien.cliente.ui.CabeceraEscritorio
import com.borjamonteagudo.lorien.cliente.ui.Estrellas
import com.borjamonteagudo.lorien.cliente.ui.diaDe
import com.borjamonteagudo.lorien.cliente.ui.mesCortoDe
import com.borjamonteagudo.lorien.cliente.ui.tema.Contenedor
import com.borjamonteagudo.lorien.cliente.ui.tema.OroClaro
import com.borjamonteagudo.lorien.cliente.ui.tema.PrimarioOscuro
import com.borjamonteagudo.lorien.cliente.ui.tema.SuperficieVariante
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/**
 * Valoraciones de un evento (gestion), media, estrellas y comentarios
 */
@Composable
fun ValoracionesPantalla(
    viewModel: ValoracionesViewModel,
    alVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.cargar() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState())
    ) {
        when (val actual = estado) {
            is ValoracionesEstado.Cargando -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth().padding(60.dp)
            ) {
                CircularProgressIndicator()
            }

            is ValoracionesEstado.Error -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().padding(60.dp)
            ) {
                Text(text = actual.mensaje, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { viewModel.cargar() }) {
                    Text(stringResource(Res.string.tentar_de_novo))
                }
            }

            is ValoracionesEstado.Datos -> {
                val datos = actual.valoraciones
                CabeceraEscritorio(
                    etiqueta = stringResource(Res.string.crear_evento_etiqueta),
                    titulo = stringResource(Res.string.valoracions_titulo),
                    subtitulo = datos.evento.titulo
                )

                Column(modifier = Modifier.padding(horizontal = 42.dp, vertical = 24.dp)) {
                    //Volver a los eventos
                    Text(
                        text = "← " + stringResource(Res.string.inscritos_volver),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { alVolver() }
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    if (datos.total == 0) {
                        Text(
                            text = stringResource(Res.string.valoracions_sen),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        TarjetaResumen(datos)
                        Spacer(modifier = Modifier.height(20.dp))
                        TarjetaComentarios(datos)
                    }
                }
            }
        }
    }
}

/**
 * Tarjeta de arriba, media grande con estrellas
 */
@Composable
private fun TarjetaResumen(datos: ValoracionesEvento) {
    val media = datos.media ?: 0.0
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .widthIn(max = 640.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .padding(24.dp)
    ) {
        //Media(4,8)y estrellas, total 8 valoraciones
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(160.dp)) {
            Text(
                text = mediaConComa(media),
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 44.sp, fontWeight = FontWeight.ExtraBold)
            )
            Estrellas(puntuacion = media.roundToInt(), tamano = 16.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = textoTotal(datos.total),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        //Línea vertical
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .width(1.dp)
                .height(100.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
        //Barras, el reparto[0] son las de 5 estrellas, reparto[4] las de 1
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            datos.reparto.forEachIndexed { posicion, cantidad ->
                BarraReparto(estrellas = 5 - posicion, cantidad = cantidad, total = datos.total)
            }
        }
    }
}

/**
 * Una barra, el número de estrellas, la barra rellena según cuántas hay, y el número
 */
@Composable
private fun BarraReparto(estrellas: Int, cantidad: Long, total: Int) {
    //Qué parte de la barra se rellena: de 0 (ninguna) a 1 (todas)
    val parte = if (total == 0) 0f else cantidad.toFloat() / total
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = estrellas.toString(),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(14.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(SuperficieVariante)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(parte)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(99.dp))
                    .background(OroClaro)
            )
        }
        Text(
            text = cantidad.toString(),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(28.dp)
        )
    }
}

/**
 * Tarjeta de los comentarios, con una fila por valoración
 */
@Composable
private fun TarjetaComentarios(datos: ValoracionesEvento) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp)
        ) {
            Text(
                text = stringResource(Res.string.valoracions_comentarios),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = textoTotal(datos.total),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        datos.valoraciones.forEach { valoracion ->
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FilaValoracion(valoracion)
        }
    }
}

/**
 * Una valoración, iniciales, nombre, estrellas, comentario y fecha
 */
@Composable
private fun FilaValoracion(valoracion: Valoracion) {
    val nombre = valoracion.nombre
    val fecha = valoracion.fechaValoracion
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 14.dp)
    ) {
        //Círculo con las iniciales
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(32.dp).clip(CircleShape).background(Contenedor)
        ) {
            Text(
                text = iniciales(valoracion),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.sp
                ),
                color = PrimarioOscuro
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (nombre == null) stringResource(Res.string.inscritos_persoa_eliminada)
                    else "$nombre ${valoracion.apellidos ?: ""}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Estrellas(puntuacion = valoracion.puntuacion, tamano = 12.sp, espacio = 1.dp)
            }
            valoracion.comentario?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        //Fecha
        Text(
            text = "${diaDe(fecha)} ${mesCortoDe(fecha).lowercase()} ${fecha.substring(0, 4)}",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Texto total de valoraciones
 */
@Composable
private fun textoTotal(total: Int): String =
    if (total == 1) stringResource(Res.string.valoracions_total_unha)
    else stringResource(Res.string.valoracions_total, total)

/**
 * Valoracion media con coma en vez de punto
 */
private fun mediaConComa(media: Double): String =
    ((media * 10).roundToInt() / 10.0).toString().replace('.', ',')

/**
 * Iniciales, primera letra del nombre y de los apellidos
 */
private fun iniciales(valoracion: Valoracion): String {
    val primera = valoracion.nombre?.firstOrNull() ?: return "?"
    val segunda = valoracion.apellidos?.firstOrNull() ?: ' '
    return "$primera$segunda".trim().uppercase()
}