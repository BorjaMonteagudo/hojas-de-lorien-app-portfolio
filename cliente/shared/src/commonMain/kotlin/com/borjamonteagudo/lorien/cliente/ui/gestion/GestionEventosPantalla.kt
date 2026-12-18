package com.borjamonteagudo.lorien.cliente.ui.gestion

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.Evento
import com.borjamonteagudo.lorien.cliente.modelo.Modalidad
import com.borjamonteagudo.lorien.cliente.ui.*
import com.borjamonteagudo.lorien.cliente.ui.tema.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Tabla de eventos de la librera (escritorio): filtros, estados y acciones
 */
@Composable
fun GestionEventosPantalla(
    viewModel: GestionViewModel,
    alCrearEvento: () -> Unit,
    alVerInscritos: (Long) -> Unit,
    alEditar: (Long) -> Unit,
    alVerValoraciones: (Long) -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    //Cada vez que la pantalla aparece (por ejemplo, al volver de crear un evento) recarga
    LaunchedEffect(Unit) { viewModel.cargar() }

    //Filtro elegido en la pantalla
    var filtro by rememberSaveable { mutableStateOf(FiltroGestion.ACTIVOS) }
    //Paginación, filas por página, empieza en 0
    var porPagina by rememberSaveable { mutableStateOf(10) }
    var pagina by rememberSaveable { mutableStateOf(0) }
    //Al cambiar de filtro o de tamaño, vuelve a la primera página
    LaunchedEffect(filtro, porPagina) { pagina = 0 }

    //Para avisar si falla cancelar o eliminar
    val accion by viewModel.accion.collectAsStateWithLifecycle()
    val avisos = remember { SnackbarHostState() }
    LaunchedEffect(accion) {
        val actualAccion = accion
        if (actualAccion is FormularioEstado.Error) {
            avisos.showSnackbar(actualAccion.mensaje)
            viewModel.accionVista()
        }
    }

    //Evento del que se abrio el dialogo (null = dialogo cerrado)
    var paraCancelar by remember { mutableStateOf<Evento?>(null) }
    var paraEliminar by remember { mutableStateOf<Evento?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(rememberScrollState())
        ) {
            CabeceraEscritorio(
                etiqueta = stringResource(Res.string.crear_evento_etiqueta),
                titulo = stringResource(Res.string.nav_eventos),
                subtitulo = stringResource(Res.string.xestion_subtitulo),
                accion = {
                    Button(
                        onClick = alCrearEvento,
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(Res.string.crear_evento_titulo))
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            painter = painterResource(Res.drawable.icono_engadir),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            )

            //La tarjeta blanca con borde, como en Categorías
            Column(
                modifier = Modifier
                    .padding(start = 42.dp, end = 42.dp, top = 28.dp, bottom = 50.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            ) {
                when (val actual = estado) {
                    is GestionEstado.Cargando -> Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth().padding(40.dp)
                    ) {
                        CircularProgressIndicator()
                    }

                    is GestionEstado.Error -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(40.dp)
                    ) {
                        Text(text = actual.mensaje, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.cargar() }) {
                            Text(stringResource(Res.string.tentar_de_novo))
                        }
                    }

                    is GestionEstado.Datos -> {
                        //Chips de filtro con su contador
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 17.dp)
                        ) {
                            ChipFiltro(
                                stringResource(Res.string.xestion_filtro_activos),
                                actual.activos.size,
                                filtro == FiltroGestion.ACTIVOS
                            ) { filtro = FiltroGestion.ACTIVOS }
                            ChipFiltro(
                                stringResource(Res.string.xestion_filtro_rematados),
                                actual.rematados.size,
                                filtro == FiltroGestion.REMATADOS
                            ) { filtro = FiltroGestion.REMATADOS }
                            ChipFiltro(
                                stringResource(Res.string.xestion_filtro_cancelados),
                                actual.cancelados.size,
                                filtro == FiltroGestion.CANCELADOS
                            ) { filtro = FiltroGestion.CANCELADOS }
                            ChipFiltro(
                                stringResource(Res.string.xestion_filtro_todos),
                                actual.todos.size,
                                filtro == FiltroGestion.TODOS
                            ) { filtro = FiltroGestion.TODOS }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        //La lista del filtro elegido
                        val filas = when (filtro) {
                            FiltroGestion.TODOS -> actual.todos
                            FiltroGestion.ACTIVOS -> actual.activos
                            FiltroGestion.REMATADOS -> actual.rematados
                            FiltroGestion.CANCELADOS -> actual.cancelados
                        }

                        //Solo las filas de la página actual
                        val ultimaPagina = if (filas.isEmpty()) 0 else (filas.size - 1) / porPagina
                        val paginaActual = pagina.coerceAtMost(ultimaPagina)
                        val visibles = filas.drop(paginaActual * porPagina).take(porPagina)
                        CabeceraTabla()
                        visibles.forEach { fila ->
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            FilaEvento(
                                fila, alVerInscritos = { alVerInscritos(fila.gestion.evento.id) },
                                alCancelar = { paraCancelar = fila.gestion.evento },
                                alEliminar = { paraEliminar = fila.gestion.evento },
                                alEditar = { alEditar(fila.gestion.evento.id) },
                                alVerValoraciones = { alVerValoraciones(fila.gestion.evento.id) })
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        //Pie
                        PieTabla(
                            total = filas.size,
                            pagina = paginaActual,
                            porPagina = porPagina,
                            alCambiarPorPagina = { porPagina = it },
                            alCambiarPagina = { pagina = it }
                        )
                    }
                }
            }
        }
        //Dialogos y el aviso
        paraCancelar?.let { evento ->
            DialogoConfirmacion(
                icono = Res.drawable.icono_cancelar,
                titulo = stringResource(Res.string.xestion_cancelar_titulo),
                pregunta = stringResource(Res.string.xestion_cancelar_pregunta, evento.titulo),
                aviso = stringResource(Res.string.xestion_cancelar_aviso),
                textoConfirmar = stringResource(Res.string.global_confirmar),
                alConfirmar = {
                    viewModel.cancelar(evento.id)
                    paraCancelar = null
                },
                alVolver = { paraCancelar = null }
            )
        }

        paraEliminar?.let { evento ->
            DialogoConfirmacion(
                icono = Res.drawable.icono_papelera,
                titulo = stringResource(Res.string.xestion_eliminar_titulo),
                pregunta = stringResource(Res.string.xestion_eliminar_pregunta, evento.titulo),
                aviso = stringResource(Res.string.xestion_eliminar_aviso),
                textoConfirmar = stringResource(Res.string.xestion_eliminar_confirmar),
                alConfirmar = {
                    viewModel.eliminar(evento.id)
                    paraEliminar = null
                },
                alVolver = { paraEliminar = null }
            )
        }

        SnackbarHost(hostState = avisos, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/**
 * Pie de la tabla con cuántas filas mostrar
 */
@Composable
private fun PieTabla(
    total: Int,
    pagina: Int,
    porPagina: Int,
    alCambiarPorPagina: (Int) -> Unit,
    alCambiarPagina: (Int) -> Unit
) {
    val estilo = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp)
    val desde = if (total == 0) 0 else pagina * porPagina + 1
    val hasta = minOf(total, (pagina + 1) * porPagina)
    var abierto by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        //Prte izquierda muestra paginacion por páxina
        Text(
            stringResource(Res.string.xestion_mostrar),
            style = estilo,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = "$porPagina ▾",
                style = estilo.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                    .clickable { abierto = true }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                listOf(10, 25, 50).forEach { n ->
                    DropdownMenuItem(
                        text = { Text("$n") },
                        onClick = {
                            alCambiarPorPagina(n)
                            abierto = false
                        }
                    )
                }
            }
        }
        Text(
            stringResource(Res.string.xestion_por_paxina),
            style = estilo,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )

        //Parte derecha x eventos
        Text(
            stringResource(Res.string.xestion_rango, desde, hasta, total),
            style = estilo,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        BotonAccion(
            Res.drawable.icono_flecha_izquierda,
            stringResource(Res.string.xestion_anterior),
            activo = pagina > 0,
            alPulsar = { alCambiarPagina(pagina - 1) }
        )
        Spacer(Modifier.width(5.dp))
        BotonAccion(
            Res.drawable.icono_flecha,
            stringResource(Res.string.xestion_seguinte),
            activo = hasta < total,
            alPulsar = { alCambiarPagina(pagina + 1) }
        )
    }
}

