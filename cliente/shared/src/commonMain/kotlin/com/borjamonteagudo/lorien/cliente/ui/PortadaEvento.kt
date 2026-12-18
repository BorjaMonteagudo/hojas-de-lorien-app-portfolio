package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.borjamonteagudo.lorien.cliente.modelo.Evento
import com.borjamonteagudo.lorien.cliente.ui.categorias.imagenDeGaleria
import org.jetbrains.compose.resources.painterResource

/**
 * Portada de un evento, la del libro (clubs lectura) o, si no hay libro, la foto de la galería de su categoría (talleres)
 * Si no hay ninguna, no pinta nada y se ve el fondo gris de la caja
 */
@Composable
fun PortadaEvento(evento: Evento, modifier: Modifier = Modifier) {
    val portada = evento.libro?.portadaUrl
    val foto = imagenDeGaleria(evento.categoria.imagen)

    if (portada != null) {
        //Club de lectura
        AsyncImage(
            model = portada,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            onError = { println("Erro ao cargar a imaxe $portada: ${it.result.throwable}") }
        )
    } else if (foto != null) {
        //Taller, foto de la galería
        Image(
            painter = painterResource(foto),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}