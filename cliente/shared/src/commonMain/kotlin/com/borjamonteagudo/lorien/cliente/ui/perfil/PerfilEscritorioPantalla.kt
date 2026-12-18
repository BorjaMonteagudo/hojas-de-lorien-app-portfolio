package com.borjamonteagudo.lorien.cliente.ui.perfil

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.Rol
import com.borjamonteagudo.lorien.cliente.modelo.Usuario
import com.borjamonteagudo.lorien.cliente.sesion.Sesion
import com.borjamonteagudo.lorien.cliente.ui.CampoTexto
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import com.borjamonteagudo.lorien.cliente.ui.login.CajaError
import com.borjamonteagudo.lorien.cliente.ui.tema.Contenedor
import com.borjamonteagudo.lorien.cliente.ui.tema.OroClaro
import com.borjamonteagudo.lorien.cliente.ui.tema.PrimarioOscuro
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Perfil (escritorio)
 */
@Composable
fun PerfilEscritorioPantalla(viewModel: EditarPerfilViewModel) {
    val usuario by Sesion.usuario.collectAsStateWithLifecycle()
    val accion by viewModel.estado.collectAsStateWithLifecycle()
    val actual = usuario ?: return   //En escritorio siempre hay sesión, pero por si acaso

    var nombre by rememberSaveable { mutableStateOf(actual.nombre) }
    var apellidos by rememberSaveable { mutableStateOf(actual.apellidos) }
    var email by rememberSaveable { mutableStateOf(actual.email) }
    var telefono by rememberSaveable { mutableStateOf(actual.telefono ?: "") }
    var contrasenaActual by rememberSaveable { mutableStateOf("") }
    var nueva by rememberSaveable { mutableStateOf("") }
    var repetir by rememberSaveable { mutableStateOf("") }

    val avisos = remember { SnackbarHostState() }
    val textoGardado = stringResource(Res.string.perfil_gardado)

    //Guardado bien, avisa y se vacían las contraseñas
    //Escucha el estado del ViewModel desde un solo efecto que no se reinicia.
    //Así se puede marcar como visto al momento sin cancelar el aviso
    LaunchedEffect(Unit) {
        viewModel.estado.collect { estado ->
            if (estado is FormularioEstado.Correcto) {
                contrasenaActual = ""
                nueva = ""
                repetir = ""
                viewModel.accionVista()            //Visto al momento, si sale y vuelve, no se repite el snackbar
                avisos.showSnackbar(textoGardado)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

            // =============== CABECERA ======================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 40.dp, vertical = 28.dp)
            ) {
                Text(
                    text = stringResource(Res.string.perfil_escritorio_etiqueta),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    ),
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = stringResource(Res.string.nav_perfil),
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Text(
                    text = stringResource(Res.string.perfil_escritorio_subtitulo),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // ============ CONTENIDO ========================
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.Top,
                modifier = Modifier.padding(horizontal = 40.dp, vertical = 24.dp)
            ) {
                TarjetaDatos(actual)

                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(24.dp)
                ) {
                    TituloSeccion(stringResource(Res.string.perfil_editar))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(Modifier.weight(1f)) {
                            CampoTexto(
                                etiqueta = stringResource(Res.string.editar_nome),
                                valor = nombre,
                                alCambiar = { nombre = it })
                        }
                        Box(Modifier.weight(1f)) {
                            CampoTexto(
                                etiqueta = stringResource(Res.string.editar_apelidos),
                                valor = apellidos,
                                alCambiar = { apellidos = it })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(Modifier.weight(1f)) {
                            CampoTexto(
                                etiqueta = stringResource(Res.string.editar_correo), valor = email,
                                alCambiar = { email = it }, teclado = KeyboardType.Email
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            CampoTexto(
                                etiqueta = stringResource(Res.string.editar_telefono), valor = telefono,
                                alCambiar = { telefono = it }, teclado = KeyboardType.Phone
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    TituloSeccion(stringResource(Res.string.editar_cambiar_contrasinal))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(Modifier.weight(1f)) {
                            CampoTexto(
                                etiqueta = stringResource(Res.string.editar_contrasinal_actual),
                                valor = contrasenaActual,
                                alCambiar = { contrasenaActual = it },
                                esContrasena = true
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            CampoTexto(
                                etiqueta = stringResource(Res.string.editar_contrasinal_nova), valor = nueva,
                                alCambiar = { nueva = it }, esContrasena = true
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            CampoTexto(
                                etiqueta = stringResource(Res.string.editar_repetir_curto), valor = repetir,
                                alCambiar = { repetir = it }, esContrasena = true
                            )
                        }
                    }

                    val estadoActual = accion
                    if (estadoActual is FormularioEstado.Error) {
                        CajaError(estadoActual.mensaje)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Botones accion
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { Sesion.cerrar() },   //App ve usuario == null y muestra el login
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.icono_pechar_sesion),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(Res.string.perfil_pechar_sesion))
                        }
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = {
                                viewModel.guardar(nombre, apellidos, email, telefono, contrasenaActual, nueva, repetir)
                            },
                            enabled = accion !is FormularioEstado.Enviando,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(stringResource(Res.string.editar_gardar))
                        }
                    }
                }
            }
        }

        SnackbarHost(hostState = avisos, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/**
 * Tarjeta de iniciales
 */
@Composable
private fun TarjetaDatos(usuario: Usuario) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(230.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 24.dp, horizontal = 16.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(68.dp).clip(CircleShape).background(Contenedor)
        ) {
            Text(
                text = (usuario.nombre.take(1) + usuario.apellidos.take(1)).uppercase(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = PrimarioOscuro
            )
        }
        Text(
            text = "${usuario.nombre} ${usuario.apellidos}",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 14.dp)
        )
        Text(
            text = usuario.email,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
        //Pastilla con el rol
        Text(
            text = stringResource(
                if (usuario.rol == Rol.LIBRERA) Res.string.perfil_rol_librera else Res.string.perfil_rol_lectora
            ),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
            color = PrimarioOscuro,
            modifier = Modifier
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(OroClaro)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/**
 * Título de cada bloque del formulario
 */
@Composable
private fun TituloSeccion(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface
    )
}