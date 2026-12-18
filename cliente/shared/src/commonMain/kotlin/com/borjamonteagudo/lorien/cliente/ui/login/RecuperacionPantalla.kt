package com.borjamonteagudo.lorien.cliente.ui.login

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.ui.CampoTexto
import org.jetbrains.compose.resources.stringResource

/**
 * Recuperación de contraseña
 */
@Composable
fun RecuperacionPantalla(viewModel: RecuperacionViewModel, alVolver: () -> Unit) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val avisos = remember { SnackbarHostState() }
    val textoReenviado = stringResource(Res.string.recuperar_reenviado)
    val textoFeito = stringResource(Res.string.recuperar_feito)

    // Lo que se escribe (cada paso el suyo)
    var email by rememberSaveable { mutableStateOf("") }
    var codigo by rememberSaveable { mutableStateOf("") }
    var nueva by rememberSaveable { mutableStateOf("") }
    var repetir by rememberSaveable { mutableStateOf("") }

    //Envia un nuevo código
    LaunchedEffect(estado.reenviado) {
        if (estado.reenviado) {
            viewModel.reenviadoVisto()
            codigo = ""
            avisos.showSnackbar(textoReenviado)
        }
    }
    // Contraseña cambiada, aviso y vuelta al login
    LaunchedEffect(estado.terminado) {
        if (estado.terminado) {
            avisos.showSnackbar(textoFeito, duration = SnackbarDuration.Short)
            viewModel.reiniciar()
            alVolver()
        }
    }

    //Vuelta
    val volver = {
        if (!viewModel.volver()) {
            viewModel.reiniciar()
            alVolver()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primary)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 30.dp)
        ) {
            Text(
                text = "‹  " + stringResource(Res.string.global_volver),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .clickable { volver() }
                    .padding(vertical = 12.dp)
            )
            Column(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 22.dp, vertical = 26.dp)
            ) {
                when (estado.paso) {
                    PasoRecuperacion.CORREO -> CabeceraLogin(
                        titulo = stringResource(Res.string.recuperar_titulo_correo),
                        subtitulo = stringResource(Res.string.recuperar_texto_correo)
                    )

                    PasoRecuperacion.CODIGO -> CabeceraLogin(
                        titulo = stringResource(Res.string.recuperar_titulo_codigo),
                        subtitulo = stringResource(Res.string.recuperar_texto_codigo)
                    )

                    PasoRecuperacion.CONTRASEÑA -> CabeceraLogin(
                        titulo = stringResource(Res.string.recuperar_titulo_contrasinal),
                        subtitulo = ""
                    )
                }

                Spacer(Modifier.height(22.dp))

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when (estado.paso) {
                        //1.Correo
                        PasoRecuperacion.CORREO -> {
                            CampoTexto(
                                etiqueta = stringResource(Res.string.campo_correo),
                                valor = email,
                                alCambiar = { email = it },
                                ejemplo = stringResource(Res.string.campo_correo_exemplo),
                                conError = estado.error != null,
                                teclado = KeyboardType.Email
                            )
                            estado.error?.let { CajaError(it) }
                            BotonRecuperacion(stringResource(Res.string.recuperar_enviar), estado.enviando) {
                                viewModel.enviarCodigo(email)
                            }
                        }

                        // 2.Codigo
                        PasoRecuperacion.CODIGO -> {
                            CampoCodigo(
                                codigo = codigo,
                                alCambiar = { codigo = it },
                                conError = estado.codigoIncorrecto
                            )
                            if (estado.error != null) {
                                Text(
                                    text = estado.error!!,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Text(
                                    text = stringResource(Res.string.recuperar_caduca),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            BotonRecuperacion(stringResource(Res.string.recuperar_verificar), estado.enviando) {
                                viewModel.verificar(codigo)
                            }
                            TextButton(
                                onClick = { viewModel.reenviarCodigo() },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    stringResource(Res.string.recuperar_reenviar),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        //3.Contraseña nueva
                        PasoRecuperacion.CONTRASEÑA -> {
                            CampoTexto(
                                etiqueta = stringResource(Res.string.recuperar_novo),
                                valor = nueva,
                                alCambiar = { nueva = it },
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
                            estado.error?.let { CajaError(it) }
                            BotonRecuperacion(stringResource(Res.string.recuperar_cambiar), estado.enviando) {
                                viewModel.cambiar(nueva, repetir)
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
 * Botón principal con círculo de carga mientras se envía (como el del login)
 */
@Composable
private fun BotonRecuperacion(texto: String, enviando: Boolean, alPulsar: () -> Unit) {
    Button(
        onClick = alPulsar,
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
            Text(texto)
        }
    }
}

/**
 * Las 6 casillas del código. Por debajo es un solo campo de texto invisible
 * lo que se escribe se reparte en las casillas (una cifra en cada una)
 */
@Composable
private fun CampoCodigo(codigo: String, alCambiar: (String) -> Unit, conError: Boolean) {
    BasicTextField(
        value = codigo,
        onValueChange = { nuevo -> alCambiar(nuevo.filter { it.isDigit() }.take(6)) },   //Solo cifras, máximo 6
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),     //Teclado de números
        decorationBox = {
            // En lugar del campo normal, se dibujan 6 cajas
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(6) { posicion ->
                    val cifra = codigo.getOrNull(posicion)?.toString() ?: ""
                    val activa = posicion == codigo.length                     //Donde va la siguiente cifra
                    val color = when {
                        conError -> MaterialTheme.colorScheme.error
                        activa -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.85f)
                            .border(if (conError || activa) 2.dp else 1.dp, color, RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = cifra,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    )
}