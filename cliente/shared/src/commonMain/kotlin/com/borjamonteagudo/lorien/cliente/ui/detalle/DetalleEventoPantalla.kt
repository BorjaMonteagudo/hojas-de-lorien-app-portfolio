package com.borjamonteagudo.lorien.cliente.ui.detalle

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.esEscritorio
import com.borjamonteagudo.lorien.cliente.modelo.*
import com.borjamonteagudo.lorien.cliente.sesion.Sesion
import com.borjamonteagudo.lorien.cliente.ui.*
import com.borjamonteagudo.lorien.cliente.ui.tema.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToLong

/**
 * Pantalla de detalle evento
 */
@Composable
fun DetalleEventoPantalla(
    viewModel: DetalleViewModel,
    alVolver: () -> Unit,
    alIniciarSesion: () -> Unit,
    alValorar: (Evento) -> Unit
) {
    //Redibuja la pantalla si cambia
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    //Como va el boton que se acaba de pulsar (inscribirse o cancelar)
    val accion by viewModel.accion.collectAsStateWithLifecycle()
    //Donde se enseñan los avisos de abajo de la pantalla
    val avisos = remember { SnackbarHostState() }

    //Cada vez que la pantalla vuelve a verse, refresca los datos
    LaunchedEffect(Unit) {
        viewModel.recargar()
    }

    //Cada vez que cambia la accion, si termina bien o mal se avisa y marca como visto
    LaunchedEffect(accion) {
        when (val actualAccion = accion) {
            is FormularioEstado.Correcto -> {
                //El estado ya esta actualizado
                val miInscripcion = (estado as? DetalleEstado.Datos)?.inscripcion
                val texto = when (miInscripcion?.estado) {
                    EstadoInscripcion.CONFIRMADA -> getString(Res.string.detalle_aviso_inscrito)
                    EstadoInscripcion.LISTA_ESPERA -> getString(
                        Res.string.detalle_aviso_espera,
                        miInscripcion.posicionEspera ?: 1
                    )

                    else -> getString(Res.string.detalle_aviso_cancelado)
                }
                avisos.showSnackbar(texto)
                viewModel.accionVista()
            }

            is FormularioEstado.Error -> {
                avisos.showSnackbar(actualAccion.mensaje)
                viewModel.accionVista()
            }

            else -> {}
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            //La cabecera sale siempre, así se puede volver aunque falle la carga
            CabeceraVolver(titulo = stringResource(Res.string.detalle_titulo), alVolver = alVolver)

            when (val actual = estado) {
                is DetalleEstado.Cargando -> Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    CircularProgressIndicator()
                }

                is DetalleEstado.Error -> Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize().padding(20.dp)
                ) {
                    Text(text = actual.mensaje)
                }

                is DetalleEstado.Datos -> ContenidoDetalle(
                    evento = actual.evento,
                    inscripcion = actual.inscripcion,
                    enviando = accion is FormularioEstado.Enviando,
                    alInscribirse = { if (Sesion.token == null) alIniciarSesion() else viewModel.inscribirse() },
                    alCancelar = { viewModel.cancelarInscripcion() },
                    alValorar = { alValorar(actual.evento) })
            }
        }
        SnackbarHost(hostState = avisos, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/**
 * Cabecera con el boton de volver y titulo de detalle evento
 */
@Composable
fun CabeceraVolver(titulo: String, alVolver: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .padding(horizontal = 16.dp)
    ) {
        //Boton redondo de volver con la flecha
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Contenedor)
                .clickable { alVolver() }
        ) {
            Icon(
                painter = painterResource(Res.drawable.icono_flecha_izquierda),
                contentDescription = stringResource(Res.string.detalle_volver),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))
        //Titulo "Detalle evento"
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

/**
 * Contenido con los datos del evento y zona de acciones
 */
@Composable
private fun ContenidoDetalle(
    evento: Evento, inscripcion: Inscripcion?,
    enviando: Boolean,
    alInscribirse: () -> Unit,
    alCancelar: () -> Unit,
    alValorar: () -> Unit
) {
    // verticalScroll: si el contenido no cabe (móvil), se puede deslizar
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        BannerEvento(evento = evento)
        CuerpoEvento(evento = evento)

        Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 38.dp)) {
            AccionesEvento(
                evento = evento,
                inscripcion = inscripcion,
                enviando = enviando,
                alInscribirse = alInscribirse,
                alCancelar = alCancelar,
                alValorar = alValorar
            )
        }
    }
}

