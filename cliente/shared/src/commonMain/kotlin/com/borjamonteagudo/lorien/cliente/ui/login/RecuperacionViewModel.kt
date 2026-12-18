package com.borjamonteagudo.lorien.cliente.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.repositorio.AuthRepositorio
import io.ktor.client.plugins.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/** Los tres pasos de recuperacion */
enum class PasoRecuperacion { CORREO, CODIGO, CONTRASEÑA }

/**
 * Todo lo que necesita la pantalla de recuperar contraseña
 */
data class RecuperacionEstado(
    val paso: PasoRecuperacion = PasoRecuperacion.CORREO,
    val email: String = "",
    val codigo: String = "",              //Se guarda al verificarlo
    val enviando: Boolean = false,
    val error: String? = null,
    val codigoIncorrecto: Boolean = false, //Casillas en rojo
    val reenviado: Boolean = false,        //Aviso envio de nuevo código
    val terminado: Boolean = false         //Contraseña cambiada, volver al login
)

/**
 * Recuperar la contraseña viewModel
 */
class RecuperacionViewModel(private val authRepositorio: AuthRepositorio) : ViewModel() {
    private val _estado = MutableStateFlow(RecuperacionEstado())
    val estado: StateFlow<RecuperacionEstado> = _estado.asStateFlow()

    /** Paso 1: pide el código. El servidor responde igual exista o no el correo */
    fun enviarCodigo(email: String) {
        val limpio = email.trim().lowercase()
        if (limpio.isEmpty() || !limpio.contains("@")) {
            viewModelScope.launch {
                _estado.value = _estado.value.copy(error = getString(Res.string.erro_recuperar_correo))
            }
            return
        }
        viewModelScope.launch {
            _estado.value = _estado.value.copy(enviando = true, error = null)
            _estado.value = try {
                authRepositorio.solicitarCodigo(limpio)
                _estado.value.copy(enviando = false, email = limpio, paso = PasoRecuperacion.CODIGO)
            } catch (e: Exception) {
                println("Erro ao pedir o código: $e")
                _estado.value.copy(enviando = false, error = getString(Res.string.erro_conexion))
            }
        }
    }

    /** "Reenviar código" el servidor anula el anterior y manda otro */
    fun reenviarCodigo() {
        viewModelScope.launch {
            try {
                authRepositorio.solicitarCodigo(_estado.value.email)
                _estado.value = _estado.value.copy(error = null, codigoIncorrecto = false, reenviado = true)
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(error = getString(Res.string.erro_conexion))
            }
        }
    }

    /** Paso 2: comprueba el código */
    fun verificar(codigo: String) {
        if (codigo.length != 6) {
            viewModelScope.launch {
                _estado.value = _estado.value.copy(error = getString(Res.string.erro_recuperar_seis))
            }
            return
        }
        viewModelScope.launch {
            _estado.value = _estado.value.copy(enviando = true, error = null, codigoIncorrecto = false)
            _estado.value = try {
                val resultado = authRepositorio.verificarCodigo(_estado.value.email, codigo)
                when {
                    resultado.valido ->
                        _estado.value.copy(enviando = false, codigo = codigo, paso = PasoRecuperacion.CONTRASEÑA)

                    resultado.intentosRestantes == 1 ->
                        _estado.value.copy(
                            enviando = false, codigoIncorrecto = true,
                            error = getString(Res.string.erro_recuperar_codigo_un)
                        )

                    resultado.intentosRestantes > 1 ->
                        _estado.value.copy(
                            enviando = false, codigoIncorrecto = true,
                            error = getString(Res.string.erro_recuperar_codigo, resultado.intentosRestantes)
                        )

                    else ->   //0: caducado, usado o sin intentos
                        _estado.value.copy(
                            enviando = false, codigoIncorrecto = true,
                            error = getString(Res.string.erro_recuperar_sen_intentos)
                        )
                }
            } catch (e: Exception) {
                println("Erro ao verificar: $e")
                _estado.value.copy(enviando = false, error = getString(Res.string.erro_conexion))
            }
        }
    }

    /** Paso 3: cambia la contraseña */
    fun cambiar(nueva: String, repetir: String) {
        val erro = when {
            nueva.length < 8 -> Res.string.erro_contrasinal_curto       //Ya existen (registro)
            nueva != repetir -> Res.string.erro_contrasinais_distintos
            else -> null
        }
        viewModelScope.launch {
            if (erro != null) {
                _estado.value = _estado.value.copy(error = getString(erro))
                return@launch
            }
            _estado.value = _estado.value.copy(enviando = true, error = null)
            _estado.value = try {
                authRepositorio.cambiarContrasena(_estado.value.email, _estado.value.codigo, nueva)
                _estado.value.copy(enviando = false, terminado = true)
            } catch (e: ClientRequestException) {
                //400: caducó entre el paso 2 y el 3
                _estado.value.copy(enviando = false, error = getString(Res.string.erro_recuperar_sen_intentos))
            } catch (e: Exception) {
                _estado.value.copy(enviando = false, error = getString(Res.string.erro_conexion))
            }
        }
    }

    /** "Volver": un paso atrás. Devuelve false si ya está en el primero (la pantalla vuelve al login) */
    fun volver(): Boolean {
        val anterior = when (_estado.value.paso) {
            PasoRecuperacion.CORREO -> return false
            PasoRecuperacion.CODIGO -> PasoRecuperacion.CORREO
            PasoRecuperacion.CONTRASEÑA -> PasoRecuperacion.CODIGO
        }
        _estado.value = _estado.value.copy(paso = anterior, error = null, codigoIncorrecto = false)
        return true
    }

    fun reenviadoVisto() {
        _estado.value = _estado.value.copy(reenviado = false)
    }

    /** Vuelve al estado inicial */
    fun reiniciar() {
        _estado.value = RecuperacionEstado()
    }
}