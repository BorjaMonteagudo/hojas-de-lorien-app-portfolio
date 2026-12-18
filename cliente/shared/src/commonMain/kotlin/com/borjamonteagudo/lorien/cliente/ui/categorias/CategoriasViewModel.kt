package com.borjamonteagudo.lorien.cliente.ui.categorias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.repositorio.CategoriaRepositorio
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import io.ktor.client.plugins.*
import io.ktor.http.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class CategoriasViewModel(private val repositorio: CategoriaRepositorio) : ViewModel() {

    // Estado que solo el viewModel puede cambiar
    private val _estado = MutableStateFlow<CategoriasEstado>(CategoriasEstado.Cargando)

    // Estado solo de lectura: es el que observa la pantalla
    val estado: StateFlow<CategoriasEstado> = _estado.asStateFlow()

    // Cómo va eliminar (para avisar si falla)
    private val _accion = MutableStateFlow<FormularioEstado>(FormularioEstado.Esperando)
    val accion: StateFlow<FormularioEstado> = _accion.asStateFlow()

    /**
     * Pide las categorias al servidor
     */
    fun cargar() {
        _estado.value = CategoriasEstado.Cargando
        viewModelScope.launch {
            _estado.value = try {
                CategoriasEstado.Datos(repositorio.listarGestion())
            } catch (e: Exception) {

                println("Error ao cargar os categorías: $e")
                // Mensaje al usuario
                CategoriasEstado.Error(getString(Res.string.erro_cargar_categorias))
            }
        }
    }

    /**
     * Elimina una categoría.
     *Si tiene eventos 409 y se avisa
     */
    fun eliminar(id: Long) {
        viewModelScope.launch {
            try {
                repositorio.eliminarCategoria(id)
                cargar()
            } catch (e: ClientRequestException) {
                val texto = if (e.response.status == HttpStatusCode.Conflict) Res.string.erro_categoria_con_eventos
                else Res.string.erro_eliminar_categoria
                _accion.value = FormularioEstado.Error(getString(texto))
            } catch (e: Exception) {
                println("Erro ao eliminar a categoría: $e")
                _accion.value = FormularioEstado.Error(getString(Res.string.erro_conexion))
            }
        }
    }

    /**
     * La pantalla ya enseñó el aviso, vuelve a Esperando
     */
    fun accionVista() {
        _accion.value = FormularioEstado.Esperando
    }
}