package com.borjamonteagudo.lorien.cliente.ui.novedades

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.Novedad
import com.borjamonteagudo.lorien.cliente.ui.*
import com.borjamonteagudo.lorien.cliente.ui.gestion.BotonAccion
import com.borjamonteagudo.lorien.cliente.ui.login.CajaError
import com.borjamonteagudo.lorien.cliente.ui.tema.TextoSecundario
import org.jetbrains.compose.resources.stringResource

/**
 * Novedades del escritorio, formulario para publicar o editar a la izquierda
 * y lista de publicadas a la derecha
 */
@Composable
fun GestionNovedadesPantalla(viewModel: GestionNovedadesViewModel) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val accion by viewModel.accion.collectAsStateWithLifecycle()
    val editando by viewModel.editando.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.cargar() }

    var paraEliminar by remember { mutableStateOf<Novedad?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(rememberScrollState())
        ) {
            CabeceraEscritorio(
                etiqueta = stringResource(Res.string.xestion_novidades_etiqueta),
                titulo = stringResource(Res.string.novidades_titulo),
                subtitulo = stringResource(Res.string.xestion_novidades_subtitulo)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.Top,
                modifier = Modifier.padding(start = 42.dp, end = 42.dp, top = 28.dp, bottom = 50.dp)
            ) {
                FormularioNovedad(
                    editando = editando,
                    accion = accion,
                    alGuardar = { titulo, texto, url -> viewModel.guardar(titulo, texto, url) },
                    alCancelarEdicion = { viewModel.cancelarEditar() },
                    alGuardado = { viewModel.accionVista() },
                    modifier = Modifier.width(300.dp)
                )

                ListaPublicadas(
                    estado = estado,
                    editando = editando,
                    alEditar = { novedad -> viewModel.empezarEditar(novedad) },
                    alEliminar = { novedad -> paraEliminar = novedad },
                    alReintentar = { viewModel.cargar() },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        paraEliminar?.let { novedad ->
            DialogoConfirmacion(
                icono = Res.drawable.icono_papelera,
                titulo = stringResource(Res.string.xestion_novidade_eliminar_titulo),
                pregunta = stringResource(Res.string.xestion_novidade_eliminar_pregunta, novedad.titulo),
                aviso = stringResource(Res.string.xestion_eliminar_aviso),
                textoConfirmar = stringResource(Res.string.xestion_eliminar_confirmar),
                alConfirmar = {
                    viewModel.eliminar(novedad)
                    paraEliminar = null
                },
                alVolver = { paraEliminar = null }
            )
        }
    }
}

//==================================== FORMULARIO ==============================================================
/**
 * Parte izquierda con "Nueva publucacion" o "Editar publicación"
 */
@Composable
private fun FormularioNovedad(
    editando: Novedad?,
    accion: FormularioEstado,
    alGuardar: (String, String, String) -> Unit,
    alCancelarEdicion: () -> Unit,
    alGuardado: () -> Unit,
    modifier: Modifier = Modifier
) {
    //Datos escribe usuario escritorio
    var titulo by rememberSaveable { mutableStateOf("") }
    var texto by rememberSaveable { mutableStateOf("") }
    var url by rememberSaveable { mutableStateOf("") }

    //Al pulsar editar (o al salir de editar) se rellenan o se vacían los campos
    LaunchedEffect(editando) {
        titulo = editando?.titulo ?: ""
        texto = editando?.texto ?: ""
        url = editando?.url ?: ""
    }

    //Al guardar bien, los campos se vacían para la siguiente
    LaunchedEffect(accion) {
        if (accion is FormularioEstado.Correcto) {
            titulo = ""
            texto = ""
            url = ""
            alGuardado()
        }
    }

    val enviando = accion is FormularioEstado.Enviando
    val forma = RoundedCornerShape(14.dp)

    Column(
        modifier = modifier
            .clip(forma)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(20.dp)
        ) {
            Column {
                Text(
                    text = stringResource(
                        if (editando == null) Res.string.xestion_novidade_nova else Res.string.xestion_novidade_editar
                    ),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = stringResource(
                        if (editando == null) Res.string.xestion_novidade_nova_sub else Res.string.xestion_novidade_editar_sub
                    ),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (accion is FormularioEstado.Error) {
                CajaError(mensaje = accion.mensaje)
            }

            CampoTexto(
                etiqueta = stringResource(Res.string.xestion_novidade_campo_titulo),
                valor = titulo,
                alCambiar = { titulo = it },
                ejemplo = stringResource(Res.string.xestion_novidade_campo_titulo_exemplo)
            )
            CampoTexto(
                etiqueta = stringResource(Res.string.xestion_novidade_campo_texto),
                valor = texto,
                alCambiar = { texto = it },
                ejemplo = stringResource(Res.string.xestion_novidade_campo_texto_exemplo),
                lineas = 4
            )
            CampoTexto(
                etiqueta = stringResource(Res.string.xestion_novidade_campo_ligazon),
                valor = url,
                alCambiar = { url = it },
                ejemplo = "instagram.com/…",
                teclado = KeyboardType.Uri
            )

            Button(
                onClick = { alGuardar(titulo, texto, url) },
                enabled = !enviando,
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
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
                            if (editando == null) Res.string.xestion_novidade_publicar else Res.string.xestion_novidade_gardar
                        )
                    )
                }
            }

            //Solo editando, salir sin guardar
            if (editando != null) {
                TextButton(onClick = alCancelarEdicion, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.xestion_novidade_cancelar_edicion))
                }
            }
        }
    }
}

