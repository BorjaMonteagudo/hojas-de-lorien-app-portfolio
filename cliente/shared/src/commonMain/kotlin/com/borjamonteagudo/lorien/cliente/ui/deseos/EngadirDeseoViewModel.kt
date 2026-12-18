package com.borjamonteagudo.lorien.cliente.ui.deseos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_buscar_libros
import cliente.shared.generated.resources.erro_conexion
import com.borjamonteagudo.lorien.cliente.modelo.LibroGoogle
import com.borjamonteagudo.lorien.cliente.repositorio.LibroRepositorio
import com.borjamonteagudo.lorien.cliente.repositorio.ListaDeseosRepositorio
import com.borjamonteagudo.lorien.cliente.ui.BusquedaEstado
import io.ktor.client.plugins.*
import io.ktor.http.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * Buscar libros en Google Books y añadirlos a la lista de deseos
 */
class EngadirDeseoViewModel(
    private val libroRepositorio: LibroRepositorio,
    private val listaDeseosRepositorio: ListaDeseosRepositorio
) : ViewModel() {
    private val _busqueda = MutableStateFlow<BusquedaEstado>(BusquedaEstado.Inicio)
    val busqueda: StateFlow<BusquedaEstado> = _busqueda.asStateFlow()

    // googleBooksId de los libros que ya están en la lista
    private val _enLista = MutableStateFlow<Set<String>>(emptySet())
    val enLista: StateFlow<Set<String>> = _enLista.asStateFlow()

    // Título del libro recién añadido
    private val _anadido = MutableStateFlow<String?>(null)
    val anadido: StateFlow<String?> = _anadido.asStateFlow()

    private val _errorAccion = MutableStateFlow<String?>(null)
    val errorAccion: StateFlow<String?> = _errorAccion.asStateFlow()

    /**
     * Carga lista lista de libros
     */
    fun cargarLista() {
        viewModelScope.launch {
            try {
                _enLista.value = listaDeseosRepositorio.listar()
                    .mapNotNull { it.libro.googleBooksId }
                    .toSet()
            } catch (e: Exception) {
                println("Erro ao cargar a lista: $e")   //Sin lista
            }
        }
    }

    /**
     * Busca en Google Books
     */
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

    /**
     * Añade el libro
     */
    fun anadir(libro: LibroGoogle) {
        viewModelScope.launch {
            try {
                listaDeseosRepositorio.anadir(libro)
                _enLista.value = _enLista.value + libro.googleBooksId   //Pasa a la lista sin recargar
                _anadido.value = libro.titulo
            } catch (e: ClientRequestException) {
                if (e.response.status == HttpStatusCode.Conflict) {
                    _enLista.value = _enLista.value + libro.googleBooksId
                } else {
                    _errorAccion.value = getString(Res.string.erro_conexion)
                }
            } catch (e: Exception) {
                println("Erro ao engadir: $e")
                _errorAccion.value = getString(Res.string.erro_conexion)
            }
        }
    }

    fun anadidoVisto() {
        _anadido.value = null
    }

    fun errorVisto() {
        _errorAccion.value = null
    }
}