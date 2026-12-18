package com.borjamonteagudo.lorien.cliente.ui.deseos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.ui.CampoBuscar
import com.borjamonteagudo.lorien.cliente.ui.ResultadosBusqueda
import com.borjamonteagudo.lorien.cliente.ui.TarjetaLibroGoogle
import com.borjamonteagudo.lorien.cliente.ui.detalle.CabeceraVolver
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/**
 * Pantalla donde se añade libros a la lista de deseos
 */
@Composable
fun EngadirDeseoPantalla(viewModel: EngadirDeseoViewModel, alVolver: () -> Unit) {
    val busqueda by viewModel.busqueda.collectAsStateWithLifecycle()
    val enLista by viewModel.enLista.collectAsStateWithLifecycle()
    var texto by rememberSaveable { mutableStateOf("") }
    val avisos = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.cargarLista() }
    LaunchedEffect(Unit) {
        viewModel.anadido.collect { titulo ->
            if (titulo != null) {
                viewModel.anadidoVisto()
                avisos.showSnackbar(getString(Res.string.desexos_engadido, titulo))
            }
        }
    }
    LaunchedEffect(Unit) {
        viewModel.errorAccion.collect { mensaje ->
            if (mensaje != null) {
                viewModel.errorVisto()
                avisos.showSnackbar(mensaje)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            CabeceraVolver(titulo = stringResource(Res.string.desexos_engadir_titulo), alVolver = alVolver)
            Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                CampoBuscar(
                    texto = texto,
                    alCambiar = { texto = it },
                    alBuscar = { viewModel.buscar(texto) },
                    modifier = Modifier.padding(top = 8.dp)
                )

                ResultadosBusqueda(estado = busqueda, modifier = Modifier.weight(1f)) { libro ->
                    TarjetaLibroGoogle(libro = libro) {
                        if (libro.googleBooksId in enLista) {
                            PastillaNaLista()
                        } else {
                            BotonAñadir(alPulsar = { viewModel.anadir(libro) })
                        }
                    }
                }
            }
        }
        SnackbarHost(hostState = avisos, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/**
 * Boton Añadir
 */
@Composable
private fun BotonAñadir(alPulsar: () -> Unit) {
    OutlinedButton(
        onClick = alPulsar,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        Text(stringResource(Res.string.desexos_boton_engadir), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun PastillaNaLista() {
    Text(
        text = stringResource(Res.string.desexos_na_lista),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}