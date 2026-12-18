package com.borjamonteagudo.lorien.cliente.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.ui.CampoTexto
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Pantalla de registro, al crear la cuenta, la sesión queda iniciada y se entra en la app.
 */
@Composable
fun RegistroPantalla(
    viewModel: RegistroViewModel,
    alEntrar: () -> Unit,     // la cuenta se creó bien
    alVolver: () -> Unit      // «‹ Volver» → al login
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Lo escrito en cada campo y las casillas (estado de la pantalla)
    var nombre by rememberSaveable { mutableStateOf("") }
    var apellidos by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }
    var repetir by rememberSaveable { mutableStateOf("") }
    var mayorDe14 by rememberSaveable { mutableStateOf(false) }
    var aceptarPrivacidad by rememberSaveable { mutableStateOf(false) }

    // Igual que en el login: si sale bien, entra una sola vez
    LaunchedEffect(estado) {
        if (estado is FormularioEstado.Correcto) alEntrar()
    }

    val enviando = estado is FormularioEstado.Enviando
    val actual = estado

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 14.dp, end = 14.dp, top = 18.dp, bottom = 30.dp)
    ) {
        // «‹ Volver», encima de la tarjeta, en blanco
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { alVolver() }
            ) {
                Icon(
                    painter = painterResource(Res.drawable.icono_flecha_izquierda),
                    contentDescription = null,   // el texto «Volver» ya lo dice
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(Res.string.detalle_volver),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // La tarjeta blanca
        Column(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 22.dp, vertical = 26.dp)
        ) {
            // Reutilizada del login, con otros textos
            CabeceraLogin(
                titulo = stringResource(Res.string.rexistro_titulo),
                subtitulo = stringResource(Res.string.rexistro_subtitulo)
            )

            Spacer(modifier = Modifier.height(26.dp))

            if (actual is FormularioEstado.Error) {
                CajaError(mensaje = actual.mensaje)
                Spacer(modifier = Modifier.height(14.dp))
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Nombre y apellidos en la misma fila, mitad y mitad
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CampoTexto(
                        etiqueta = stringResource(Res.string.campo_nome),
                        valor = nombre,
                        alCambiar = { nombre = it },
                        ejemplo = stringResource(Res.string.campo_nome_exemplo),
                        modifier = Modifier.weight(1f)
                    )
                    CampoTexto(
                        etiqueta = stringResource(Res.string.campo_apelidos),
                        valor = apellidos,
                        alCambiar = { apellidos = it },
                        ejemplo = stringResource(Res.string.campo_apelidos_exemplo),
                        modifier = Modifier.weight(1f)
                    )
                }
                CampoTexto(
                    etiqueta = stringResource(Res.string.campo_correo),
                    valor = email,
                    alCambiar = { email = it },
                    ejemplo = stringResource(Res.string.campo_correo_exemplo),
                    teclado = KeyboardType.Email
                )
                CampoTexto(
                    etiqueta = stringResource(Res.string.campo_telefono),
                    valor = telefono,
                    alCambiar = { telefono = it },
                    ejemplo = stringResource(Res.string.campo_telefono_exemplo),
                    teclado = KeyboardType.Phone
                )
                CampoTexto(
                    etiqueta = stringResource(Res.string.campo_contrasinal),
                    valor = contrasena,
                    alCambiar = { contrasena = it },
                    ejemplo = stringResource(Res.string.campo_contrasinal_exemplo),
                    esContrasena = true
                )
                CampoTexto(
                    etiqueta = stringResource(Res.string.campo_repetir_contrasinal),
                    valor = repetir,
                    alCambiar = { repetir = it },
                    ejemplo = stringResource(Res.string.campo_repetir_exemplo),
                    esContrasena = true
                )

                // Las dos casillas (función de abajo)
                Casilla(
                    texto = stringResource(Res.string.rexistro_maior_14),
                    marcada = mayorDe14,
                    alCambiar = { mayorDe14 = it }
                )
                Casilla(
                    texto = stringResource(Res.string.rexistro_privacidade),
                    marcada = aceptarPrivacidad,
                    alCambiar = { aceptarPrivacidad = it }
                )

                Button(
                    onClick = {
                        viewModel.crearConta(
                            nombre, apellidos, email, telefono,
                            contrasena, repetir, mayorDe14, aceptarPrivacidad
                        )
                    },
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
                        Text(stringResource(Res.string.login_crear_conta))
                    }
                }
            }
        }
    }
}

/**
 * Casilla + texto. Se puede pulsar en toda la fila, no solo en el cuadradito.
 */
@Composable
private fun Casilla(texto: String, marcada: Boolean, alCambiar: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { alCambiar(!marcada) }
    ) {
        Checkbox(
            checked = marcada,
            onCheckedChange = alCambiar,
            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}