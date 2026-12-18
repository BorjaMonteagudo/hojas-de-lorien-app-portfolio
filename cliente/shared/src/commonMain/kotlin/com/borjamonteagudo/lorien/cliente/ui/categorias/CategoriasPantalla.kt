package com.borjamonteagudo.lorien.cliente.ui.categorias

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.CategoriaGestion
import com.borjamonteagudo.lorien.cliente.modelo.TipoCategoria
import com.borjamonteagudo.lorien.cliente.red.clienteHttp
import com.borjamonteagudo.lorien.cliente.repositorio.CategoriaRepositorio
import com.borjamonteagudo.lorien.cliente.ui.CabeceraEscritorio
import com.borjamonteagudo.lorien.cliente.ui.DialogoConfirmacion
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import com.borjamonteagudo.lorien.cliente.ui.gestion.BotonAccion
import com.borjamonteagudo.lorien.cliente.ui.tema.Contenedor
import com.borjamonteagudo.lorien.cliente.ui.tema.ListaEspera
import com.borjamonteagudo.lorien.cliente.ui.tema.ListaEsperaFondo
import com.borjamonteagudo.lorien.cliente.ui.tema.PrimarioOscuro
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Categorías, tabla con nombre, tipo y acciones y botón "Nova categoría"
 */
@Composable
fun CategoriasPantalla(
    alNuevaCategoria: () -> Unit,
    alEditar: (Long) -> Unit,
    viewModel: CategoriasViewModel = viewModel { CategoriasViewModel(CategoriaRepositorio(clienteHttp)) }
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Cada vez que la pantalla aparece recarga la lista
    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    // Aviso abajo si no se puede eliminar (por ejemplo, tiene eventos)
    val accion by viewModel.accion.collectAsStateWithLifecycle()
    val avisos = remember { SnackbarHostState() }
    LaunchedEffect(accion) {
        val actualAccion = accion
        if (actualAccion is FormularioEstado.Error) {
            avisos.showSnackbar(actualAccion.mensaje)
            viewModel.accionVista()
        }
    }

    // Categoría de la que se abrió el diálogo de eliminar (null = cerrado)
    var paraEliminar by remember { mutableStateOf<CategoriaGestion?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(rememberScrollState())
        ) {
            CabeceraEscritorio(
                etiqueta = stringResource(Res.string.categorias_etiqueta),
                titulo = stringResource(Res.string.nav_categorias),
                subtitulo = stringResource(Res.string.categorias_subtitulo)
            )

            // La tarjeta blanca con borde
            Column(
                modifier = Modifier
                    .padding(start = 42.dp, end = 42.dp, top = 28.dp, bottom = 50.dp)
                    .widthIn(max = 1276.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            ) {
                // Cabecera de la tarjeta con titulos a la izquierda y boton a la derecha de nueva categoria
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 20.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.categorias_activas),
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp)
                        )
                        Text(
                            text = stringResource(Res.string.categorias_activas_texto),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                    Button(
                        onClick = alNuevaCategoria,
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(Res.string.categorias_nova))
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            painter = painterResource(Res.drawable.icono_engadir),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                when (val actual = estado) {
                    is CategoriasEstado.Cargando -> Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth().padding(40.dp)
                    ) {
                        CircularProgressIndicator()
                    }

                    is CategoriasEstado.Error -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(40.dp)
                    ) {
                        Text(text = actual.mensaje, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.cargar() }) {
                            Text(stringResource(Res.string.tentar_de_novo))
                        }
                    }

                    is CategoriasEstado.Datos -> {
                        // Fila superior de la tabla
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .heightIn(min = 38.dp)
                                .padding(horizontal = 22.dp)
                        ) {
                            TituloColumna(stringResource(Res.string.categorias_col_nome), Modifier.weight(1f))
                            TituloColumna(stringResource(Res.string.categorias_col_tipo), Modifier.weight(0.8f))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.width(anchoEventos)
                            ) {
                                TituloColumna(
                                    stringResource(Res.string.categorias_col_eventos)
                                )
                            }
                            TituloColumna(
                                stringResource(Res.string.categorias_col_accions),
                                Modifier.weight(1.8f)
                            )
                        }
                        // Una fila por categoría
                        actual.categorias.forEach { categoria ->
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 70.dp).padding(horizontal = 22.dp)
                            ) {
                                Text(
                                    text = categoria.nombre,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Box(modifier = Modifier.weight(0.8f)) {
                                    EtiquetaTipo(tipo = categoria.tipo)
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.width(anchoEventos)
                                ) {
                                    Text(
                                        text = categoria.eventos.toString(),
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    )
                                }
                                // Acciones
                                val puedeEliminar = categoria.eventos == 0L
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1.8f)
                                ) {
                                    BotonAccion(
                                        Res.drawable.icono_editar,
                                        stringResource(Res.string.xestion_accion_editar),
                                        activo = true,
                                        alPulsar = { alEditar(categoria.id) }
                                    )
                                    BotonAccion(
                                        Res.drawable.icono_papelera,
                                        stringResource(Res.string.xestion_accion_eliminar),
                                        activo = puedeEliminar,
                                        peligro = true,
                                        alPulsar = { paraEliminar = categoria }
                                    )
                                    if (!puedeEliminar) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(Res.string.categoria_non_eliminar),
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Diálogo de eliminar
        paraEliminar?.let { categoria ->
            DialogoConfirmacion(
                icono = Res.drawable.icono_papelera,
                titulo = stringResource(Res.string.categoria_eliminar_titulo),
                pregunta = stringResource(Res.string.categoria_eliminar_pregunta, categoria.nombre),
                aviso = stringResource(Res.string.xestion_eliminar_aviso),
                textoConfirmar = stringResource(Res.string.xestion_eliminar_confirmar),
                alConfirmar = {
                    viewModel.eliminar(categoria.id)
                    paraEliminar = null
                },
                alVolver = { paraEliminar = null }
            )
        }

        SnackbarHost(hostState = avisos, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/**
 * Titulo de cada columna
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
 * Etiqueta del tipo, verde para club, dorada para taller
 */
@Composable
private fun EtiquetaTipo(tipo: TipoCategoria) {
    val (texto, fondo, color) = when (tipo) {
        TipoCategoria.CLUB -> Triple(stringResource(Res.string.tipo_club), Contenedor, PrimarioOscuro)
        TipoCategoria.TALLER -> Triple(stringResource(Res.string.tipo_taller), ListaEsperaFondo, ListaEspera)
    }
    Text(
        text = texto,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.sp),
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(fondo)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

//Ancho de la columna del número de eventos
private val anchoEventos = 80.dp