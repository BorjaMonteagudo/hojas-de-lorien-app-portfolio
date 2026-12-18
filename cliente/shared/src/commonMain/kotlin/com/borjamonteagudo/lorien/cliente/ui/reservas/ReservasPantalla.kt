package com.borjamonteagudo.lorien.cliente.ui.reservas

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.EstadoInscripcion
import com.borjamonteagudo.lorien.cliente.modelo.Inscripcion
import com.borjamonteagudo.lorien.cliente.ui.IntroPantalla
import com.borjamonteagudo.lorien.cliente.ui.fechaConDiaSemanaDe
import com.borjamonteagudo.lorien.cliente.ui.fechaDe
import com.borjamonteagudo.lorien.cliente.ui.horaDe
import com.borjamonteagudo.lorien.cliente.ui.tema.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource


/**
 * Pantalla "Mis reservas", tabs de proximas e historial
 */
@Composable
fun ReservasPantalla(
    viewModel: ReservasViewModel,
    alPulsarReserva: (Long) -> Unit,   // id del evento-> abrir su detalle
    alIniciarSesion: () -> Unit         // invitado-> abrir el login
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    //Al entrar, y al volver del detalle, se recargan
    LaunchedEffect(Unit) { viewModel.cargar() }

    //Solo de la pantalla-> pestaña a ver proiximas o historial
    var verHistorial by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        //Misma cabecera que Perfil: logo, «O teu espazo» y el titulo
        IntroPantalla(
            etiqueta = stringResource(Res.string.perfil_etiqueta),
            titulo = stringResource(Res.string.nav_reservas),
            subtitulo = ""
        )

        Spacer(modifier = Modifier.height(22.dp))

        when (val actual = estado) {
            is ReservasEstado.Cargando -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
            ) {
                CircularProgressIndicator()
            }

            is ReservasEstado.Error -> Text(text = actual.mensaje)

            //Invitado, el texto y el boton de iniciar sesion
            is ReservasEstado.SinSesion -> Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text(
                    text = stringResource(Res.string.reservas_invitado_texto),
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = alIniciarSesion,
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(stringResource(Res.string.login_entrar))
                }
            }

            is ReservasEstado.Datos -> {
                SelectorPestanas(verHistorial = verHistorial, alCambiar = { verHistorial = it })
                Spacer(modifier = Modifier.height(20.dp))
                //La lista de la pestaña elegida
                val lista = if (verHistorial) actual.historial else actual.proximas

                if (lista.isEmpty()) {
                    Text(
                        text = if (verHistorial) stringResource(Res.string.reservas_baleiro_historial)
                        else stringResource(Res.string.reservas_baleiro_proximas),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        lista.forEach { reserva ->
                            TarjetaReserva(
                                reserva = reserva,
                                enHistorial = verHistorial,
                                alPulsar = { alPulsarReserva(reserva.evento.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Selector gris con las dos pestañas, Proximas | Historial
 */
@Composable
private fun SelectorPestanas(verHistorial: Boolean, alCambiar: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(SuperficieVariante)
            .padding(4.dp)
    ) {
        Pestana(
            texto = stringResource(Res.string.reservas_proximas),
            elegida = !verHistorial,
            alPulsar = { alCambiar(false) },
            modifier = Modifier.weight(1f)
        )
        Pestana(
            texto = stringResource(Res.string.reservas_historial),
            elegida = verHistorial,
            alPulsar = { alCambiar(true) },
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Boton de selector de pestanas
 */
@Composable
private fun Pestana(texto: String, elegida: Boolean, alPulsar: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (elegida) Fondo else Color.Transparent) //blanco o transparente
            .clickable { alPulsar() }
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        )
    }
}

/**
 * Tarjeta de una reserva con fecha, titulo, etiqueta y flecha. Se pulsa para ir al detalle
 */
@Composable
private fun TarjetaReserva(reserva: Inscripcion, enHistorial: Boolean, alPulsar: () -> Unit) {
    val evento = reserva.evento
    //Proximas: con dia de la semana y hora. Historial: solo la fecha (Figma)
    val fecha = if (enHistorial) fechaDe(evento.fechaHoraInicio)
    else "${fechaConDiaSemanaDe(evento.fechaHoraInicio)} · ${horaDe(evento.fechaHoraInicio)}"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Fondo)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
            .clickable { alPulsar() }
            .padding(17.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            //Fecha con el icono del calendario
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(Res.drawable.icono_eventos),
                    contentDescription = null,
                    tint = TextoSecundario,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = fecha,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = TextoSecundario
                )
            }
            //Titulo
            Text(
                text = evento.titulo,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                modifier = Modifier.padding(top = 10.dp)
            )
            Spacer(modifier = Modifier.height(15.dp))
            EtiquetaReserva(reserva = reserva, enHistorial = enHistorial)
        }
        //Flecha a la derecha -> lleva a detalles de ese evento
        Icon(
            painter = painterResource(Res.drawable.icono_flecha),
            contentDescription = null,
            tint = TextoSecundario,
            modifier = Modifier.size(18.dp)
        )
    }
}

/**
 * Elige la etiqueta segun la pestaña y el estado
 */
@Composable
private fun EtiquetaReserva(reserva: Inscripcion, enHistorial: Boolean) {
    when {
        //Historial
        enHistorial && reserva.evento.cancelado ->
            Etiqueta(stringResource(Res.string.reservas_cancelada), ErrorFondo, Error)

        enHistorial && reserva.asistio ->
            Etiqueta(stringResource(Res.string.reservas_asistiches), Color.Transparent, Texto)

        enHistorial ->
            Etiqueta(stringResource(Res.string.reservas_non_asistiches), ErrorFondo, Error)
        //Proximas
        reserva.estado == EstadoInscripcion.LISTA_ESPERA ->
            Etiqueta(
                stringResource(Res.string.detalle_en_lista_espera, reserva.posicionEspera ?: 1),
                ListaEsperaFondo,
                ListaEspera
            )

        else ->
            Etiqueta(stringResource(Res.string.reservas_confirmada), Contenedor, PrimarioOscuro)
    }
}

/**
 * Etiqueta pequeña de color con esquinas redondeadas
 */
@Composable
private fun Etiqueta(texto: String, fondo: Color, colorTexto: Color) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp),
        color = colorTexto,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(fondo)
            .padding(horizontal = 9.dp, vertical = 5.dp)
    )
}