/**
 * Chip de filtro con contador
 */
@Composable
private fun ChipFiltro(texto: String, cantidad: Int, elegida: Boolean, alPulsar: () -> Unit) {
    val forma = RoundedCornerShape(99.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(forma)
            .background(if (elegida) MaterialTheme.colorScheme.primary else Color.Transparent)
            .border(
                1.dp,
                if (elegida) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                forma
            )
            .clickable { alPulsar() }
            .padding(horizontal = 16.dp)
    ) {
        val estilo = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp
        )
        Text(
            text = texto,
            style = estilo,
            color = if (elegida) Color.White else MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = cantidad.toString(),
            style = estilo,
            color = if (elegida) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

//====================================   TABLA   ===========================================================
//Anchos de las columnas
private val anchoData = 105.dp
private val anchoModalidade = 95.dp
private val anchoInscricions = 80.dp
private val anchoEstado = 85.dp
private val anchoAccions = 260.dp

//==================================== CABECERA ===================================================================
/**
 * Fila con los titulos de las columnas
 */
@Composable
private fun CabeceraTabla() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .heightIn(min = 40.dp)
            .padding(horizontal = 18.dp)
    ) {
        TituloColumna(stringResource(Res.string.xestion_col_data), Modifier.width(anchoData))
        TituloColumna(stringResource(Res.string.xestion_col_evento), Modifier.weight(1.5f))
        TituloColumna(stringResource(Res.string.xestion_col_categoria), Modifier.weight(1f))
        TituloColumna(stringResource(Res.string.xestion_col_modalidade), Modifier.width(anchoModalidade))
        TituloColumna(stringResource(Res.string.xestion_col_inscricions), Modifier.width(anchoInscricions))
        TituloColumna(stringResource(Res.string.xestion_col_estado), Modifier.width(anchoEstado))
        TituloColumna(stringResource(Res.string.xestion_col_accions), Modifier.width(anchoAccions))
    }
}

