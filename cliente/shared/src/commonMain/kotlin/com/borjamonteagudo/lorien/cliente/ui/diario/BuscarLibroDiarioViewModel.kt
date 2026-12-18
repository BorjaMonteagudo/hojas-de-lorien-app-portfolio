package com.borjamonteagudo.lorien.cliente.ui.diario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_buscar_libros
import com.borjamonteagudo.lorien.cliente.repositorio.LibroRepositorio
import com.borjamonteagudo.lorien.cliente.ui.BusquedaEstado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * Buscar en Google Books el libro de la lectura nueva
 */
class BuscarLibroDiarioViewModel(private val libroRepositorio: LibroRepositorio) : ViewModel() {
    private val _busqueda = MutableStateFlow<BusquedaEstado>(BusquedaEstado.Inicio)
    val busqueda: StateFlow<BusquedaEstado> = _busqueda.asStateFlow()

    fun buscar(texto: String) {
        if (texto.isBlank()) return
        viewModelScope.launch {
            _busqueda.value = BusquedaEstado.Buscando
            _busqueda.value = try {
                BusquedaEstado.Resultados(libroRepositorio.buscarEnGoogle(texto.trim()))
            } catch (e: Exception) {
                println("Erro ao buscar: $e")
                BusquedaEstado.Error(getString(Res.string.erro_buscar_libros))
            }
        }
    }
}