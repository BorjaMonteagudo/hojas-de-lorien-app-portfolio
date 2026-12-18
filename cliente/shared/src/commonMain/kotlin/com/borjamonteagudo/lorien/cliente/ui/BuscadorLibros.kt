package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.LibroGoogle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Estados de una búsqueda en Google Books
 */
sealed interface BusquedaEstado {
    data object Inicio : BusquedaEstado
    data object Buscando : BusquedaEstado
    data class Error(val mensaje: String) : BusquedaEstado
    data class Resultados(val libros: List<LibroGoogle>) : BusquedaEstado
}

/**
 * Campo de búsqueda de libros (googlebooks)
 */
@Composable
fun CampoBuscar(texto: String, alCambiar: (String) -> Unit, alBuscar: () -> Unit, modifier: Modifier = Modifier) {
    val teclado = LocalSoftwareKeyboardController.current
    OutlinedTextField(
        value = texto,
        onValueChange = alCambiar,
        placeholder = { Text(stringResource(Res.string.busca_placeholder)) },
        leadingIcon = {
            //La lupa también busca al pulsarla
            IconButton(onClick = {
                teclado?.hide()
                alBuscar()
            }) {
                Icon(
                    painter = painterResource(Res.drawable.icono_buscar),
                    contentDescription = stringResource(Res.string.busca_placeholder),
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),   //El botón del teclado es una lupa
        keyboardActions = KeyboardActions(onSearch = {
            teclado?.hide()
            alBuscar()
        }),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * Resultados de la búsqueda, dibujo de cada libro
 */
@Composable
fun ResultadosBusqueda(
    estado: BusquedaEstado,
    modifier: Modifier = Modifier,
    tarjeta: @Composable (LibroGoogle) -> Unit
) {
    Box(modifier = modifier.fillMaxWidth()) {
        when (estado) {
            is BusquedaEstado.Inicio -> {}   //Nada hasta que busque

            is BusquedaEstado.Buscando ->
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

            is BusquedaEstado.Error ->
                Text(
                    text = estado.mensaje,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center)
                )

            is BusquedaEstado.Resultados ->
                if (estado.libros.isEmpty()) {
                    SinResultados(modifier = Modifier.align(Alignment.TopCenter).padding(top = 40.dp))
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        item {
                            val n = estado.libros.size
                            Text(
                                text = stringResource(
                                    if (n == 1) Res.string.busca_resultado else Res.string.busca_resultados, n
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold, letterSpacing = 1.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        //Sin key, Google a veces repite el mismo libro y una key repetida cierra la app
                        items(estado.libros) { libro -> tarjeta(libro) }
                    }
                }
        }
    }
}

/**
 * Tarjeta de un libro de Google
 */
@Composable
fun TarjetaLibroGoogle(
    libro: LibroGoogle,
    alPulsar: (() -> Unit)? = null,
    accion: @Composable () -> Unit
) {
    val forma = RoundedCornerShape(16.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma)
            .background(MaterialTheme.colorScheme.surface)
            .then(if (alPulsar != null) Modifier.clickable { alPulsar() } else Modifier)
            .padding(12.dp)
    ) {
        PortadaLibro(url = libro.portadaUrl)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = libro.titulo,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            libro.autor?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        accion()
    }
}

/**
 * Si no hay libros enseña textos
 */
@Composable
private fun SinResultados(modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier.padding(horizontal = 24.dp)) {
        Text(
            text = stringResource(Res.string.busca_sen_resultados_titulo),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(Res.string.busca_sen_resultados_texto),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}