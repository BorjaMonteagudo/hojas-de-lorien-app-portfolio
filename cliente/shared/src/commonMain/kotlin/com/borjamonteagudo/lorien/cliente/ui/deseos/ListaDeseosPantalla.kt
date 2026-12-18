package com.borjamonteagudo.lorien.cliente.ui.deseos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.Deseo
import com.borjamonteagudo.lorien.cliente.ui.PortadaLibro
import com.borjamonteagudo.lorien.cliente.ui.detalle.CabeceraVolver
import com.borjamonteagudo.lorien.cliente.ui.tema.Contenedor
import com.borjamonteagudo.lorien.cliente.ui.tema.Error
import com.borjamonteagudo.lorien.cliente.ui.tema.ErrorFondo
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Lista de deseos, libros con portada y papelera y botón para añadir
 */
@Composable
fun ListaDeseosPantalla(
    viewModel: ListaDeseosViewModel,
    alVolver: () -> Unit,
    alEngadir: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val avisos = remember { SnackbarHostState() }
    val textoDesfacer = stringResource(Res.string.desexos_desfacer)

    // Carga cada vez que se entra (también al volver de añadir un libro)
    LaunchedEffect(Unit) { viewModel.cargar() }

    // Aviso «Eliminaches …» con Desfacer. Un solo efecto que escucha (lección de ayer):
    // se marca como visto al momento y el aviso no se corta
    LaunchedEffect(Unit) {
        viewModel.eliminado.collect { deseo ->
            if (deseo != null) {
                viewModel.eliminadoVisto()
                val resultado = avisos.showSnackbar(
                    message = getString(Res.string.desexos_eliminado, deseo.libro.titulo),
                    actionLabel = textoDesfacer,
                    duration = SnackbarDuration.Short
                )
                if (resultado == SnackbarResult.ActionPerformed) {
                    viewModel.desfacer(deseo)
                }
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
            CabeceraVolver(titulo = stringResource(Res.string.perfil_desexos), alVolver = alVolver)

            // Contenido: ocupa todo el espacio y deja el botón abajo
            Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (val actual = estado) {
                        is ListaDeseosEstado.Cargando ->
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                        is ListaDeseosEstado.Error ->
                            Text(
                                text = actual.mensaje,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.align(Alignment.Center)
                            )

                        is ListaDeseosEstado.Datos ->
                            if (actual.deseos.isEmpty()) {
                                ListaBaleira(modifier = Modifier.align(Alignment.Center))
                            } else {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(vertical = 12.dp)
                                ) {
                                    items(actual.deseos, key = { it.id }) { deseo ->
                                        TarjetaDeseo(deseo = deseo, alEliminar = { viewModel.eliminar(deseo) })
                                    }
                                }
                            }
                    }
                }
            }
            Button(
                onClick = alEngadir,
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp)
            ) {
                Text(stringResource(Res.string.desexos_engadir))
            }
            Spacer(Modifier.height(12.dp))
        }

        SnackbarHost(
            hostState = avisos,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp)
        ) { datos ->
            Snackbar(snackbarData = datos, actionColor = Contenedor)
        }
    }
}

/**
 * Tarjeta de un libro: portada, título, autoría y papelera roja
 */
@Composable
private fun TarjetaDeseo(deseo: Deseo, alEliminar: () -> Unit) {
    val forma = RoundedCornerShape(16.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma)
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        PortadaLibro(url = deseo.libro.portadaUrl)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = deseo.libro.titulo,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            deseo.libro.autor?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        // Papelera roja, como «Eliminar conta»
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ErrorFondo)
                .clickable { alEliminar() }
        ) {
            Icon(
                painter = painterResource(Res.drawable.icono_papelera),
                contentDescription = stringResource(Res.string.xestion_eliminar_confirmar),
                tint = Error,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Mensaje cuando la lista está vacía
 */
@Composable
private fun ListaBaleira(modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier.padding(horizontal = 24.dp)) {
        Text(
            text = stringResource(Res.string.desexos_baleira_titulo),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(Res.string.desexos_baleira_texto),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}