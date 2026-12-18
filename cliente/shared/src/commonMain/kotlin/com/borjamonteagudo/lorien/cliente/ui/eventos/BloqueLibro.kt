package com.borjamonteagudo.lorien.cliente.ui.eventos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cliente.shared.generated.resources.*
import coil3.compose.AsyncImage
import com.borjamonteagudo.lorien.cliente.modelo.Libro
import com.borjamonteagudo.lorien.cliente.modelo.LibroGoogle
import com.borjamonteagudo.lorien.cliente.ui.tema.Contenedor
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Campo para buscar libros en Google Books
 * Se busca con Enter o pulsando la lupa
 */
@Composable
fun CampoBuscarLibro(
    texto: String,
    alCambiar: (String) -> Unit,
    alBuscar: () -> Unit,
    buscando: Boolean
) {
    OutlinedTextField(
        value = texto,
        onValueChange = alCambiar,
        singleLine = true,
        placeholder = { Text(stringResource(Res.string.crear_evento_libro_buscar)) },
        //La lupa busca al pulsarla
        leadingIcon = {
            Icon(
                painter = painterResource(Res.drawable.icono_buscar),
                contentDescription = null,
                modifier = Modifier.size(20.dp).clickable { alBuscar() }
            )
        },
        //Mientras busca, un círculo pequeño a la derecha
        trailingIcon = {
            if (buscando) CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            //Enter en el teclado del ordenador para buscar
            .onPreviewKeyEvent { evento ->
                if (evento.key == Key.Enter && evento.type == KeyEventType.KeyDown) {
                    alBuscar()
                    true
                } else false
            }
    )
}

/**
 * Un libro de los resultados de Google, al pulsarlo se elige
 */
@Composable
fun FilaLibroResultado(libro: LibroGoogle, alPulsar: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .clickable { alPulsar() }
            .padding(10.dp)
    ) {
        PortadaPequena(url = libro.portadaUrl, ancho = 36.dp, alto = 52.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = libro.titulo,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold)
            )
            Text(
                text = autorEIsbn(libro.autor, libro.isbn),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            //Editorial, año e idioma para distinguir las ediciones
            val detalles = listOfNotNull(libro.editorial, libro.ano, nombreIdioma(libro.idioma))
                .joinToString(" - ")
            if (detalles.isNotEmpty()) {
                Text(
                    text = detalles,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Tarjeta del libro en la selección del mismo , y cancelar
 */
@Composable
fun TarjetaLibroSeleccionado(libro: Libro, alQuitar: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .widthIn(max = 390.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Contenedor)
            .padding(10.dp)
    ) {
        PortadaPequena(url = libro.portadaUrl, ancho = 42.dp, alto = 60.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.crear_evento_libro_seleccionado).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = libro.titulo,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            )
            Text(
                text = autorEIsbn(libro.autor, libro.isbn),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            painter = painterResource(Res.drawable.icono_cancelar),
            contentDescription = stringResource(Res.string.crear_evento_libro_quitar),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp).clickable { alQuitar() }
        )
    }
}

/**
 * Portada pequeña del libro (gris si no tiene)
 */
@Composable
private fun PortadaPequena(url: String?, ancho: Dp, alto: Dp) {
    Box(
        modifier = Modifier
            .size(width = ancho, height = alto)
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
    }
}

/**
 * Metodo que devuelve el texto para la tarjeta del libro
 * Ejemplo: "Maggie O'Farrell - 9788418370705"
 */
private fun autorEIsbn(autor: String?, isbn: String?): String =
    listOfNotNull(autor, isbn).joinToString(" - ")

/**
 * Código de idioma de Google → nombre en galego ("es" → "castelán"). Si no se conoce, el código en mayúsculas
 */
@Composable
private fun nombreIdioma(codigo: String?): String? = when (codigo) {
    null -> null
    "gl" -> stringResource(Res.string.idioma_gl)
    "es" -> stringResource(Res.string.idioma_es)
    "en" -> stringResource(Res.string.idioma_en)
    "fr" -> stringResource(Res.string.idioma_fr)
    "pt" -> stringResource(Res.string.idioma_pt)
    "it" -> stringResource(Res.string.idioma_it)
    else -> codigo.uppercase()
}