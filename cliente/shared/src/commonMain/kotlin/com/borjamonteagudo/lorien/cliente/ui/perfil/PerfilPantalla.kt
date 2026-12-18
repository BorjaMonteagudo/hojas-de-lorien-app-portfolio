package com.borjamonteagudo.lorien.cliente.ui.perfil

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.Rol
import com.borjamonteagudo.lorien.cliente.modelo.Usuario
import com.borjamonteagudo.lorien.cliente.sesion.Sesion
import com.borjamonteagudo.lorien.cliente.ui.DialogoConfirmacion
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import com.borjamonteagudo.lorien.cliente.ui.IntroPantalla
import com.borjamonteagudo.lorien.cliente.ui.tema.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Perfil
 */
@Composable
fun PerfilPantalla(
    viewModel: PerfilViewModel,
    alIniciarSesion: () -> Unit,   // invitado: abrir el login (lo decide App)
    alCrearCuenta: () -> Unit,       // invitado: abrir el registro (lo decide App)
    alSobreLibreria: () -> Unit,
    alEditarPerfil: () -> Unit,
    alDiario: () -> Unit,
    alDeseos: () -> Unit
) {
    // Observa la sesión, si cierra sesión, la pantalla cambia sola a invitado , misma pantalla Perfil
    val usuario by Sesion.usuario.collectAsStateWithLifecycle()
    val actual = usuario

    //Aviso si falla eliminar la cuenta
    val accion by viewModel.accion.collectAsStateWithLifecycle()
    val avisos = remember { SnackbarHostState() }
    LaunchedEffect(accion) {
        val actualAccion = accion
        if (actualAccion is FormularioEstado.Error) {
            avisos.showSnackbar(actualAccion.mensaje)
            viewModel.accionVista()
        }
    }
    //¿Está abierto el diálogo de eliminar cuenta?
    var mostrarEliminar by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // Misma cabecera que Eventos
            IntroPantalla(
                etiqueta = stringResource(Res.string.perfil_etiqueta),
                titulo = stringResource(Res.string.nav_perfil),
                subtitulo = ""
            )

            if (actual == null) {
                //==================== INVITADO ============================
                // Caja con el saludo
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.secondary)
                        .padding(18.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.perfil_ola),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                    Text(
                        text = stringResource(Res.string.perfil_invitado_texto),
                        color = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                // Invitado
                Button(
                    onClick = alIniciarSesion,
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(stringResource(Res.string.login_entrar))
                }
                OutlinedButton(
                    onClick = alCrearCuenta,
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(stringResource(Res.string.login_crear_conta))
                }
                TarjetaMenu {
                    FilaMenu(
                        Res.drawable.icono_info,
                        stringResource(Res.string.sobre_titulo),
                        alPulsar = alSobreLibreria
                    )
                }
            } else {
                //=============== CON SESION ===========================================
                TarjetaUsuario(actual)
                TarjetaMenu {
                    FilaMenu(Res.drawable.icono_diario, stringResource(Res.string.perfil_diario), alPulsar = alDiario)
                    LineaMenu()
                    FilaMenu(Res.drawable.icono_desexos, stringResource(Res.string.perfil_desexos), alPulsar = alDeseos)
                    LineaMenu()
                    FilaMenu(
                        Res.drawable.icono_editar,
                        stringResource(Res.string.perfil_editar),
                        alPulsar = alEditarPerfil
                    )
                    LineaMenu()
                    FilaMenu(
                        Res.drawable.icono_info,
                        stringResource(Res.string.sobre_titulo),
                        alPulsar = alSobreLibreria
                    )
                }
                TarjetaMenu {
                    FilaMenu(
                        Res.drawable.icono_pechar_sesion,
                        stringResource(Res.string.perfil_pechar_sesion),
                        conFlecha = false,
                        alPulsar = {
                            Sesion.cerrar()     //Borra el token y el usuario
                            alIniciarSesion()   //y App muestra el login
                        }
                    )
                    //La librera no puede eliminar su cuenta
                    if (actual.rol == Rol.LECTOR) {
                        LineaMenu()
                        FilaMenu(
                            Res.drawable.icono_papelera,
                            stringResource(Res.string.perfil_eliminar_conta),
                            rojo = true,
                            alPulsar = { mostrarEliminar = true }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        if (mostrarEliminar) {
            DialogoConfirmacion(
                icono = Res.drawable.icono_papelera,
                titulo = stringResource(Res.string.perfil_eliminar_titulo),
                pregunta = stringResource(Res.string.perfil_eliminar_pregunta),
                aviso = stringResource(Res.string.perfil_eliminar_aviso),
                textoConfirmar = stringResource(Res.string.xestion_eliminar_confirmar),
                alConfirmar = {
                    viewModel.eliminarCuenta()
                    mostrarEliminar = false
                },
                alVolver = { mostrarEliminar = false }
            )
        }
        SnackbarHost(hostState = avisos, modifier = Modifier.align(Alignment.BottomCenter))
    }
}


/**
 * Tarjeta verde con las iniciales en un círculo dorado, el nombre y el correo
 */
@Composable
private fun TarjetaUsuario(usuario: Usuario) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(18.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp).clip(CircleShape).background(OroClaro)
        ) {
            Text(
                text = (usuario.nombre.take(1) + usuario.apellidos.take(1)).uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = PrimarioOscuro
            )
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = "${usuario.nombre} ${usuario.apellidos}",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                color = Color.White
            )
            Text(
                text = usuario.email,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

/**
 * Tarjeta que agrupa filas del menú del perfil
 */
@Composable
private fun TarjetaMenu(contenido: @Composable () -> Unit) {
    val forma = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        contenido()
    }
}

/**
 * Raya fina entre filas del menú
 */
@Composable
private fun LineaMenu() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

/**
 * Cada fila del menú de perfil pantalla
 */
@Composable
private fun FilaMenu(
    icono: DrawableResource, texto: String, rojo: Boolean = false,
    conFlecha: Boolean = true, alPulsar: () -> Unit
) {
    val colorTexto = if (rojo) Error else MaterialTheme.colorScheme.onSurface
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { alPulsar() }
            .padding(horizontal = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp))
                .background(if (rojo) ErrorFondo else Contenedor)
        ) {
            Icon(
                painter = painterResource(icono),
                contentDescription = null,
                tint = if (rojo) Error else PrimarioOscuro,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = colorTexto,
            modifier = Modifier.weight(1f)
        )
        if (conFlecha) {
            Icon(
                painter = painterResource(Res.drawable.icono_flecha),
                contentDescription = null,
                tint = if (rojo) Error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}