package com.borjamonteagudo.lorien.cliente.ui.novedades

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import coil3.compose.AsyncImage
import com.borjamonteagudo.lorien.cliente.modelo.Novedad
import com.borjamonteagudo.lorien.cliente.ui.IntroPantalla
import com.borjamonteagudo.lorien.cliente.ui.fechaDe
import com.borjamonteagudo.lorien.cliente.ui.tema.Ocre
import org.jetbrains.compose.resources.stringResource

/**
 * Lista de novedades del móvil
 */
@Composable
fun NovedadesPantalla(
    viewModel: NovedadesViewModel,
    alPulsarNovedad: (Long) -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargar() }

    //Se ven 10 y sube de 10 en 10
    var cuantas by rememberSaveable { mutableStateOf(10) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            IntroPantalla(
                etiqueta = stringResource(Res.string.novidades_etiqueta),
                titulo = stringResource(Res.string.novidades_titulo),
                subtitulo = stringResource(Res.string.novidades_subtitulo)
            )
        }

        when (val actual = estado) {
            is NovedadesEstado.Cargando -> item {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is NovedadesEstado.Error -> item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(actual.mensaje)
                    TextButton(onClick = { viewModel.cargar() }) {
                        Text(stringResource(Res.string.tentar_de_novo))
                    }
                }
            }

            is NovedadesEstado.Datos -> {
                if (actual.novedades.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(Res.string.novidades_baleiro),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(actual.novedades.take(cuantas)) { novedad ->
                    TarjetaNovedad(novedad, alPulsar = { alPulsarNovedad(novedad.id) })
                }
                //Boton ver mas
                if (cuantas < actual.novedades.size) {
                    item {
                        OutlinedButton(
                            onClick = { cuantas += 10 },
                            shape = RoundedCornerShape(13.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.novidades_ver_mais),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Una novedad de la lista: imagen (si es un vídeo), fecha, pastilla, título, extracto y «Ler máis»
 */
@Composable
private fun TarjetaNovedad(novedad: Novedad, alPulsar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { alPulsar() }
    ) {
        val miniatura = miniaturaYoutube(novedad.url)
        if (miniatura != null) {
            ImagenVideo(miniatura, alto = 150.dp)
        }

        Column(modifier = Modifier.padding(16.dp)) {
            FechaYPastilla(novedad)
            Spacer(Modifier.height(8.dp))
            Text(
                text = novedad.titulo,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (novedad.texto != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = novedad.texto,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(Res.string.novidades_ler_mais),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Fecha en ocre a la izquierda y, si el enlace es de una red, su pastilla a la derecha.
 * La usan la lista y el detalle
 */
@Composable
fun FechaYPastilla(novedad: Novedad) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = fechaDe(novedad.fechaPublicacion).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = Ocre,
            modifier = Modifier.weight(1f)
        )
        val red = redDe(novedad.url)
        if (red != null) {
            Text(
                text = if (red == "YOUTUBE") "▷ $red" else red,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

/**
 * Miniatura del vídeo con un círculo blanco y el «play» en el centro.
 * La usan la lista y el detalle
 */
@Composable
fun ImagenVideo(miniatura: String, alto: Dp) {
    Box(
        modifier = Modifier.fillMaxWidth().height(alto),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = miniatura,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center
        ) {
            Text("▶", color = MaterialTheme.colorScheme.onSurface)
        }
    }
}