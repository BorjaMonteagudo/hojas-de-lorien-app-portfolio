package com.borjamonteagudo.lorien.cliente.ui.novedades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_cargar_novidade
import com.borjamonteagudo.lorien.cliente.repositorio.NovedadRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * Carga una novedad para la pantalla de detalle
 */
class NovedadViewModel(
    private val novedadId: Long,
    private val novedadRepositorio: NovedadRepositorio
) : ViewModel() {
    private val _estado = MutableStateFlow<NovedadEstado>(NovedadEstado.Cargando)
    val estado: StateFlow<NovedadEstado> = _estado.asStateFlow()

    fun cargar() {
        _estado.value = NovedadEstado.Cargando
        viewModelScope.launch {
            _estado.value = try {
                NovedadEstado.Datos(novedadRepositorio.obtenerPorId(novedadId))
            } catch (e: Exception) {
                println("Erro: $e")
                NovedadEstado.Error(getString(Res.string.erro_cargar_novidade))
            }
        }
    }
}