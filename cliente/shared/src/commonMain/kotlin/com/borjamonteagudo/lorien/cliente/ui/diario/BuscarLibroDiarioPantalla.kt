package com.borjamonteagudo.lorien.cliente.ui.diario

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.diario_buscar_titulo
import cliente.shared.generated.resources.icono_flecha
import com.borjamonteagudo.lorien.cliente.modelo.LibroGoogle
import com.borjamonteagudo.lorien.cliente.ui.CampoBuscar
import com.borjamonteagudo.lorien.cliente.ui.ResultadosBusqueda
import com.borjamonteagudo.lorien.cliente.ui.TarjetaLibroGoogle
import com.borjamonteagudo.lorien.cliente.ui.detalle.CabeceraVolver
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Buscar libro
 */
@Composable
fun BuscarLibroDiarioPantalla(
    viewModel: BuscarLibroDiarioViewModel,
    alVolver: () -> Unit,
    alElegir: (LibroGoogle) -> Unit
) {
    val busqueda by viewModel.busqueda.collectAsStateWithLifecycle()
    var texto by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        CabeceraVolver(titulo = stringResource(Res.string.diario_buscar_titulo), alVolver = alVolver)

        Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            CampoBuscar(
                texto = texto,
                alCambiar = { texto = it },
                alBuscar = { viewModel.buscar(texto) },
                modifier = Modifier.padding(top = 8.dp)
            )
            //Mismas piezas que «Engadir á lista»; aquí toda la tarjeta se pulsa y lleva flecha
            ResultadosBusqueda(estado = busqueda, modifier = Modifier.weight(1f)) { libro ->
                TarjetaLibroGoogle(libro = libro, alPulsar = { alElegir(libro) }) {
                    Icon(
                        painter = painterResource(Res.drawable.icono_flecha),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}