package com.borjamonteagudo.lorien.cliente.ui.deseos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_cargar_desexos
import cliente.shared.generated.resources.erro_conexion
import cliente.shared.generated.resources.erro_eliminar_desexo
import com.borjamonteagudo.lorien.cliente.modelo.Deseo
import com.borjamonteagudo.lorien.cliente.modelo.comoLibroGoogle
import com.borjamonteagudo.lorien.cliente.repositorio.ListaDeseosRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/** Estados de la lista de deseos */
sealed interface ListaDeseosEstado {
    data object Cargando : ListaDeseosEstado
    data class Error(val mensaje: String) : ListaDeseosEstado
    data class Datos(val deseos: List<Deseo>) : ListaDeseosEstado
}

/**
 * Lista de deseos: cargar, quitar un libro y deshacerlo
 */
class ListaDeseosViewModel(private val repositorio: ListaDeseosRepositorio) : ViewModel() {
    private val _estado = MutableStateFlow<ListaDeseosEstado>(ListaDeseosEstado.Cargando)
    val estado: StateFlow<ListaDeseosEstado> = _estado.asStateFlow()

    // Último libro quitado: la pantalla enseña el aviso con «Desfacer»
    private val _eliminado = MutableStateFlow<Deseo?>(null)
    val eliminado: StateFlow<Deseo?> = _eliminado.asStateFlow()

    // Error al quitar o deshacer (aviso, no cambia la pantalla)
    private val _errorAccion = MutableStateFlow<String?>(null)
    val errorAccion: StateFlow<String?> = _errorAccion.asStateFlow()

    /** Pide la lista al servidor */
    fun cargar() {
        viewModelScope.launch {
            _estado.value = ListaDeseosEstado.Cargando
            _estado.value = try {
                ListaDeseosEstado.Datos(repositorio.listar())
            } catch (e: Exception) {
                println("Erro ao cargar os desexos: $e")
                ListaDeseosEstado.Error(getString(Res.string.erro_cargar_desexos))
            }
        }
    }

    /** Quita el libro en el servidor y de la lista de la pantalla (sin volver a cargar) */
    fun eliminar(deseo: Deseo) {
        viewModelScope.launch {
            try {
                repositorio.eliminar(deseo.id)
                val actual = _estado.value
                if (actual is ListaDeseosEstado.Datos) {
                    _estado.value = ListaDeseosEstado.Datos(actual.deseos.filter { it.id != deseo.id })
                }
                _eliminado.value = deseo
            } catch (e: Exception) {
                println("Erro ao eliminar o desexo: $e")
                _errorAccion.value = getString(Res.string.erro_eliminar_desexo)
            }
        }
    }

    /** «Desfacer»: vuelve a añadir el mismo libro y recarga la lista */
    fun desfacer(deseo: Deseo) {
        viewModelScope.launch {
            try {
                repositorio.anadir(deseo.libro.comoLibroGoogle())
                cargar()
            } catch (e: Exception) {
                println("Erro ao desfacer: $e")
                _errorAccion.value = getString(Res.string.erro_conexion)
            }
        }
    }

    /** La pantalla ya enseñó el aviso de eliminado */
    fun eliminadoVisto() {
        _eliminado.value = null
    }

    /** La pantalla ya enseñó el error */
    fun errorVisto() {
        _errorAccion.value = null
    }
}