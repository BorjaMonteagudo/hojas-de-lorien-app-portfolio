package com.borjamonteagudo.lorien.cliente.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.DatosLogin
import com.borjamonteagudo.lorien.cliente.modelo.Rol
import com.borjamonteagudo.lorien.cliente.repositorio.AuthRepositorio
import com.borjamonteagudo.lorien.cliente.sesion.Sesion
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import io.ktor.client.plugins.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class LoginVIewModel(private val repositorio: AuthRepositorio) : ViewModel() {

    private val _estado = MutableStateFlow<FormularioEstado>(FormularioEstado.Esperando)
    val estado: StateFlow<FormularioEstado> = _estado.asStateFlow()

    /**
     * Se llama al pulsar "Iniciar sesión"
     * - true en escritorio (solo la librería)
     * - false en el móvil (solo clientes)
     */
    fun entrar(email: String, contrasena: String, enEscritorio: Boolean) {
        viewModelScope.launch {
            if (email.isBlank() || contrasena.isBlank()) {
                // Comprobación rápida: no molestamos al servidor si falta algo
                _estado.value = FormularioEstado.Error(getString(Res.string.erro_campos_baleiros))
            } else {
                _estado.value = FormularioEstado.Enviando
                _estado.value = try {
                    val token = repositorio.login(DatosLogin(email.trim().lowercase(), contrasena))
                    //Escritorio solo la librera, móvil solo lectoras
                    val rolCorrecto = if (enEscritorio) token.usuario.rol == Rol.LIBRERA
                    else token.usuario.rol == Rol.LECTOR
                    if (!rolCorrecto) {
                        //Datos correctos pero no es su app, no se guarda la sesión
                        FormularioEstado.Error(
                            getString(if (enEscritorio) Res.string.erro_so_librera else Res.string.erro_so_lectoras)
                        )
                    } else {
                        Sesion.guardar(token)
                        FormularioEstado.Correcto
                    }
                } catch (e: ClientRequestException) {
                    // Error 4xx: el servidor dice que el correo o la contraseña no valen
                    FormularioEstado.Error(getString(Res.string.erro_login))
                } catch (e: Exception) {
                    // Cualquier otra cosa: servidor apagado, sin red...
                    println("Erro ao iniciar sesión: $e")
                    FormularioEstado.Error(getString(Res.string.erro_conexion))
                }
            }
        }
    }

    //Deja el formulario como al principio y al cerrar sesion vuelve al login
    fun reiniciar() {
        _estado.value = FormularioEstado.Esperando
    }
}


