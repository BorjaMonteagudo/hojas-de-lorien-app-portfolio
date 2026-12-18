package com.borjamonteagudo.lorien.cliente.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.DatosRegistro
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
 * ViewModel del registro, comprueba los datos, crea la cuenta y deja la sesión iniciada.
 * Usa los mismos estados que el login (LoginEstado).
 */
class RegistroViewModel(private val repositorio: AuthRepositorio) : ViewModel() {

    private val _estado = MutableStateFlow<FormularioEstado>(FormularioEstado.Esperando)
    val estado: StateFlow<FormularioEstado> = _estado.asStateFlow()

    /**
     * Se llama al pulsar «Crear conta».
     */
    fun crearConta(
        nombre: String,
        apellidos: String,
        email: String,
        telefono: String,
        contrasena: String,
        repetirContrasena: String,
        mayorDe14: Boolean,
        aceptarPrivacidad: Boolean
    ) {
        viewModelScope.launch {
            //Comprobaciones antes de enviar
            val erro = when {
                nombre.isBlank() || apellidos.isBlank() || email.isBlank() -> Res.string.erro_rexistro_campos
                contrasena.length < 8 -> Res.string.erro_contrasinal_curto
                contrasena != repetirContrasena -> Res.string.erro_contrasinais_distintos
                !mayorDe14 || !aceptarPrivacidad -> Res.string.erro_casillas
                else -> null
            }

            if (erro != null) {
                _estado.value = FormularioEstado.Error(getString(erro))
            } else {
                //Todo bien, se envía al servidor
                _estado.value = FormularioEstado.Enviando
                _estado.value = try {
                    val datos = DatosRegistro(
                        nombre = nombre.trim(),
                        apellidos = apellidos.trim(),
                        email = email.trim().lowercase(),
                        telefono = telefono.trim().ifBlank { null },   // vacío → null (es opcional)
                        contrasena = contrasena,
                        mayorDe14 = mayorDe14,
                        aceptarPrivacidad = aceptarPrivacidad
                    )
                    // El registro devuelve el token: la sesión queda iniciada
                    Sesion.guardar(repositorio.registro(datos))
                    FormularioEstado.Correcto
                } catch (e: ClientRequestException) {
                    // 409 el correo ya existe
                    if (e.response.status == HttpStatusCode.Conflict) {
                        FormularioEstado.Error(getString(Res.string.erro_correo_existe))
                    } else {
                        FormularioEstado.Error(getString(Res.string.erro_rexistro_datos))
                    }
                } catch (e: Exception) {
                    println("Erro ao crear a conta: $e")
                    FormularioEstado.Error(getString(Res.string.erro_conexion))
                }
            }
        }
    }
}