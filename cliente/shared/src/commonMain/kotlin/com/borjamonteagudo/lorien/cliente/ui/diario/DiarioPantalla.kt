package com.borjamonteagudo.lorien.cliente.ui.diario

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.LecturaDiario
import com.borjamonteagudo.lorien.cliente.ui.DialogoConfirmacion
import com.borjamonteagudo.lorien.cliente.ui.PortadaLibro
import com.borjamonteagudo.lorien.cliente.ui.detalle.CabeceraVolver
import com.borjamonteagudo.lorien.cliente.ui.fechaDe
import com.borjamonteagudo.lorien.cliente.ui.tema.Error
import com.borjamonteagudo.lorien.cliente.ui.tema.ErrorFondo
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Diario de lectura
 */
@Composable
fun DiarioPantalla(
    viewModel: DiarioViewModel,
    alVolver: () -> Unit,
    alEngadir: () -> Unit,
    alEditar: (Long) -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val avisos = remember { SnackbarHostState() }
    // Lectura que se quiere eliminar (null = diálogo cerrado)
    var aEliminar by remember { mutableStateOf<LecturaDiario?>(null) }

    LaunchedEffect(Unit) { viewModel.cargar() }   //También al volver de añadir o editar
    LaunchedEffect(Unit) {
        viewModel.errorAccion.collect { mensaje ->
            if (mensaje != null) {
                viewModel.errorVisto()
                avisos.showSnackbar(mensaje)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            CabeceraVolver(titulo = stringResource(Res.string.perfil_diario), alVolver = alVolver)

            Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (val actual = estado) {
                        is DiarioEstado.Cargando ->
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                        is DiarioEstado.Error ->
                            Text(
                                text = actual.mensaje,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.align(Alignment.Center)
                            )

                        is DiarioEstado.Datos ->
                            if (actual.lecturas.isEmpty()) {
                                DiarioVacio(modifier = Modifier.align(Alignment.Center))
                            } else {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(vertical = 12.dp)
                                ) {
                                    items(actual.lecturas, key = { it.id }) { lectura ->
                                        TarjetaLectura(
                                            lectura = lectura,
                                            alPulsar = { alEditar(lectura.id) },
                                            alEliminar = { aEliminar = lectura }
                                        )
                                    }
                                }
                            }
                    }
                }

                Button(
                    onClick = alEngadir,
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(stringResource(Res.string.diario_engadir))
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        aEliminar?.let { lectura ->
            DialogoConfirmacion(
                icono = Res.drawable.icono_papelera,
                titulo = stringResource(Res.string.diario_eliminar_titulo),
                pregunta = lectura.libro.titulo,
                aviso = stringResource(Res.string.diario_eliminar_aviso),
                textoConfirmar = stringResource(Res.string.xestion_eliminar_confirmar),
                alConfirmar = {
                    viewModel.eliminar(lectura)
                    aEliminar = null
                },
                alVolver = { aEliminar = null }
            )
        }

        SnackbarHost(hostState = avisos, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp))
    }
}

/**
 * Tarjeta de una lectura con portada, título, autoría, notas
 */
@Composable
private fun TarjetaLectura(lectura: LecturaDiario, alPulsar: () -> Unit, alEliminar: () -> Unit) {
    val forma = RoundedCornerShape(16.dp)
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma)
            .background(MaterialTheme.colorScheme.surface)
            .clickable { alPulsar() }
            .padding(12.dp)
    ) {
        PortadaLibro(url = lectura.libro.portadaUrl)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = lectura.libro.titulo,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            lectura.libro.autor?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = fechaDe(lectura.fechaLectura),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary,      //Ocre, como en el Figma
                modifier = Modifier.padding(top = 4.dp)
            )
            lectura.notas?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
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
 * Texto en caso de diario vacio
 */
@Composable
private fun DiarioVacio(modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier.padding(horizontal = 24.dp)) {
        Text(
            text = stringResource(Res.string.diario_baleiro_titulo),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(Res.string.diario_baleiro_texto),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}