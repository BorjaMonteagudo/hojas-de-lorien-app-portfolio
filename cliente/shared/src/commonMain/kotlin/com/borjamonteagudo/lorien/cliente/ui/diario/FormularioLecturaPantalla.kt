package com.borjamonteagudo.lorien.cliente.ui.diario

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.ui.CampoFechaHora
import com.borjamonteagudo.lorien.cliente.ui.DialogoConfirmacion
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import com.borjamonteagudo.lorien.cliente.ui.PortadaLibro
import com.borjamonteagudo.lorien.cliente.ui.detalle.CabeceraVolver
import com.borjamonteagudo.lorien.cliente.ui.login.CajaError
import com.borjamonteagudo.lorien.cliente.ui.tema.Error
import org.jetbrains.compose.resources.stringResource

/**
 * Formulario para añadir o modificar lecturas
 */
@Composable
fun FormularioLecturaPantalla(
    viewModel: FormularioLecturaViewModel,
    editando: Boolean,
    alVolver: () -> Unit,
    alTerminar: () -> Unit
) {
    val carga by viewModel.carga.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.cargar() }   //Solo hace algo al editar
    // Guardado o eliminado, vuelve
    LaunchedEffect(Unit) {
        viewModel.estado.collect { estado ->
            if (estado is FormularioEstado.Correcto) {
                viewModel.accionVista()
                alTerminar()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        CabeceraVolver(
            titulo = stringResource(if (editando) Res.string.lectura_editar_titulo else Res.string.diario_engadir),
            alVolver = alVolver
        )

        when (val actual = carga) {
            is CargaLectura.Cargando ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }

            is CargaLectura.Error ->
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(actual.mensaje, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                }

            is CargaLectura.Lista ->
                ContidoFormulario(datos = actual, editando = editando, viewModel = viewModel)
        }
    }
}

/**
 * Contenido del formulario, libros, campos y botones
 * Va en una función aparte para que fecha y notas se creen cuando los datos ya están cargados
 */
@Composable
private fun ContidoFormulario(datos: CargaLectura.Lista, editando: Boolean, viewModel: FormularioLecturaViewModel) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var fecha by rememberSaveable { mutableStateOf(datos.fecha) }
    var notas by rememberSaveable { mutableStateOf(datos.notas) }
    var mostrarEliminar by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 16.dp)
    ) {
        // Tarjeta del libro
        val forma = RoundedCornerShape(16.dp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(forma)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma)
                .background(MaterialTheme.colorScheme.surface)
                .padding(12.dp)
        ) {
            PortadaLibro(url = datos.libro.portadaUrl)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = datos.libro.titulo,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                datos.libro.autor?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        CampoFechaHora(
            etiqueta = stringResource(Res.string.lectura_data),
            valor = fecha,
            alCambiar = { fecha = it },
            ejemplo = stringResource(Res.string.lectura_data_exemplo),
            soloFecha = true
        )

        // Notas: varias líneas
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(Res.string.lectura_notas),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                textStyle = MaterialTheme.typography.bodyMedium,
                placeholder = {
                    Text(
                        stringResource(Res.string.lectura_notas_exemplo),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }, minLines = 4,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        val estadoActual = estado
        if (estadoActual is FormularioEstado.Error) {
            CajaError(estadoActual.mensaje)
        }

        Button(
            onClick = { viewModel.guardar(fecha, notas) },
            enabled = estado !is FormularioEstado.Enviando,
            shape = RoundedCornerShape(13.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Text(stringResource(if (editando) Res.string.editar_gardar else Res.string.lectura_gardar))
        }

        if (editando) {
            TextButton(
                onClick = { mostrarEliminar = true },
                colors = ButtonDefaults.textButtonColors(contentColor = Error),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(stringResource(Res.string.lectura_eliminar))
            }
        }
    }

    if (mostrarEliminar) {
        DialogoConfirmacion(
            icono = Res.drawable.icono_papelera,
            titulo = stringResource(Res.string.diario_eliminar_titulo),
            pregunta = datos.libro.titulo,
            aviso = stringResource(Res.string.diario_eliminar_aviso),
            textoConfirmar = stringResource(Res.string.xestion_eliminar_confirmar),
            alConfirmar = {
                viewModel.eliminar()
                mostrarEliminar = false
            },
            alVolver = { mostrarEliminar = false }
        )
    }
}