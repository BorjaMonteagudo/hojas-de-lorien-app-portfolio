package com.borjamonteagudo.lorien.cliente.ui.estadisticas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_cargar_estatisticas
import com.borjamonteagudo.lorien.cliente.repositorio.EstadisticasRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * Carga las estadísticas de la librera
 */
class EstadisticasViewModel(
    private val repositorio: EstadisticasRepositorio
) : ViewModel() {
    private val _estado = MutableStateFlow<EstadisticasEstado>(EstadisticasEstado.Cargando)
    val estado: StateFlow<EstadisticasEstado> = _estado.asStateFlow()

    fun cargar() {
        _estado.value = EstadisticasEstado.Cargando
        viewModelScope.launch {
            _estado.value = try {
                EstadisticasEstado.Datos(repositorio.obtener())
            } catch (e: Exception) {
                println("Erro: $e")
                EstadisticasEstado.Error(getString(Res.string.erro_cargar_estatisticas))
            }
        }
    }
}