package com.borjamonteagudo.lorien.cliente.ui.valoraciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_cargar_valoracions
import com.borjamonteagudo.lorien.cliente.repositorio.InscripcionRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * ViewModel de las valoraciones de un evento, solo las carga
 */
class ValoracionesViewModel(
    private val eventoId: Long,
    private val repositorio: InscripcionRepositorio
) : ViewModel() {

    private val _estado = MutableStateFlow<ValoracionesEstado>(ValoracionesEstado.Cargando)
    val estado: StateFlow<ValoracionesEstado> = _estado.asStateFlow()

    fun cargar() {
        _estado.value = ValoracionesEstado.Cargando
        viewModelScope.launch {
            _estado.value = try {
                ValoracionesEstado.Datos(repositorio.listarValoraciones(eventoId))
            } catch (e: Exception) {
                println("Erro ao cargar as valoracións: $e")
                ValoracionesEstado.Error(getString(Res.string.erro_cargar_valoracions))
            }
        }
    }
}