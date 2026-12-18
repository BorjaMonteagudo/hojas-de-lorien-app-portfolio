package com.borjamonteagudo.lorien.cliente.ui.inscritos

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.Inscrito
import com.borjamonteagudo.lorien.cliente.ui.*
import com.borjamonteagudo.lorien.cliente.ui.tema.Contenedor
import com.borjamonteagudo.lorien.cliente.ui.tema.Ocre
import com.borjamonteagudo.lorien.cliente.ui.tema.PrimarioOscuro
import org.jetbrains.compose.resources.stringResource

/**
 * Inscritos de un evento, resumen, confirmadas con asistencia y pago, y lista de espera
 */
@Composable
fun InscritosPantalla(
    viewModel: InscritosViewModel,
    alVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.cargar() }

    val accion by viewModel.accion.collectAsStateWithLifecycle()
    val avisos = remember { SnackbarHostState() }

    //Si falla un cambio de asistencia o pago, aviso abajo y lo marco como visto
    LaunchedEffect(accion) {
        val actualAccion = accion
        if (actualAccion is FormularioEstado.Error) {
            avisos.showSnackbar(actualAccion.mensaje)
            viewModel.accionVista()
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(rememberScrollState())
        ) {
            when (val actual = estado) {
                is InscritosEstado.Cargando -> Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().padding(60.dp)
                ) {
                    CircularProgressIndicator()
                }

                is InscritosEstado.Error -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(60.dp)
                ) {
                    Text(text = actual.mensaje, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.cargar() }) {
                        Text(stringResource(Res.string.tentar_de_novo))
                    }
                }

                is InscritosEstado.Datos -> {
                    val evento = actual.inscritos.evento
                    //Cabecera de escritorio, el titulo del evento y su fecha
                    CabeceraEscritorio(
                        etiqueta = stringResource(Res.string.inscritos_etiqueta),
                        titulo = evento.titulo,
                        subtitulo = "${fechaConDiaSemanaDe(evento.fechaHoraInicio)} · ${horaDe(evento.fechaHoraInicio)}"
                    )

                    Column(modifier = Modifier.padding(horizontal = 42.dp, vertical = 24.dp)) {
                        //Volver a los eventos
                        Text(
                            text = "← " + stringResource(Res.string.inscritos_volver),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { alVolver() }
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        FranjaResumen(
                            confirmadas = actual.inscritos.confirmadas.size,
                            enEspera = actual.inscritos.enEspera.size,
                            aforo = evento.aforo
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        //Confirmadas
                        val confirmadas = actual.inscritos.confirmadas
                        TarjetaLista(
                            titulo = stringResource(Res.string.inscritos_confirmadas),
                            cantidad = confirmadas.size,
                            subtitulo = null
                        ) {
                            CabeceraColumnas(
                                titulos = listOf(
                                    stringResource(Res.string.inscritos_col_persoa),
                                    stringResource(Res.string.inscritos_col_contacto)
                                ),
                                ultimas = listOf(
                                    stringResource(Res.string.inscritos_col_asistencia),
                                    stringResource(Res.string.inscritos_col_pagamento)
                                )
                            )
                            if (confirmadas.isEmpty()) {
                                Text(
                                    text = stringResource(Res.string.inscritos_sen_confirmadas),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(22.dp)
                                )
                            }
                            confirmadas.forEach { inscrito ->
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 62.dp).padding(horizontal = 22.dp)
                                ) {
                                    CeldaPersona(inscrito, Modifier.weight(1f))
                                    CeldaContacto(inscrito, Modifier.weight(1f))
                                    //Al cambiar uno, se manda tambien el otro tal como esta
                                    ControlAsistencia(
                                        asistio = inscrito.asistio,
                                        alCambiar = { nuevo -> viewModel.registrar(inscrito, nuevo, inscrito.pagado) },
                                        modifier = Modifier.width(anchoControl)
                                    )
                                    ControlPago(
                                        pagado = inscrito.pagado,
                                        alCambiar = { nuevo -> viewModel.registrar(inscrito, inscrito.asistio, nuevo) },
                                        modifier = Modifier.width(anchoControl)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))

                        //Lista de espera
                        val enEspera = actual.inscritos.enEspera
                        TarjetaLista(
                            titulo = stringResource(Res.string.inscritos_lista_espera),
                            cantidad = enEspera.size,
                            subtitulo = stringResource(Res.string.inscritos_orden_espera)
                        ) {
                            CabeceraColumnas(
                                titulos = listOf(
                                    stringResource(Res.string.inscritos_col_persoa),
                                    stringResource(Res.string.inscritos_col_contacto)
                                ),
                                ultimas = listOf(stringResource(Res.string.inscritos_col_inscricion))
                            )
                            if (enEspera.isEmpty()) {
                                Text(
                                    text = stringResource(Res.string.inscritos_sen_espera),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(22.dp)
                                )
                            }
                            enEspera.forEach { inscrito ->
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 62.dp).padding(horizontal = 22.dp)
                                ) {
                                    CeldaPersona(inscrito, Modifier.weight(1f))
                                    CeldaContacto(inscrito, Modifier.weight(1f))
                                    //Cuando se apuntó
                                    val fecha = inscrito.fechaInscripcion
                                    Text(
                                        text = "${diaDe(fecha)} ${mesCortoDe(fecha).lowercase()} - ${horaDe(fecha)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(anchoControl)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        SnackbarHost(hostState = avisos, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/**
 * Resumen superior de la tabla
 */
@Composable
private fun FranjaResumen(confirmadas: Int, enEspera: Int, aforo: Int?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 30.dp, vertical = 18.dp)
    ) {
        DatoResumen(confirmadas.toString(), stringResource(Res.string.inscritos_confirmadas))
        SeparadorResumen()
        DatoResumen(enEspera.toString(), stringResource(Res.string.inscritos_en_espera))
        SeparadorResumen()
        DatoResumen(aforo?.toString() ?: "—", stringResource(Res.string.inscritos_aforo))
    }
}

/**
 * Un dato de la franja, el numero grande y su texto debajo
 */
@Composable
private fun DatoResumen(numero: String, texto: String) {
    Column {
        Text(
            text = numero,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 27.sp, fontWeight = FontWeight.ExtraBold),
            color = Color.White
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = Color.White
        )
    }
}

/**
 * Separador entre los datos
 */
@Composable
private fun SeparadorResumen() {
    Box(
        modifier = Modifier
            .padding(horizontal = 28.dp)
            .width(1.dp)
            .height(36.dp)
            .background(Color.White.copy(alpha = 0.2f))
    )
}

/**
 * Tarjeta con titulo superior de las tablas
 */
@Composable
private fun TarjetaLista(
    titulo: String,
    cantidad: Int,
    subtitulo: String?,
    contenido: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                subtitulo?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            //Contador en pastilla verde
            Text(
                text = cantidad.toString(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.sp
                ),
                color = PrimarioOscuro,
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(Contenedor)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        contenido()
    }
}

/**
 * Titulos de als columnas
 */
@Composable
private fun CabeceraColumnas(titulos: List<String>, ultimas: List<String>) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .heightIn(min = 38.dp)
            .padding(horizontal = 22.dp)
    ) {
        //Las dos primeras columnas se reparten el ancho, las ultimas tienen ancho fijo
        titulos.forEach { TituloColumna(it, Modifier.weight(1f)) }
        ultimas.forEach { TituloColumna(it, Modifier.width(anchoControl)) }
    }
}

private val anchoControl = 150.dp

/**
 * Titulo de columna
 */
@Composable
private fun TituloColumna(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.64.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

/**
 * Persona-> circulo con las iniciales y el nombre ("Persoa eliminada" si borro su cuenta)
 */
@Composable
private fun CeldaPersona(inscrito: Inscrito, modifier: Modifier = Modifier) {
    val nombre = inscrito.nombre
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(32.dp).clip(CircleShape).background(Contenedor)
        ) {
            Text(
                text = iniciales(inscrito),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.sp
                ),
                color = PrimarioOscuro
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = if (nombre == null) stringResource(Res.string.inscritos_persoa_eliminada)
            else "$nombre ${inscrito.apellidos ?: ""}",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold)
        )
    }
}

