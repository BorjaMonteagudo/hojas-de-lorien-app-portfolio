package com.borjamonteagudo.lorien.cliente.ui.login

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.esEscritorio
import com.borjamonteagudo.lorien.cliente.ui.CampoTexto
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import com.borjamonteagudo.lorien.cliente.ui.Marca
import org.jetbrains.compose.resources.stringResource

/**
 * Pantalla de inicio de sesión
 */
@Composable
fun LoginPantalla(
    viewModel: LoginVIewModel,
    alEntrar: () -> Unit,
    alContinuarInvitado: () -> Unit,
    alCrearConta: () -> Unit,
    alOlvidarContraseña: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Lo que se escribe en los campos (estado de la pantalla, como los filtros)
    var email by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }

    // Cuando el estado pasa a Correcto, salta a Eventos
    LaunchedEffect(estado) {
        if (estado is FormularioEstado.Correcto) {
            viewModel.reiniciar()
            alEntrar()
        }
    }

    val enviando = estado is FormularioEstado.Enviando

    // Fondo verde y la tarjeta blanca centrada
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 14.dp, end = 14.dp, top = 34.dp, bottom = 30.dp)
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 22.dp, vertical = 26.dp)
        ) {
            CabeceraLogin()

            Spacer(modifier = Modifier.height(26.dp))

            // Caja de error, solo si el estado es Error
            val actual = estado
            if (actual is FormularioEstado.Error) {
                CajaError(mensaje = actual.mensaje)
                Spacer(modifier = Modifier.height(14.dp))
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                CampoTexto(
                    etiqueta = stringResource(Res.string.campo_correo),
                    valor = email,
                    alCambiar = { email = it },
                    ejemplo = stringResource(Res.string.campo_correo_exemplo),
                    conError = actual is FormularioEstado.Error,
                    teclado = KeyboardType.Email
                )
                CampoTexto(
                    etiqueta = stringResource(Res.string.campo_contrasinal),
                    valor = contrasena,
                    alCambiar = { contrasena = it },
                    esContrasena = true,
                    conError = actual is FormularioEstado.Error
                )
                // Recuperar contraseña
                Text(
                    text = stringResource(Res.string.login_esqueciches),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable { alOlvidarContraseña() }
                        .padding(vertical = 4.dp)
                )
                // Botón principal mientras se envía, círculo de carga y no se puede pulsar
                Button(
                    onClick = { viewModel.entrar(email, contrasena, enEscritorio = esEscritorio) },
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
                        Text(stringResource(Res.string.login_entrar))
                    }
                }

                // Invitado y registro: solo en Android
                if (!esEscritorio) {
                    SeparadorOu()

                    OutlinedButton(
                        onClick = alContinuarInvitado,
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(Res.string.login_invitado))
                    }

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.login_sen_conta) + " ",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(Res.string.login_crear_conta),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { alCrearConta() }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Marca + etiqueta + título + frase
 */
@Composable
fun CabeceraLogin(
    titulo: String = stringResource(Res.string.login_titulo),
    subtitulo: String = stringResource(Res.string.login_subtitulo)
) {
    Marca()
    Text(
        text = stringResource(Res.string.login_etiqueta).uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(top = 40.dp)
    )
    Text(
        text = titulo,
        style = MaterialTheme.typography.headlineLarge.copy(
            fontSize = 34.sp, lineHeight = 35.36.sp, letterSpacing = 0.sp
        ),
        modifier = Modifier.padding(top = 7.dp)
    )
    Text(
        text = subtitulo,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 10.dp)
    )
}

/**
 * Caja rojiza con el mensaje de error
 */
@Composable
fun CajaError(mensaje: String) {
    Text(
        text = mensaje,
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    )
}

/**
 * Línea — ou — línea.
 */
@Composable
private fun SeparadorOu() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            text = stringResource(Res.string.login_ou),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
    }
}