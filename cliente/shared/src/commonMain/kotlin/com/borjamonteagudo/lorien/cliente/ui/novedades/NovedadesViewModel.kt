package com.borjamonteagudo.lorien.cliente.ui.novedades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_cargar_novidades
import com.borjamonteagudo.lorien.cliente.repositorio.NovedadRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * Carga la lista de novedades para el móvil
 */
class NovedadesViewModel(
    private val novedadRepositorio: NovedadRepositorio
) : ViewModel() {
    private val _estado = MutableStateFlow<NovedadesEstado>(NovedadesEstado.Cargando)
    val estado: StateFlow<NovedadesEstado> = _estado.asStateFlow()

    fun cargar() {
        _estado.value = NovedadesEstado.Cargando
        viewModelScope.launch {
            _estado.value = try {
                NovedadesEstado.Datos(novedadRepositorio.listar())
            } catch (e: Exception) {
                println("Erro: $e")
                NovedadesEstado.Error(getString(Res.string.erro_cargar_novidades))
            }
        }
    }
}