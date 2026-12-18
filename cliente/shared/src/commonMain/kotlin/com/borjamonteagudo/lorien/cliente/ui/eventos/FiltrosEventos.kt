package com.borjamonteagudo.lorien.cliente.ui.eventos

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.filtro_clubs
import cliente.shared.generated.resources.filtro_obradoiros
import cliente.shared.generated.resources.filtro_todos
import com.borjamonteagudo.lorien.cliente.modelo.Categoria
import com.borjamonteagudo.lorien.cliente.modelo.TipoCategoria
import org.jetbrains.compose.resources.stringResource

/**
 * Filtros de la lista: fila de tipos y, si hay un tipo elegido, fila de sus categorías.
 */
@Composable
fun FiltrosEventos(
    tipoElegido: TipoCategoria?,
    categoriaElegida: Long?,
    categorias: List<Categoria>,
    alElegirTipo: (TipoCategoria?) -> Unit,
    alElegirCategoria: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Fila 1: tipos
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            ChipFiltro(
                texto = stringResource(Res.string.filtro_todos),
                seleccionado = tipoElegido == null,
                alPulsar = { alElegirTipo(null) }
            )
            ChipFiltro(
                texto = stringResource(Res.string.filtro_clubs),
                seleccionado = tipoElegido == TipoCategoria.CLUB,
                alPulsar = { alElegirTipo(TipoCategoria.CLUB) }
            )
            ChipFiltro(
                texto = stringResource(Res.string.filtro_obradoiros),
                seleccionado = tipoElegido == TipoCategoria.TALLER,
                alPulsar = { alElegirTipo(TipoCategoria.TALLER) }
            )
        }

        // Fila 2: categorías, solo si hay un tipo elegido y tiene alguna
        if (tipoElegido != null && categorias.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                categorias.forEach { categoria ->
                    val esta = categoriaElegida == categoria.id
                    ChipFiltro(
                        texto = categoria.nombre,
                        seleccionado = esta,
                        // Si ya estaba elegida, al pulsarla otra vez se quita
                        alPulsar = { alElegirCategoria(if (esta) null else categoria.id) }
                    )
                }
            }
        }
    }
}