package com.borjamonteagudo.lorien.cliente.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.DatosPerfil
import com.borjamonteagudo.lorien.cliente.repositorio.AuthRepositorio
import com.borjamonteagudo.lorien.cliente.sesion.Sesion
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import io.ktor.client.plugins.*
import io.ktor.http.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * Formulario de editar perfil, comprueba en el cliente, envía y actualiza la sesión
 */
class EditarPerfilViewModel(private val authRepositorio: AuthRepositorio) : ViewModel() {
    private val _estado = MutableStateFlow<FormularioEstado>(FormularioEstado.Esperando)
    val estado: StateFlow<FormularioEstado> = _estado.asStateFlow()

    /**
     * Guarda los datos. Si «nueva» está vacía, la contraseña no se cambia
     */
    fun guardar(
        nombre: String, apellidos: String, email: String, telefono: String,
        actual: String, nueva: String, repetir: String
    ) {
        viewModelScope.launch {
            //Comprobar en el cliente
            val erro = when {
                nombre.isBlank() || apellidos.isBlank() || email.isBlank() -> Res.string.erro_perfil_obrigatorios
                nueva.isNotEmpty() && actual.isEmpty() -> Res.string.erro_perfil_actual_baleiro
                nueva.isNotEmpty() && nueva.length < 8 -> Res.string.erro_perfil_curto
                nueva != repetir -> Res.string.erro_perfil_non_coinciden
                else -> null
            }
            if (erro != null) {
                _estado.value = FormularioEstado.Error(getString(erro))
                return@launch
            }

            //Enviar
            _estado.value = FormularioEstado.Enviando
            _estado.value = try {
                val usuario = authRepositorio.modificarPerfil(
                    DatosPerfil(
                        nombre = nombre.trim(),
                        apellidos = apellidos.trim(),
                        email = email.trim(),
                        telefono = telefono.trim().ifBlank { null },
                        contrasenaActual = actual.ifEmpty { null },
                        contrasenaNueva = nueva.ifEmpty { null }
                    )
                )
                //La sesión guarda los datos nuevos
                Sesion.actualizarUsuario(usuario)
                FormularioEstado.Correcto
            } catch (e: ClientRequestException) {
                val texto = when (e.response.status) {
                    HttpStatusCode.Conflict -> Res.string.erro_perfil_correo
                    HttpStatusCode.BadRequest -> Res.string.erro_perfil_datos
                    else -> Res.string.erro_conexion
                }
                FormularioEstado.Error(getString(texto))
            } catch (e: Exception) {
                println("Erro ao gardar o perfil: $e")
                FormularioEstado.Error(getString(Res.string.erro_conexion))
            }
        }
    }

    /**
     * La pantalla ya enseñó el resultado, vuelve a Esperando
     */
    fun accionVista() {
        _estado.value = FormularioEstado.Esperando
    }
}