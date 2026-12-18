package com.borjamonteagudo.lorien.cliente.ui.novedades

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.Novedad
import com.borjamonteagudo.lorien.cliente.ui.detalle.CabeceraVolver
import org.jetbrains.compose.resources.stringResource

/**
 * Detalle de una novedad
 */
@Composable
fun NovedadPantalla(
    viewModel: NovedadViewModel,
    alVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargar() }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        CabeceraVolver(stringResource(Res.string.novidade_titulo), alVolver)

        when (val actual = estado) {
            is NovedadEstado.Cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            is NovedadEstado.Error -> Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(actual.mensaje)
                TextButton(onClick = { viewModel.cargar() }) {
                    Text(stringResource(Res.string.tentar_de_novo))
                }
            }

            is NovedadEstado.Datos -> ContenidoNovedad(actual.novedad)
        }
    }
}

/**
 * El contenido de la novedad
 */
@Composable
private fun ContenidoNovedad(novedad: Novedad) {
    val uriHandler = LocalUriHandler.current

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        val miniatura = miniaturaYoutube(novedad.url)
        if (miniatura != null) {
            ImagenVideo(miniatura, alto = 200.dp)
        }

        Column(modifier = Modifier.padding(20.dp)) {
            FechaYPastilla(novedad)
            Spacer(Modifier.height(12.dp))
            Text(
                text = novedad.titulo,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (novedad.texto != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = novedad.texto,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (novedad.url != null) {
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { uriHandler.openUri(novedad.url) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(textoBotonEnlace(novedad.url))
                }
            }
        }
    }
}

/**
 * El texto del botón según la red del enlace
 */
@Composable
private fun textoBotonEnlace(url: String): String {
    return when (redDe(url)) {
        "YOUTUBE" -> stringResource(Res.string.novidade_ver_youtube)
        "INSTAGRAM" -> stringResource(Res.string.novidade_ver_instagram)
        else -> stringResource(Res.string.novidade_abrir_ligazon)
    }
}