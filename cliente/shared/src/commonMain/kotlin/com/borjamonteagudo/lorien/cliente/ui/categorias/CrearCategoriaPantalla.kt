package com.borjamonteagudo.lorien.cliente.ui.categorias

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.TipoCategoria
import com.borjamonteagudo.lorien.cliente.ui.CabeceraEscritorio
import com.borjamonteagudo.lorien.cliente.ui.CampoTexto
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import com.borjamonteagudo.lorien.cliente.ui.login.CajaError
import com.borjamonteagudo.lorien.cliente.ui.tema.Contenedor
import com.borjamonteagudo.lorien.cliente.ui.tema.PrimarioOscuro
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Formulario de creacion de categoria
 */
@Composable
fun CrearCategoriaPantalla(
    viewModel: CrearCategoriaViewModel,
    alTerminar: () -> Unit,   // Si se crea bien vuelve a la lista
    alCancelar: () -> Unit,    // Vuelve al la lista sin guardar
    editando: Boolean = false //true=formulario a editar
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Elecciones del formulario
    var nombre by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf(TipoCategoria.CLUB) }
    var imagen by rememberSaveable { mutableStateOf<String?>(null) }

    // Al editar: cuando llega la categoría del servidor, se rellenan los campos (solo una vez)
    val categoria by viewModel.categoria.collectAsStateWithLifecycle()
    var rellenado by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(categoria) {
        val actualCategoria = categoria
        if (actualCategoria != null && !rellenado) {
            nombre = actualCategoria.nombre
            tipo = actualCategoria.tipo
            imagen = actualCategoria.imagen
            rellenado = true
        }
    }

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
        CabeceraEscritorio(
            etiqueta = stringResource(Res.string.categorias_etiqueta),
            titulo = stringResource(
                if (editando) Res.string.categoria_editar_titulo else Res.string.crear_categoria_titulo
            ),
            subtitulo = stringResource(
                if (editando) Res.string.categoria_editar_subtitulo else Res.string.crear_categoria_subtitulo
            )
        )

        // Formulario a la izquierda, caja de ayuda a la derecha
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(start = 42.dp, end = 42.dp, top = 28.dp, bottom = 50.dp)
        ) {
            // La tarjeta del formulario
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .widthIn(max = 620.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    .padding(26.dp)
            ) {
                Text(
                    text = stringResource(
                        if (editando) Res.string.categoria_editar_titulo else Res.string.crear_categoria_nova
                    ),
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp)
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (actual is FormularioEstado.Error) {
                    CajaError(mensaje = actual.mensaje)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                //Titulo y texfield del nombre
                CampoTexto(
                    etiqueta = stringResource(Res.string.campo_nome),
                    valor = nombre,
                    alCambiar = { nombre = it }
                )

                Spacer(modifier = Modifier.height(16.dp))

                //Campo nombre categoria
                EtiquetaCampo(stringResource(Res.string.crear_categoria_tipo))
                Spacer(modifier = Modifier.height(8.dp))

                //Selector tipo categoria
                SelectorTipo(elegido = tipo, alElegir = { tipo = it })

                // Galería de imagenes solo para talleres
                if (tipo == TipoCategoria.TALLER) {
                    Spacer(modifier = Modifier.height(24.dp))
                    //"Imaxe do obradoiro"
                    EtiquetaCampo(stringResource(Res.string.crear_categoria_imaxe))

                    //Texto seleccion
                    Text(
                        text = stringResource(Res.string.crear_categoria_imaxe_texto),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                    )
                    // 10 casillas en 2 filas de 5
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        galeriaTalleres.chunked(5).forEach { fila ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                fila.forEach { imaxe ->
                                    CasillaGaleria(
                                        imagen = imaxe,
                                        elegida = imagen == imaxe.clave,
                                        alPulsar = { imagen = imaxe.clave }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(25.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(25.dp))

                // Botones abajo a la derecha
                Row(
                    horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.End),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    //Boton cancelar
                    OutlinedButton(
                        onClick = alCancelar,
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.heightIn(min = 48.dp).widthIn(min = 110.dp)
                    ) {
                        Text(stringResource(Res.string.cancelar))
                    }
                    //Boton aceptar -> "Crear categoria"
                    Button(
                        //Envio POST
                        onClick = { viewModel.guardar(nombre, tipo, imagen) },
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
                            Text(
                                stringResource(
                                    if (editando) Res.string.categoria_gardar else Res.string.crear_categoria_titulo
                                )
                            )
                        }
                    }
                }
            }

            CajaAyuda(
                titulo = stringResource(Res.string.crear_categoria_axuda_titulo),
                texto = stringResource(Res.string.crear_categoria_axuda_1) + "\n" +
                        stringResource(Res.string.crear_categoria_axuda_2)
            )
        }
    }
}

/**
 * Etiqueta pequeña encima de un textfdield
 */
@Composable
fun EtiquetaCampo(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp
        ),
        color = MaterialTheme.colorScheme.onSurface
    )
}

/**
 * Dos botones juntos de seleccionn de tipo "Club de lectura" || "Obradoiro"
 */
@Composable
private fun SelectorTipo(elegido: TipoCategoria, alElegir: (TipoCategoria) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
    ) {
        OpcionTipo(
            stringResource(Res.string.tipo_club), elegido == TipoCategoria.CLUB,
            { alElegir(TipoCategoria.CLUB) }, Modifier.weight(1f)
        )
        OpcionTipo(
            stringResource(Res.string.tipo_taller), elegido == TipoCategoria.TALLER,
            { alElegir(TipoCategoria.TALLER) }, Modifier.weight(1f)
        )
    }
}

/**
 * Cada un de los selectores del tipo de categoria
 */
@Composable
fun OpcionTipo(texto: String, elegida: Boolean, alPulsar: () -> Unit, modifier: Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 39.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (elegida) Contenedor else Color.Transparent)
            .clickable { alPulsar() }
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp
            ),
            color = if (elegida) PrimarioOscuro else MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Casilla de imagen del grid de galeria de imágenes
 */
@Composable
private fun CasillaGaleria(imagen: ImagenGaleria, elegida: Boolean, alPulsar: () -> Unit) {
    Column(modifier = Modifier.width(96.dp).clickable { alPulsar() }) {
        Box(
            modifier = Modifier
                .size(width = 96.dp, height = 64.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .then(
                    if (elegida) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                    else Modifier
                )
        ) { //La foto de la galería
            Image(
                painter = painterResource(imagen.imagen),
                contentDescription = stringResource(imagen.nombre),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
        Text(
            text = stringResource(imagen.nombre),
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                fontWeight = if (elegida) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (elegida) PrimarioOscuro else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

/**
 * Caja verde de ayuda "Como se utiliza?"
 */
@Composable
fun CajaAyuda(titulo: String, texto: String) {
    Column(
        modifier = Modifier
            .width(250.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(Contenedor)
            .padding(20.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(Color.White)
        ) {
            Icon(
                painter = painterResource(Res.drawable.icono_info),
                contentDescription = null,
                tint = PrimarioOscuro,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold),
            color = PrimarioOscuro,
            modifier = Modifier.padding(top = 11.dp)
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 17.6.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}