/**
 * Banner verde con portada, etiqueta, título y autor
 */
@Composable
private fun BannerEvento(evento: Evento) {
    //Tipo categoria
    val tipo = when (evento.categoria.tipo) {
        TipoCategoria.CLUB -> stringResource(Res.string.tipo_club)
        TipoCategoria.TALLER -> stringResource(Res.string.tipo_taller)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PrimarioOscuro)
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        //Portada, si no hay libro como en talleres, usa la imagen de la categoría
        Box(
            modifier = Modifier
                .size(width = 103.dp, height = 146.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            PortadaEvento(evento, Modifier.matchParentSize())
        }

        Spacer(modifier = Modifier.width(18.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$tipo · ${evento.categoria.nombre}".uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = OroClaro
            )
            Text(
                text = evento.titulo,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 28.sp,
                    lineHeight = 29.4.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = Color.White,
                modifier = Modifier.padding(top = 6.dp)
            )
            // Solo se dibuja si hay libro Y tiene autor
            evento.libro?.autor?.let { autor ->
                Text(
                    text = autor,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    color = Color.White,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
    }
}

/**
 * Cuerpo del detalle eventos
 */
@Composable
private fun CuerpoEvento(evento: Evento) {
    val libro = evento.libro
    //Descripción del evento (si está vacía, null)
    val descripcion = evento.descripcion?.takeIf { it.isNotBlank() }
    //Sinopsis plegable de los clubs: empieza cerrada
    var sinopsisAbierta by rememberSaveable { mutableStateOf(false) }

    //Con libro, su sinopsis. Sin libro (talleres), la descripción del evento
//    val tituloSobre = if (libro != null) stringResource(Res.string.detalle_sobre_libro)
//    else stringResource(Res.string.detalle_sobre_evento)
//    val textoSobre = if (libro != null) libro.sinopsis else evento.descripcion

    //Lugar según la modalidad
    val lugar = when (evento.modalidad) {
        Modalidad.PRESENCIAL -> stringResource(Res.string.detalle_lugar)
        Modalidad.ONLINE -> stringResource(Res.string.detalle_en_linea)
    }
    val direccion = when (evento.modalidad) {
        Modalidad.PRESENCIAL -> stringResource(Res.string.detalle_direccion)
        Modalidad.ONLINE -> null
    }

    // Precio
    val precio = evento.precio
    val textoPrecio = if (precio == null || precio == 0.0) stringResource(Res.string.detalle_gratuito)
    else stringResource(Res.string.detalle_prezo_valor, textoDePrecio(precio))
    //Titulo
    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 20.dp)) {
        //"Sobre o evento" clubs y obradoiros (si hay descripción)
        descripcion?.let { texto ->
            Text(text = stringResource(Res.string.detalle_sobre_evento), style = MaterialTheme.typography.titleLarge)
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 22.4.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        //"Sobre o libro" plegable, solo clubs con sinopsis
        libro?.sinopsis?.takeIf { it.isNotBlank() }?.let { sinopsis ->
            if (descripcion != null) Spacer(modifier = Modifier.height(16.dp))
            TarjetaSinopsis(
                sinopsis = sinopsis,
                abierta = sinopsisAbierta,
                alPulsar = { sinopsisAbierta = !sinopsisAbierta }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(18.dp))

        // Cuadrícula de 2 columnas, y 2 filas
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DatoEvento(
                    icono = Res.drawable.icono_eventos,
                    titulo = "${diaDe(evento.fechaHoraInicio)} ${mesYAnoDe(evento.fechaHoraInicio)}",
                    subtitulo = "${horaDe(evento.fechaHoraInicio)} — ${horaDe(evento.fechaHoraFin)}",
                    modifier = Modifier.weight(1f)
                )
                DatoEvento(
                    icono = Res.drawable.icono_localizacion,
                    titulo = lugar,
                    subtitulo = direccion,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DatoEvento(
                    icono = Res.drawable.icono_euro,
                    titulo = stringResource(Res.string.detalle_prezo),
                    subtitulo = textoPrecio,
                    modifier = Modifier.weight(1f)
                )
                //Disponibilidad para eventos presenciales
                val plazas = evento.plazasLibres
                if (plazas != null && !yaTermino(evento.fechaHoraFin)) {
                    val textoPlazas = when (plazas) {
                        0 -> stringResource(Res.string.detalle_completo)
                        1 -> stringResource(Res.string.detalle_praza_libre)
                        else -> stringResource(Res.string.detalle_prazas_libres, plazas)
                    }
                    DatoEvento(
                        icono = Res.drawable.icono_perfil,
                        titulo = stringResource(Res.string.detalle_disponibilidade),
                        subtitulo = textoPlazas,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    //Evento en linea dejamos el hueco vacio
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Tarjeta "Sobre o libro" que se abre y se cierra al pulsarla (solo clubs)
 */
@Composable
private fun TarjetaSinopsis(sinopsis: String, abierta: Boolean, alPulsar: () -> Unit) {
    val forma = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma)
            .background(MaterialTheme.colorScheme.surface)
            .clickable { alPulsar() }
            .padding(horizontal = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Text(
                text = stringResource(Res.string.detalle_sobre_libro),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f)
            )
            //La misma flecha ">" del Perfil pero se gira 90, 270
            Icon(
                painter = painterResource(Res.drawable.icono_flecha),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp).rotate(if (abierta) 270f else 90f)
            )
        }
        if (abierta) {
            Text(
                text = sinopsis,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 22.4.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 14.dp)
            )
        }
    }
}

/**
 *Icono en caja verde mas título y subtítulo opcional.
 */
@Composable
private fun DatoEvento(
    icono: DrawableResource,
    titulo: String,
    subtitulo: String?,
    modifier: Modifier = Modifier
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Contenedor)
        ) {
            Icon(
                painter = painterResource(icono),
                contentDescription = null,   // decorativo: el texto de al lado ya lo dice
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold)
            )
            subtitulo?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Zona de acciones del detalle, cambia segun el evento y la inscirpcion
 */
@Composable
private fun AccionesEvento(
    evento: Evento,
    inscripcion: Inscripcion?,
    enviando: Boolean,
    alInscribirse: () -> Unit,
    alCancelar: () -> Unit,
    alValorar: () -> Unit
) {
    //Mira si esta abierto el dialogo de confirmacion
    var mostrarDialogo by remember { mutableStateOf(false) }
    //Funcion que abre el calendario del movil (en escritorio no hace nada)
    val abrirCalendario = rememberAbrirCalendario()

    //Para abrir la plataforma del evento en línea
    val uriHandler = LocalUriHandler.current

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        when {
            //Cancelado, solo el aviso
            evento.cancelado -> CajaAviso(
                texto = stringResource(Res.string.detalle_evento_cancelado),
                fondo = ErrorFondo,
                colorTexto = Error
            )

            //Evento en línea
            evento.modalidad == Modalidad.ONLINE -> {
                val url = evento.urlExterna
                if (url != null && !yaTermino(evento.fechaHoraFin)) {
                    BotonDetalle(
                        texto = stringResource(Res.string.detalle_acceder_evento),
                        rojo = false,
                        enviando = false,
                        alPulsar = { uriHandler.openUri(url) }
                    )
                }
            }

            //Evento pasado con plaza valorar o ver mi valoracion
            inscripcion?.estado == EstadoInscripcion.CONFIRMADA && yaTermino(evento.fechaHoraFin) -> {
                val puntuacion = inscripcion.puntuacion
                if (puntuacion != null) {
                    CajaValoracion(puntuacion = puntuacion, comentario = inscripcion.comentario)
                } else if (inscripcion.asistio) {
                    BotonDetalle(
                        texto = stringResource(Res.string.detalle_valorar),
                        rojo = false,
                        enviando = false,
                        alPulsar = alValorar
                    )
                }
            }

            //Evento pasado sin plaza (o invitado): nada que hacer
            yaTermino(evento.fechaHoraFin) -> {}

            //Tengo plaza
            inscripcion?.estado == EstadoInscripcion.CONFIRMADA -> {

                FilaPagamento(pagado = inscripcion.pagado)

                CajaAviso(
                    texto = stringResource(Res.string.detalle_inscricion_confirmada),
                    fondo = Contenedor,
                    colorTexto = PrimarioOscuro
                )
                //Calendario
                if (!esEscritorio) {
                    OutlinedButton(
                        onClick = { abrirCalendario(evento) },
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.detalle_engadir_calendario),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            painter = painterResource(Res.drawable.icono_eventos),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                BotonDetalle(
                    texto = stringResource(Res.string.detalle_cancelar_inscricion),
                    rojo = true,
                    enviando = enviando,
                    alPulsar = { mostrarDialogo = true },
                )
            }

            //Lista de espera
            inscripcion?.estado == EstadoInscripcion.LISTA_ESPERA -> {
                CajaAviso(
                    texto = stringResource(Res.string.detalle_en_lista_espera, inscripcion.posicionEspera ?: 1),
                    fondo = ListaEsperaFondo,
                    colorTexto = ListaEspera
                )
                BotonDetalle(
                    texto = stringResource(Res.string.detalle_sair_lista_espera),
                    rojo = true,
                    enviando = enviando,
                    alPulsar = { mostrarDialogo = true }
                )
            }

            //No esta inscrito o es invitado -> inscribirse o entrar en la lista de espera
            else -> {
                val texto = if (evento.plazasLibres == 0) stringResource(Res.string.detalle_entrar_lista_espera)
                else stringResource(Res.string.detalle_inscribirse)
                BotonDetalle(texto = texto, rojo = false, enviando = enviando, alPulsar = alInscribirse)
            }
        }
    }
    if (mostrarDialogo) {
        val enEspera = inscripcion?.estado == EstadoInscripcion.LISTA_ESPERA
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = {
                Text(
                    if (enEspera) stringResource(Res.string.detalle_dialogo_sair_titulo)
                    else stringResource(Res.string.detalle_dialogo_cancelar_titulo)
                )
            },
            text = {
                Text(
                    if (enEspera) stringResource(Res.string.detalle_dialogo_sair_texto)
                    else stringResource(Res.string.detalle_dialogo_cancelar_texto)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    mostrarDialogo = false
                    alCancelar()
                }) {
                    Text(stringResource(Res.string.global_confirmar), color = TextoRojo)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) {
                    Text(stringResource(Res.string.global_volver))
                }
            }
        )
    }
}

