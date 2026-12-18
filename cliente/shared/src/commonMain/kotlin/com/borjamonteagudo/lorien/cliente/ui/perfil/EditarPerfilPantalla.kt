package com.borjamonteagudo.lorien.cliente.ui.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.sesion.Sesion
import com.borjamonteagudo.lorien.cliente.ui.CampoTexto
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import com.borjamonteagudo.lorien.cliente.ui.detalle.CabeceraVolver
import com.borjamonteagudo.lorien.cliente.ui.login.CajaError
import org.jetbrains.compose.resources.stringResource

/**
 * Editar perfil (móvil)
 */
@Composable
fun EditarPerfilPantalla(
    viewModel: EditarPerfilViewModel,
    alVolver: () -> Unit
) {
    val usuario by Sesion.usuario.collectAsStateWithLifecycle()
    val accion by viewModel.estado.collectAsStateWithLifecycle()

    //rememberSaveable: si se gira el móvil, no se pierde lo escrito
    var nombre by rememberSaveable { mutableStateOf(usuario?.nombre ?: "") }
    var apellidos by rememberSaveable { mutableStateOf(usuario?.apellidos ?: "") }
    var email by rememberSaveable { mutableStateOf(usuario?.email ?: "") }
    var telefono by rememberSaveable { mutableStateOf(usuario?.telefono ?: "") }
    var actual by rememberSaveable { mutableStateOf("") }
    var nueva by rememberSaveable { mutableStateOf("") }
    var repetir by rememberSaveable { mutableStateOf("") }

    //Guardado bien, vuelve al Perfil
    LaunchedEffect(accion) {
        if (accion is FormularioEstado.Correcto) {
            viewModel.accionVista()
            alVolver()
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        CabeceraVolver(titulo = stringResource(Res.string.perfil_editar), alVolver = alVolver)
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            CampoTexto(
                etiqueta = stringResource(Res.string.editar_nome),
                valor = nombre,
                alCambiar = { nombre = it }
            )
            CampoTexto(
                etiqueta = stringResource(Res.string.editar_apelidos),
                valor = apellidos,
                alCambiar = { apellidos = it }
            )
            CampoTexto(
                etiqueta = stringResource(Res.string.editar_correo),
                valor = email,
                alCambiar = { email = it },
                teclado = KeyboardType.Email
            )
            CampoTexto(
                etiqueta = stringResource(Res.string.editar_telefono),
                valor = telefono,
                alCambiar = { telefono = it },
                teclado = KeyboardType.Phone
            )

            //========== CAMBIO CONTRASEÑA (OPCIONAL) ====================
            Text(
                text = stringResource(Res.string.editar_cambiar_contrasinal),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = stringResource(Res.string.editar_contrasinal_axuda),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CampoTexto(
                etiqueta = stringResource(Res.string.editar_contrasinal_actual),
                valor = actual,
                alCambiar = { actual = it },
                esContrasena = true
            )
            CampoTexto(
                etiqueta = stringResource(Res.string.editar_contrasinal_nova),
                valor = nueva,
                alCambiar = { nueva = it },
                esContrasena = true
            )
            CampoTexto(
                etiqueta = stringResource(Res.string.editar_contrasinal_repetir),
                valor = repetir,
                alCambiar = { repetir = it },
                esContrasena = true
            )

            //Error del ViewModel (validación o servidor)
            val estadoActual = accion
            if (estadoActual is FormularioEstado.Error) {
                CajaError(estadoActual.mensaje)
            }

            Button(
                onClick = { viewModel.guardar(nombre, apellidos, email, telefono, actual, nueva, repetir) },
                enabled = accion !is FormularioEstado.Enviando,   //evita doble pulsación
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(top = 4.dp)
            ) {
                Text(stringResource(Res.string.editar_gardar))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}