/**
 * Titulo de una columna (igual que en categoriaas)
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
//=================================== FILA ===================================================================
/**
 * Una fila de la tabla, datos del evento y su estado
 */
@Composable
private fun FilaEvento(
    fila: FilaGestion,
    alVerInscritos: () -> Unit,
    alCancelar: () -> Unit,
    alEliminar: () -> Unit,
    alEditar: () -> Unit,
    alVerValoraciones: () -> Unit
) {
    val evento = fila.gestion.evento
    val inicio = evento.fechaHoraInicio
    val estiloPequeno = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().heightIn(min = 82.dp).padding(horizontal = 18.dp)
    ) {
        //Fecha: "15 out - 19:00"
        Text(
            text = "${diaDe(inicio)} ${mesCortoDe(inicio).lowercase()} · ${horaDe(inicio)}",
            style = estiloPequeno,
            color = TextoSecundario,
            modifier = Modifier.width(anchoData)
        )
        //Evento
        Text(
            text = evento.titulo,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.5f)
        )
        //Categoría
        Text(text = evento.categoria.nombre, style = estiloPequeno, modifier = Modifier.weight(1f))
        //Modalidad
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.width(anchoModalidade)) {
            val presencial = evento.modalidad == Modalidad.PRESENCIAL
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (presencial) MaterialTheme.colorScheme.primary else Ocre)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (presencial) stringResource(Res.string.modalidad_presencial)
                else stringResource(Res.string.modalidad_en_linea),
                style = estiloPequeno
            )
        }
        //Inscriciones
        val aforo = evento.aforo
        Text(
            text = if (aforo == null) "-" else "${fila.gestion.confirmadas}/$aforo",
            style = estiloPequeno.copy(fontWeight = FontWeight.ExtraBold),
            modifier = Modifier.width(anchoInscricions)
        )
        //Estado
        Box(modifier = Modifier.width(anchoEstado)) {
            PastillaEstado(fila.estado)
        }
        //Acciones, los botones de cada fila
        val vigente = fila.estado == EstadoEvento.ACTIVO || fila.estado == EstadoEvento.COMPLETO
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.width(anchoAccions)) {
            BotonAccion(
                Res.drawable.icono_editar,
                stringResource(Res.string.xestion_accion_editar),
                activo = vigente,
                alPulsar = alEditar
            )
            BotonAccion(
                Res.drawable.icono_perfil,
                stringResource(Res.string.xestion_accion_inscritos),
                activo = evento.modalidad == Modalidad.PRESENCIAL,
                alPulsar = alVerInscritos
            )
            //Valoraciones, solo eventos presenciales que ya terminaron
            BotonAccion(
                Res.drawable.icono_estrella,
                stringResource(Res.string.xestion_accion_valoracions),
                activo = fila.estado == EstadoEvento.REMATADO && evento.modalidad == Modalidad.PRESENCIAL,
                alPulsar = alVerValoraciones
            )
            BotonAccion(
                Res.drawable.icono_cancelar,
                stringResource(Res.string.xestion_accion_cancelar),
                activo = vigente,
                alPulsar = alCancelar
            )
            BotonAccion(
                Res.drawable.icono_papelera,
                stringResource(Res.string.xestion_accion_eliminar),
                activo = !fila.gestion.tieneInscripciones,
                peligro = true,
                alPulsar = alEliminar
            )
        }
    }
}