/**
 * Fila de pago
 */
@Composable
private fun FilaPagamento(pagado: Boolean) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 16.dp)
    ) {
        Text(
            text = stringResource(Res.string.detalle_estado_pagamento),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp)
        )
        Text(
            text = if (pagado) stringResource(Res.string.detalle_pagado) else stringResource(Res.string.detalle_pendente),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
            color = if (pagado) MaterialTheme.colorScheme.primary else Ocre
        )
    }
}

/**
 * Caja de color con el estado de la inscripcion o del evento
 */
@Composable
private fun CajaAviso(texto: String, fondo: Color, colorTexto: Color) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(fondo)
            .padding(14.dp)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = colorTexto,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Caja "A túa valoración" con las estrellas y debajo el comentario
 */
@Composable
private fun CajaValoracion(puntuacion: Int, comentario: String?) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Contenedor)
                .padding(14.dp)
        ) {
            Text(
                text = stringResource(Res.string.detalle_a_tua_valoracion),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                color = PrimarioOscuro
            )
            Estrellas(puntuacion = puntuacion, tamano = 18.sp)
        }
        comentario?.let {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(Res.string.detalle_o_teu_comentario),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold)
            )
            Text(
                text = "«$it»",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/**
 * Boton del detalle depende del estado, para salir, inscribirse, anotarse lista espera
 */
@Composable
private fun BotonDetalle(
    texto: String,
    rojo: Boolean,
    enviando: Boolean,
    alPulsar: () -> Unit
) {
    val forma = RoundedCornerShape(13.dp)
    val tamano = Modifier.fillMaxWidth().height(48.dp)

    if (rojo) {
        OutlinedButton(
            onClick = alPulsar,
            enabled = !enviando,
            shape = forma,
            border = BorderStroke(1.dp, BordeRojo),
            modifier = tamano
        ) {
            ContenidoBoton(texto = texto, enviando = enviando, color = TextoRojo)
        }
    } else {
        Button(
            onClick = alPulsar,
            enabled = !enviando,
            shape = forma,
            //Tambien verde cuando esta desactivado (enviando), para que no se vuelva gris
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = tamano
        ) {
            ContenidoBoton(texto = texto, enviando = enviando, color = Color.White)
        }
    }
}

/**
 * Contenido del boton
 */
@Composable
private fun ContenidoBoton(texto: String, enviando: Boolean, color: Color) {
    if (enviando) {
        CircularProgressIndicator(color = color, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
    } else {
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = color
        )
    }
}

/**
 * Sustituir el punto por la coma en el precio
 */
private fun textoDePrecio(precio: Double): String {
    if (precio % 1.0 == 0.0) return precio.toInt().toString()
    val centimos = (precio * 100).roundToLong()   //4.5 -> 450
    val euros = centimos / 100                     //4
    val resto = (centimos % 100).toString().padStart(2, '0')  //50
    return "$euros,$resto"
}