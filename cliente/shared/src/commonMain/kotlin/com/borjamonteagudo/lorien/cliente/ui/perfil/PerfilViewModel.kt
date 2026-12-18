package com.borjamonteagudo.lorien.cliente.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_eliminar_conta
import com.borjamonteagudo.lorien.cliente.repositorio.AuthRepositorio
import com.borjamonteagudo.lorien.cliente.sesion.Sesion
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * Acciones del Perfil
 */
class PerfilViewModel(private val authRepositorio: AuthRepositorio) : ViewModel() {
    private val _accion = MutableStateFlow<FormularioEstado>(FormularioEstado.Esperando)
    val accion: StateFlow<FormularioEstado> = _accion.asStateFlow()

    /**
     * Borra la cuenta en el servidor y cierra la sesión en el dispositivo
     */
    fun eliminarCuenta() {
        viewModelScope.launch {
            _accion.value = FormularioEstado.Enviando
            _accion.value = try {
                authRepositorio.eliminarCuenta()
                Sesion.cerrar()   //La persona pasa a invitada
                FormularioEstado.Correcto
            } catch (e: Exception) {
                println("Erro ao eliminar a conta: $e")
                FormularioEstado.Error(getString(Res.string.erro_eliminar_conta))
            }
        }
    }

    /** La pantalla ya enseñó el aviso */
    fun accionVista() {
        _accion.value = FormularioEstado.Esperando
    }
}