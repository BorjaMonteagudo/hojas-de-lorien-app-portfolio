package com.borjamonteagudo.lorien.cliente.ui.perfil

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.ui.detalle.CabeceraVolver
import com.borjamonteagudo.lorien.cliente.ui.tema.Contenedor
import com.borjamonteagudo.lorien.cliente.ui.tema.OroClaro
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Información fija de la librería
 */
@Composable
fun SobreLibreriaPantalla(
    alVolver: () -> Unit,
    alAbrirTexto: (TextoLegal) -> Unit
) {
    val uriHandler = LocalUriHandler.current

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        CabeceraVolver(stringResource(Res.string.sobre_titulo), alVolver)

        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            //Foto con el lema encima
            Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                Image(
                    painter = painterResource(Res.drawable.sobre_libreria),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                //Degradado oscuro abajo para que se lea el texto blanco
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))
                )
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text(
                        text = stringResource(Res.string.sobre_dende),
                        style = MaterialTheme.typography.labelSmall,
                        color = OroClaro
                    )
                    Text(
                        text = stringResource(Res.string.sobre_lema),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(Res.string.sobre_descricion),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                //Localizacion
                FilaDato(
                    icono = Res.drawable.icono_localizacion,
                    titulo = stringResource(Res.string.sobre_onde),
                    lineas = listOf(stringResource(Res.string.sobre_enderezo))
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                //Horario
                FilaDato(
                    icono = Res.drawable.icono_reloj,
                    titulo = stringResource(Res.string.sobre_horario),
                    lineas = listOf(
                        stringResource(Res.string.sobre_horario_semana),
                        stringResource(Res.string.sobre_horario_sabado)
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                //Contacto: el teléfono abre el marcador y el correo, la app de correo
                val telefono = stringResource(Res.string.sobre_telefono)
                val correo = stringResource(Res.string.sobre_correo)
                FilaDato(
                    icono = Res.drawable.icono_perfil,
                    titulo = stringResource(Res.string.sobre_contacto),
                    lineas = listOf(telefono, correo),
                    alPulsarLinea = { posicion ->
                        if (posicion == 0) uriHandler.openUri("tel:${telefono.replace(" ", "")}")
                        else uriHandler.openUri("mailto:$correo")
                    }
                )

                //Redes sociales
                val urlInstagram = stringResource(Res.string.sobre_url_instagram)
                val urlYoutube = stringResource(Res.string.sobre_url_youtube)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 16.dp)
                ) {
                    BotonRede(Res.drawable.icono_instagram, "Instagram") { uriHandler.openUri(urlInstagram) }
                    BotonRede(Res.drawable.icono_youtube, "YouTube") { uriHandler.openUri(urlYoutube) }
                }

                //Textos legales
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                TextoLegal.entries.forEach { texto ->
                    FilaLegal(stringResource(texto.titulo)) { alAbrirTexto(texto) }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/**
 * Icono en caja verde, título y una o varias líneas debajo (pulsables si se pasa alPulsarLinea)
 */
@Composable
private fun FilaDato(
    icono: DrawableResource,
    titulo: String,
    lineas: List<String>,
    alPulsarLinea: ((Int) -> Unit)? = null
) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(Contenedor)
        ) {
            Icon(
                painter = painterResource(icono),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )
            lineas.forEachIndexed { posicion, linea ->
                Text(
                    text = linea,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = if (alPulsarLinea != null) Modifier.clickable { alPulsarLinea(posicion) } else Modifier
                )
            }
        }
    }
}

/**
 * Botón redondo con borde para una red social
 */
@Composable
private fun BotonRede(icono: DrawableResource, nombre: String, alPulsar: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
            .clickable { alPulsar() }
    ) {
        Icon(
            painter = painterResource(icono),
            contentDescription = nombre,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
    }
}

/**
 * Fila de texto pulsable para un texto legal
 */
@Composable
private fun FilaLegal(texto: String, alPulsar: () -> Unit) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().clickable { alPulsar() }.padding(vertical = 14.dp)
    )
}