//==================================== LISTA ===================================================================
/**
 * Parte de la derecha novedades
 */
@Composable
private fun ListaPublicadas(
    estado: NovedadesEstado,
    editando: Novedad?,
    alEditar: (Novedad) -> Unit,
    alEliminar: (Novedad) -> Unit,
    alReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val forma = RoundedCornerShape(14.dp)
    var cuantas by remember { mutableStateOf(10) }
    Column(
        modifier = modifier
            .clip(forma)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        when (estado) {
            is NovedadesEstado.Cargando -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth().padding(40.dp)
            ) {
                CircularProgressIndicator()
            }

            is NovedadesEstado.Error -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().padding(40.dp)
            ) {
                Text(text = estado.mensaje, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = alReintentar) {
                    Text(stringResource(Res.string.tentar_de_novo))
                }
            }

            is NovedadesEstado.Datos -> {
                //Cabecera: «Publicadas» y el contador
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.xestion_novidades_publicadas),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    val total = estado.novedades.size
                    Text(
                        text = if (total == 1) stringResource(Res.string.xestion_novidades_total_unha)
                        else stringResource(Res.string.xestion_novidades_total, total),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (estado.novedades.isEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = stringResource(Res.string.novidades_baleiro),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }

                estado.novedades.take(cuantas).forEach { novedad ->
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    FilaNovedad(
                        novedad = novedad,
                        seleccionada = novedad.id == editando?.id,
                        alEditar = { alEditar(novedad) },
                        alEliminar = { alEliminar(novedad) }
                    )
                }
                if (cuantas < estado.novedades.size) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TextButton(
                        onClick = { cuantas += 10 },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(Res.string.novidades_ver_mais))
                    }
                }
            }
        }
    }
}

/**
 * Una fila de novedad con fecha, título, extracto, enlace y los botones de editar y eliminar
 */
@Composable
private fun FilaNovedad(
    novedad: Novedad,
    seleccionada: Boolean,
    alEditar: () -> Unit,
    alEliminar: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (seleccionada) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                else Color.Transparent
            )
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        //Fecha
        Text(
            text = fechaDe(novedad.fechaPublicacion),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = TextoSecundario,
            modifier = Modifier.width(110.dp).padding(top = 2.dp)
        )

        //Título, extracto y enlace
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = novedad.titulo,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (novedad.texto != null) {
                Text(
                    text = novedad.texto,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (novedad.url != null) {
                Text(
                    text = "↗ " + enlaceCorto(novedad.url),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        //Botones
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            BotonAccion(
                Res.drawable.icono_editar,
                stringResource(Res.string.xestion_accion_editar),
                activo = true,
                alPulsar = alEditar
            )
            BotonAccion(
                Res.drawable.icono_papelera,
                stringResource(Res.string.xestion_accion_eliminar),
                activo = true,
                peligro = true,
                alPulsar = alEliminar
            )
        }
    }
}

/**
 * Limpia enlace url
 * Quita "https://" y "www." para enseñar el enlace corto https://www.instagram.com/lorien → instagram.com/lorien
 */
private fun enlaceCorto(url: String): String {
    return url.substringAfter("://").removePrefix("www.").removeSuffix("/")
}