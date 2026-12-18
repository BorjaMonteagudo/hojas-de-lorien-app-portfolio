package com.borjamonteagudo.lorien.cliente.ui.eventos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.esEscritorio
import com.borjamonteagudo.lorien.cliente.modelo.TipoCategoria
import com.borjamonteagudo.lorien.cliente.red.clienteHttp
import com.borjamonteagudo.lorien.cliente.repositorio.EventoRepositorio
import com.borjamonteagudo.lorien.cliente.ui.IntroPantalla
import com.borjamonteagudo.lorien.cliente.ui.mesYAnoDe
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Pantalla de la lista de eventos
 */
@Composable
fun EventosPantalla(
    alPulsarEvento: (Long) -> Unit,
    alNuevoEvento: () -> Unit,
    viewModel: EventosViewModel = viewModel { EventosViewModel(EventoRepositorio(clienteHttp)) }
) {
    // Estado, cada vez que cambia, la pantalla se redibuja.
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Al volver a la lista, recarga los eventos
    LaunchedEffect(Unit) { viewModel.cargar() }

    // Con rememberSaveable los filtros se conservan al girar el móvil
    var tipoElegido by rememberSaveable { mutableStateOf<TipoCategoria?>(null) }
    var categoriaElegida by rememberSaveable { mutableStateOf<Long?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Fila 1: la cabecera
        item {
            Row(verticalAlignment = Alignment.Bottom) {
                IntroPantalla(
                    etiqueta = stringResource(Res.string.eventos_etiqueta),
                    titulo = stringResource(Res.string.eventos_titulo),
                    subtitulo = stringResource(Res.string.eventos_subtitulo),
                    modifier = Modifier.weight(1f)
                )
                if (esEscritorio) {
                    Button(
                        onClick = alNuevoEvento,
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(Res.string.crear_evento_novo))
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            painter = painterResource(Res.drawable.icono_engadir),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Debajo, lo que toque según el estado
        when (val actual = estado) {
            is EventosEstado.Cargando -> item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is EventosEstado.Error -> item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = actual.mensaje,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { viewModel.cargar() }) {
                        Text(stringResource(Res.string.tentar_de_novo))
                    }
                }
            }

            is EventosEstado.Datos -> {
                // Categorías del tipo elegido,filtra `or tipo de categoria y quita las repetidas
                val categorias = actual.eventos
                    .map { it.categoria }
                    .filter { it.tipo == tipoElegido }
                    .distinctBy { it.id }

                // Eventos que cumplen los dos filtros (null = no filtra)
                val filtrados = actual.eventos.filter { evento ->
                    (tipoElegido == null || evento.categoria.tipo == tipoElegido) &&
                            (categoriaElegida == null || evento.categoria.id == categoriaElegida)
                }

                // Fila de filtros, debajo de la cabecera
                item {
                    FiltrosEventos(
                        tipoElegido = tipoElegido,
                        categoriaElegida = categoriaElegida,
                        categorias = categorias,
                        alElegirTipo = { tipo ->
                            tipoElegido = tipo
                            categoriaElegida = null   // al cambiar de tipo, se quita la categoría
                        },
                        alElegirCategoria = { id -> categoriaElegida = id }
                    )
                }

                // Si no queda ninguno, un aviso
                if (filtrados.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(Res.string.eventos_sen_resultados),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }

                // Igual que antes, pero con los filtrados
                val eventosPorMes = filtrados.groupBy { it.fechaHoraInicio.substring(0, 7) }
                eventosPorMes.forEach { (_, eventosDelMes) ->
                    item {
                        Text(
                            text = mesYAnoDe(eventosDelMes.first().fechaHoraInicio),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                    items(eventosDelMes) { evento ->
                        TarjetaEvento(
                            evento,
                            modifier = Modifier.clickable { alPulsarEvento(evento.id) })
                    }
                }
            }
        }
    }
}