package com.borjamonteagudo.lorien.cliente.ui.navegacion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.sesion.Sesion
import com.borjamonteagudo.lorien.cliente.ui.Marca
import com.borjamonteagudo.lorien.cliente.ui.tema.Contenedor
import com.borjamonteagudo.lorien.cliente.ui.tema.MenuEscritorio
import com.borjamonteagudo.lorien.cliente.ui.tema.VerdeMenuEtiqueta
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Menú lateral del escritorio
 */
@Composable
fun MenuLateral(
    secciones: List<SeccionNav>,
    seleccionada: SeccionNav?,
    alPulsar: (SeccionNav) -> Unit,
    alPulsarPerfil: () -> Unit,
    modifier: Modifier = Modifier
) {
    //Quién tiene la sesión
    val usuario by Sesion.usuario.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .width(248.dp)
            .fillMaxHeight()
            .background(MenuEscritorio)
            .padding(start = 18.dp, end = 18.dp, top = 28.dp, bottom = 18.dp)
    ) {
        Marca(sobreOscuro = true)

        Text(
            text = stringResource(Res.string.nav_espazo_libreira).uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            color = VerdeMenuEtiqueta,
            modifier = Modifier.padding(start = 12.dp, top = 40.dp, bottom = 12.dp)
        )

        // Cada sección
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            secciones.forEach { seccion ->
                val activa = seccion == seleccionada
                val color = if (activa) MenuEscritorio else Contenedor

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (activa) Contenedor else Color.Transparent)
                        .clickable { alPulsar(seccion) }
                        .padding(horizontal = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(seccion.icono),
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(13.dp))
                    Text(
                        text = stringResource(seccion.nombre),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (activa) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = color
                    )
                }
            }
        }

        // Empuja el botón de Perfil hasta abajo del todo
        Spacer(Modifier.weight(1f))

        // Botón de Perfil
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 62.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                .clickable { alPulsarPerfil() }
                .padding(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Contenedor),
                contentAlignment = Alignment.Center
            ) {
                val actual = usuario
                if (actual != null) {
                    //Iniciales
                    Text(
                        text = (actual.nombre.take(1) + actual.apellidos.take(1)).uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MenuEscritorio
                    )
                } else {
                    Icon(
                        painter = painterResource(Res.drawable.icono_perfil),
                        contentDescription = null,
                        tint = MenuEscritorio,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                //Nombre completo (si no hay sesión, solo "Perfil")
                usuario?.let {
                    Text(
                        text = "${it.nombre} ${it.apellidos}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = stringResource(Res.string.nav_perfil),
                    style = if (usuario != null) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                    color = if (usuario != null) Color.White.copy(alpha = 0.7f) else Color.White
                )
            }
            Icon(
                painter = painterResource(Res.drawable.icono_flecha),
                contentDescription = null,
                tint = Contenedor,
                modifier = Modifier.size(17.dp)
            )
        }
    }

}