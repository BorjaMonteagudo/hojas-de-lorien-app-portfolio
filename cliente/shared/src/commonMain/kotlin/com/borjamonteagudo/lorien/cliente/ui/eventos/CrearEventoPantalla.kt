package com.borjamonteagudo.lorien.cliente.ui.eventos

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.Categoria
import com.borjamonteagudo.lorien.cliente.modelo.Libro
import com.borjamonteagudo.lorien.cliente.modelo.Modalidad
import com.borjamonteagudo.lorien.cliente.modelo.TipoCategoria
import com.borjamonteagudo.lorien.cliente.ui.*
import com.borjamonteagudo.lorien.cliente.ui.categorias.CajaAyuda
import com.borjamonteagudo.lorien.cliente.ui.categorias.EtiquetaCampo
import com.borjamonteagudo.lorien.cliente.ui.categorias.OpcionTipo
import com.borjamonteagudo.lorien.cliente.ui.login.CajaError
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Formulario "Crear evento"
 */
@Composable
fun CrearEventoPantalla(
    viewModel: CrearEventoViewModel,
    alTerminar: () -> Unit,
    alCancelar: () -> Unit,
    editando: Boolean = false //true si se abre el "modificar"
) {
    //Los dos marcadores del ViewModel
    val opciones by viewModel.opciones.collectAsStateWithLifecycle()
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val busqueda by viewModel.busqueda.collectAsStateWithLifecycle()

    //Lo que escribe o elige la librera (estado en pantalla)
    var titulo by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var categoriaId by rememberSaveable { mutableStateOf<Long?>(null) }
    var libroId by rememberSaveable { mutableStateOf<Long?>(null) }
    var modalidad by rememberSaveable { mutableStateOf(Modalidad.PRESENCIAL) }
    var inicio by rememberSaveable { mutableStateOf("") }
    var fin by rememberSaveable { mutableStateOf("") }
    var aforo by rememberSaveable { mutableStateOf("") }
    var precio by rememberSaveable { mutableStateOf("") }
    var urlExterna by rememberSaveable { mutableStateOf("") }
    //Lo que escribe en el buscador de libros
    var textoBusqueda by rememberSaveable { mutableStateOf("") }
    //El libro elegido, para dibujar la tarjeta (su id va en libroId)
    var libroElegido by remember { mutableStateOf<Libro?>(null) }

    LaunchedEffect(estado) {
        if (estado is FormularioEstado.Correcto) alTerminar()
    }

    val enviando = estado is FormularioEstado.Enviando
    val actual = estado

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState())
    ) {
        //El evento que se edita (cuando ya ha llegado del servidor)
        val eventoEditar = (opciones as? OpcionesEstado.Listas)?.evento

        var mostrarAvisoAforo by remember { mutableStateOf(false) }

        //Editar, cuando llega el evento se rellenan los campos
        var rellenado by rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(eventoEditar) {
            val e = eventoEditar
            if (e != null && !rellenado) {
                titulo = e.titulo
                descripcion = e.descripcion ?: ""
                categoriaId = e.categoria.id
                libroId = e.libro?.id
                libroElegido = e.libro
                modalidad = e.modalidad
                inicio = aTextoFormulario(e.fechaHoraInicio)
                fin = aTextoFormulario(e.fechaHoraFin)
                aforo = e.aforo?.toString() ?: ""
                precio = e.precio?.toString() ?: ""
                urlExterna = e.urlExterna ?: ""
                rellenado = true
            }
        }

        CabeceraEscritorio(
            etiqueta = stringResource(Res.string.crear_evento_etiqueta),
            titulo = if (editando) stringResource(Res.string.xestion_accion_editar)
            else stringResource(Res.string.crear_evento_titulo),
            subtitulo = if (editando) eventoEditar?.titulo ?: ""
            else stringResource(Res.string.crear_evento_subtitulo)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(start = 42.dp, end = 42.dp, top = 28.dp, bottom = 50.dp)
        ) {
            //Tarjeta del formulario
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .widthIn(max = 780.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    .padding(26.dp)
            ) {
                when (val listas = opciones) {
                    is OpcionesEstado.Cargando -> Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth().padding(40.dp)
                    ) {
                        CircularProgressIndicator()
                    }

                    is OpcionesEstado.Error -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(40.dp)
                    ) {
                        Text(text = listas.mensaje, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.cargarOpciones() }) {
                            Text(stringResource(Res.string.tentar_de_novo))
                        }
                    }

                    is OpcionesEstado.Listas -> {
                        //La categoría elegida (o null), para saber si es club
                        val categoria = listas.categorias.find { it.id == categoriaId }

                        if (actual is FormularioEstado.Error) {
                            CajaError(mensaje = actual.mensaje)
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        //Bloque de : ---------- Información xeral ----------
                        TituloSeccion(stringResource(Res.string.crear_evento_info))
                        Spacer(modifier = Modifier.height(16.dp))

                        SelectorCategoria(
                            categorias = listas.categorias,
                            elegida = categoria,
                            alElegir = { id -> categoriaId = id }
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        CampoTexto(
                            etiqueta = stringResource(Res.string.crear_evento_campo_titulo),
                            valor = titulo,
                            alCambiar = { titulo = it },
                            ejemplo = stringResource(Res.string.crear_evento_campo_titulo_exemplo)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        CampoTexto(
                            etiqueta = stringResource(Res.string.crear_evento_descricion),
                            valor = descripcion,
                            alCambiar = { descripcion = it },
                            ejemplo = stringResource(Res.string.crear_evento_descricion_exemplo),
                            lineas = 3
                        )

                        Separador()

                        //Bloque: ---------- Formato e data ----------
                        TituloSeccion(stringResource(Res.string.crear_evento_formato))
                        Spacer(modifier = Modifier.height(16.dp))

                        EtiquetaCampo(stringResource(Res.string.crear_evento_modalidade))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .widthIn(max = 340.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(4.dp)
                        ) {
                            OpcionTipo(
                                stringResource(Res.string.modalidad_presencial),
                                modalidad == Modalidad.PRESENCIAL,
                                { modalidad = Modalidad.PRESENCIAL },
                                Modifier.weight(1f)
                            )
                            OpcionTipo(
                                stringResource(Res.string.modalidad_en_linea), modalidad == Modalidad.ONLINE,
                                { modalidad = Modalidad.ONLINE }, Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CampoFechaHora(
                                etiqueta = stringResource(Res.string.crear_evento_inicio),
                                valor = inicio,
                                alCambiar = { inicio = it },
                                ejemplo = stringResource(Res.string.crear_evento_data_exemplo),
                                modifier = Modifier.weight(1f)
                            )
                            CampoFechaHora(
                                etiqueta = stringResource(Res.string.crear_evento_fin),
                                valor = fin,
                                alCambiar = { fin = it },
                                ejemplo = stringResource(Res.string.crear_evento_data_exemplo),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        if (modalidad == Modalidad.PRESENCIAL) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CampoTexto(
                                    etiqueta = stringResource(Res.string.crear_evento_aforo),
                                    valor = aforo,
                                    alCambiar = { aforo = it },
                                    ejemplo = "10",
                                    teclado = KeyboardType.Number,
                                    modifier = Modifier.weight(1f)
                                )
                                CampoTexto(
                                    etiqueta = stringResource(Res.string.crear_evento_prezo),
                                    valor = precio,
                                    alCambiar = { precio = it },
                                    ejemplo = "0,00",
                                    teclado = KeyboardType.Decimal,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            CampoTexto(
                                etiqueta = stringResource(Res.string.crear_evento_ligazon),
                                valor = urlExterna,
                                alCambiar = { urlExterna = it },
                                ejemplo = stringResource(Res.string.crear_evento_ligazon_exemplo),
                                teclado = KeyboardType.Uri
                            )
                        }

                        //Bloque de: ---------- Libro do club (solo clubs) ----------
                        if (categoria?.tipo == TipoCategoria.CLUB) {
                            Separador()
                            TituloSeccion(stringResource(Res.string.crear_evento_libro))
                            Spacer(modifier = Modifier.height(12.dp))

                            //Buscador
                            EtiquetaCampo(stringResource(Res.string.crear_evento_libro_etiqueta))
                            Spacer(modifier = Modifier.height(8.dp))
                            CampoBuscarLibro(
                                texto = textoBusqueda,
                                alCambiar = { textoBusqueda = it },
                                alBuscar = { viewModel.buscarLibro(textoBusqueda) },
                                buscando = busqueda is BusquedaEstado.Buscando
                            )

                            //La tarjeta del libro elegido (si hay uno)
                            libroElegido?.let { libro ->
                                Spacer(modifier = Modifier.height(12.dp))
                                TarjetaLibroSeleccionado(
                                    libro = libro,
                                    alQuitar = {
                                        libroId = null
                                        libroElegido = null
                                    }
                                )
                            }

                            //Los resultados de la búsqueda o el aviso de error
                            when (val actualBusqueda = busqueda) {
                                is BusquedaEstado.Resultados -> {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    if (actualBusqueda.libros.isEmpty()) {
                                        Text(
                                            text = stringResource(Res.string.crear_evento_libro_sen_resultados),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            actualBusqueda.libros.forEach { libroGoogle ->
                                                FilaLibroResultado(
                                                    libro = libroGoogle,
                                                    alPulsar = {
                                                        viewModel.elegirLibro(libroGoogle) { libro ->
                                                            libroId = libro.id      //para guardar el evento
                                                            libroElegido = libro    //para la tarjeta
                                                            textoBusqueda = ""      //limpia el buscador
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                is BusquedaEstado.Error -> {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    CajaError(mensaje = actualBusqueda.mensaje)
                                }

                                else -> {} //Esperando o Buscando: no se enseña nada más
                            }
                        }

                        Separador()

                        //¿Cuantas personas con plaza pasarian a espera? (solo al editar y bajar el aforo)
                        val confirmadasAhora = eventoEditar?.let { (it.aforo ?: 0) - (it.plazasLibres ?: 0) } ?: 0
                        val aforoNuevo = aforo.trim().toIntOrNull()
                        val pasanAEspera = if (editando && modalidad == Modalidad.PRESENCIAL && aforoNuevo != null)
                            confirmadasAhora - aforoNuevo else 0

                        //Guardar (crear o modificar)
                        val guardar = {
                            viewModel.crear(
                                titulo,
                                descripcion,
                                categoria,
                                libroId,
                                inicio,
                                fin,
                                modalidad,
                                urlExterna,
                                aforo,
                                precio
                            )
                        }

                        //Aviso antes de guardar si alguien pierde la plaza (mismo dialogo que cancelar/eliminar)
                        if (mostrarAvisoAforo) {
                            DialogoConfirmacion(
                                icono = Res.drawable.icono_perfil,
                                titulo = stringResource(Res.string.editar_aviso_aforo_titulo),
                                pregunta = if (pasanAEspera == 1) stringResource(Res.string.editar_aviso_aforo_texto_unha)
                                else stringResource(Res.string.editar_aviso_aforo_texto_varias, pasanAEspera),
                                aviso = stringResource(Res.string.editar_aviso_aforo_lembrar),
                                textoConfirmar = stringResource(Res.string.global_confirmar),
                                alConfirmar = {
                                    mostrarAvisoAforo = false
                                    guardar()
                                },
                                alVolver = { mostrarAvisoAforo = false }
                            )
                        }
                        //Bloque de: ---------- Botones ----------
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.End),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = alCancelar,
                                shape = RoundedCornerShape(13.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.heightIn(min = 48.dp).widthIn(min = 110.dp)
                            ) {
                                Text(stringResource(Res.string.cancelar))
                            }
                            Button(
                                onClick = {
                                    //Si alguien pierde la plaza, primero aviso, sino, guardar directamente
                                    if (pasanAEspera > 0) mostrarAvisoAforo = true else guardar()
                                },
                                enabled = !enviando,
                                shape = RoundedCornerShape(13.dp),
                                modifier = Modifier.heightIn(min = 48.dp).widthIn(min = 110.dp)
                            ) {
                                if (enviando) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Text(stringResource(Res.string.crear_evento_gardar))
                                }
                            }
                        }
                    }
                }
            }
            //Caja de ayuda arriba derecha
            CajaAyuda(
                titulo = stringResource(Res.string.crear_evento_axuda_titulo),
                texto = stringResource(Res.string.crear_evento_axuda_texto)
            )
        }
    }
}

/**
 * Título de cada bloque del formulario
 */
@Composable
private fun TituloSeccion(texto: String) {
    Text(text = texto, style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp))
}

/**
 * Hueco + línea + hueco entre los distintos bloques
 */
@Composable
private fun Separador() {
    Spacer(modifier = Modifier.height(22.dp))
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Spacer(modifier = Modifier.height(22.dp))
}

/**
 * Fecha del servidor al formato del formulario: "2026-12-10T18:00:00" -> "2026-12-10 18:00"
 */
private fun aTextoFormulario(fecha: String): String = fecha.substring(0, 16).replace('T', ' ')

/**
 * Desplegable de categorías
 */
@Composable
private fun SelectorCategoria(
    categorias: List<Categoria>,
    elegida: Categoria?,
    alElegir: (Long) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    //Ancho del campo, para que la lista mida lo mismo
    var ancho by remember { mutableStateOf(0) }
    val densidad = LocalDensity.current

    Box(modifier = Modifier.fillMaxWidth().onSizeChanged { ancho = it.width }) {
        CampoTexto(
            etiqueta = stringResource(Res.string.crear_evento_categoria),
            valor = elegida?.nombre ?: "",
            alCambiar = {},
            ejemplo = stringResource(Res.string.crear_evento_categoria_exemplo),
            modifier = Modifier.fillMaxWidth()
        )
        //Flecha hacia abajo a la derecha del campo
        Icon(
            painter = painterResource(Res.drawable.icono_flecha),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 19.dp)
                .size(18.dp)
                .rotate(if (abierto) 270f else 90f)
        )
        //Capa encima para abrir la lista al pulsar
        Box(modifier = Modifier.matchParentSize().clickable { abierto = true })

        DropdownMenu(
            expanded = abierto,
            onDismissRequest = { abierto = false },
            modifier = Modifier
                .width(with(densidad) { ancho.toDp() })
                .heightIn(max = 320.dp)
        ) {
            categorias.forEach { c ->
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(c.nombre, modifier = Modifier.weight(1f))
                            Text(
                                text = stringResource(
                                    if (c.tipo == TipoCategoria.CLUB) Res.string.tipo_club else Res.string.tipo_taller
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    onClick = {
                        alElegir(c.id)
                        abierto = false
                    }
                )
            }
        }
    }
}