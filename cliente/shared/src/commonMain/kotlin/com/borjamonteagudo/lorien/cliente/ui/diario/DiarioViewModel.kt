package com.borjamonteagudo.lorien.cliente.ui.diario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_cargar_diario
import cliente.shared.generated.resources.erro_eliminar_lectura
import com.borjamonteagudo.lorien.cliente.modelo.LecturaDiario
import com.borjamonteagudo.lorien.cliente.repositorio.DiarioRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * Estados del diario
 */
sealed interface DiarioEstado {
    data object Cargando : DiarioEstado
    data class Error(val mensaje: String) : DiarioEstado
    data class Datos(val lecturas: List<LecturaDiario>) : DiarioEstado
}

/**
 * Diario de lectura, cargar y eliminar lecturas
 */
class DiarioViewModel(private val repositorio: DiarioRepositorio) : ViewModel() {
    private val _estado = MutableStateFlow<DiarioEstado>(DiarioEstado.Cargando)
    val estado: StateFlow<DiarioEstado> = _estado.asStateFlow()

    private val _errorAccion = MutableStateFlow<String?>(null)
    val errorAccion: StateFlow<String?> = _errorAccion.asStateFlow()

    /** Carga el diario */
    fun cargar() {
        viewModelScope.launch {
            _estado.value = DiarioEstado.Cargando
            _estado.value = try {
                DiarioEstado.Datos(repositorio.listar())
            } catch (e: Exception) {
                println("Erro ao cargar o diario: $e")
                DiarioEstado.Error(getString(Res.string.erro_cargar_diario))
            }
        }
    }

    /** Elimina la lectura */
    fun eliminar(lectura: LecturaDiario) {
        viewModelScope.launch {
            try {
                repositorio.eliminar(lectura.id)
                val actual = _estado.value
                if (actual is DiarioEstado.Datos) {
                    _estado.value = DiarioEstado.Datos(actual.lecturas.filter { it.id != lectura.id })
                }
            } catch (e: Exception) {
                println("Erro ao eliminar a lectura: $e")
                _errorAccion.value = getString(Res.string.erro_eliminar_lectura)
            }
        }
    }

    fun errorVisto() {
        _errorAccion.value = null
    }
}