/**
 * Contacto, correo y telefono debajo
 */
@Composable
private fun CeldaContacto(inscrito: Inscrito, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = inscrito.email ?: "—", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp))
        inscrito.telefono?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Iniciales, primera letra del nombre y de los apellidos, si se borra la cuenta -> "?"
 */
private fun iniciales(inscrito: Inscrito): String {
    val primera = inscrito.nombre?.firstOrNull() ?: return "?"
    val segunda = inscrito.apellidos?.firstOrNull() ?: ' '
    return "$primera$segunda".trim().uppercase()
}

/**
 * CHip de asistencia
 */
@Composable
private fun ControlAsistencia(asistio: Boolean, alCambiar: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Switch(
            checked = asistio,
            onCheckedChange = alCambiar,
            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(Res.string.inscritos_asistiu),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
        )
    }
}

/**
 * Dropdown Pagado / Pendente
 */
@Composable
private fun ControlPago(pagado: Boolean, alCambiar: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    //Comrpueba si esta desplegado el dropdown
    var abierto by remember { mutableStateOf(false) }
    val textoPagado = stringResource(Res.string.detalle_pagado)
    val textoPendente = stringResource(Res.string.detalle_pendente)

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { abierto = true },
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier.heightIn(min = 36.dp)
        ) {
            Text(
                text = if (pagado) textoPagado else textoPendente,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = if (pagado) MaterialTheme.colorScheme.primary else Ocre
            )
            Text(text = "  ▾", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            DropdownMenuItem(
                text = { Text(textoPagado) },
                onClick = {
                    abierto = false
                    alCambiar(true)
                }
            )
            DropdownMenuItem(
                text = { Text(textoPendente) },
                onClick = {
                    abierto = false
                    alCambiar(false)
                }
            )
        }
    }
}