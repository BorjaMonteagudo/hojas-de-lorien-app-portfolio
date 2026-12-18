package com.borjamonteagudo.lorien.cliente.ui.eventos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_cargar_eventos
import com.borjamonteagudo.lorien.cliente.repositorio.EventoRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * ViewModel de la pantalla de eventos: guarda estado y pide eventos al repositorio
 */
class EventosViewModel(private val repositorio: EventoRepositorio) : ViewModel() {

    // Estado que solo el viewModel puede cambiar
    private val _estado = MutableStateFlow<EventosEstado>(EventosEstado.Cargando)

    // Estado solo de lectura: es el que observa la pantalla
    val estado: StateFlow<EventosEstado> = _estado.asStateFlow()

    /**
     * Pide los siguientes eventos
     */
    fun cargar() {
        _estado.value = EventosEstado.Cargando
        viewModelScope.launch {
            _estado.value = try {
                EventosEstado.Datos(repositorio.listarProximos())
            } catch (e: Exception) {

                println("Error ao cargar os eventos: $e")
                // Mensaje al usuario
                EventosEstado.Error(getString(Res.string.erro_cargar_eventos))
            }
        }
    }
}