/**
 * Pastilla de color del estado del evento
 */
@Composable
private fun PastillaEstado(estado: EstadoEvento) {
    val (texto, fondo, color) = when (estado) {
        EstadoEvento.ACTIVO -> Triple(stringResource(Res.string.xestion_estado_activo), Contenedor, PrimarioOscuro)
        EstadoEvento.COMPLETO -> Triple(stringResource(Res.string.detalle_completo), ListaEsperaFondo, ListaEspera)
        EstadoEvento.REMATADO -> Triple(
            stringResource(Res.string.xestion_estado_rematado),
            SuperficieVariante,
            TextoSecundario
        )

        EstadoEvento.CANCELADO -> Triple(stringResource(Res.string.xestion_estado_cancelado), ErrorFondo, Error)
    }
    Text(
        text = texto,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp
        ),
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(fondo)
            .padding(horizontal = 8.dp, vertical = 5.dp)
    )
}

//==================================== BOTONES =====================================================================
/**
 * Boton cuadrado de accion con un icono
 */
@Composable
fun BotonAccion(
    icono: DrawableResource,
    descripcion: String,
    activo: Boolean,
    peligro: Boolean = false,  //true rojo
    alPulsar: () -> Unit
) {
    val forma = RoundedCornerShape(10.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(forma)
            .background(
                when {
                    !activo -> SuperficieVariante //desactivado
                    peligro -> ErrorFondo //rojo
                    else -> Fondo
                }
            )
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma)
            .clickable(enabled = activo) { alPulsar() }
    ) {
        Icon(
            painter = painterResource(icono),
            contentDescription = descripcion,
            tint = when {
                !activo -> TextoSecundario.copy(alpha = 0.5f)
                peligro -> Error
                else -> MaterialTheme.colorScheme.primary
            },
            modifier = Modifier.size(17.dp)
        )
    }
}

