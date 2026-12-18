package com.borjamonteagudo.lorien.cliente.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_valorar
import cliente.shared.generated.resources.erro_valorar_estrelas
import com.borjamonteagudo.lorien.cliente.modelo.DatosValoracion
import com.borjamonteagudo.lorien.cliente.repositorio.InscripcionRepositorio
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * ViewModel de la pantalla "Valorar evento", comprueba las estrellas y envía la valoración
 */
class ValorarViewModel(
    private val eventoId: Long,
    private val inscripcionRepositorio: InscripcionRepositorio
) : ViewModel() {

    //Como va el envio
    private val _estado = MutableStateFlow<FormularioEstado>(FormularioEstado.Esperando)
    val estado: StateFlow<FormularioEstado> = _estado.asStateFlow()

    /**
     * Comprueba y envía la valoración
     */
    fun enviar(puntuacion: Int, comentario: String) {
        viewModelScope.launch {
            //Sin estrellas no se puede enviar
            if (puntuacion !in 1..5) {
                _estado.value = FormularioEstado.Error(getString(Res.string.erro_valorar_estrelas))
                return@launch
            }
            _estado.value = FormularioEstado.Enviando
            _estado.value = try {
                inscripcionRepositorio.valorar(
                    eventoId,
                    DatosValoracion(puntuacion, comentario.trim().ifBlank { null })
                )
                FormularioEstado.Correcto
            } catch (e: Exception) {
                println("Erro ao valorar: $e")
                FormularioEstado.Error(getString(Res.string.erro_valorar))
            }
        }
    }
}