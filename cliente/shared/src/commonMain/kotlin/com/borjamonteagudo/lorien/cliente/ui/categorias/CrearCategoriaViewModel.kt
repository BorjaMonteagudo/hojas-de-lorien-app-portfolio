package com.borjamonteagudo.lorien.cliente.ui.categorias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.Categoria
import com.borjamonteagudo.lorien.cliente.modelo.DatosCategoria
import com.borjamonteagudo.lorien.cliente.modelo.TipoCategoria
import com.borjamonteagudo.lorien.cliente.repositorio.CategoriaRepositorio
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import io.ktor.client.plugins.*
import io.ktor.http.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * ViewModel del formulario de categoria, mismos estados que login
 * y registro. Crea y edita, si recibe categoriaId, carga esa categoria
 *  y al guardar la modifica
 */
class CrearCategoriaViewModel(private val repositorio: CategoriaRepositorio, private val categoriaId: Long? = null) :
    ViewModel() {
    private val _estado = MutableStateFlow<FormularioEstado>(FormularioEstado.Esperando)
    val estado: StateFlow<FormularioEstado> = _estado.asStateFlow()

    //La categoría que se edita (null al crear, o mientras se carga)
    private val _categoria = MutableStateFlow<Categoria?>(null)
    val categoria: StateFlow<Categoria?> = _categoria.asStateFlow()

    init {
        if (categoriaId != null) {
            cargarCategoria(categoriaId)
        }
    }

    /**
     * Busca la categoría que se va a editar en la lista del servidor
     */
    private fun cargarCategoria(id: Long) {
        viewModelScope.launch {
            try {
                _categoria.value = repositorio.listarCategorias().find { it.id == id }
            } catch (e: Exception) {
                println("Erro ao cargar a categoría: $e")
                _estado.value = FormularioEstado.Error(getString(Res.string.erro_cargar_categorias))
            }
        }
    }


    /**
     * Crea o modifica la categoria, si no es taller, imagen a null
     */
    fun guardar(nombre: String, tipo: TipoCategoria, imagen: String?) {
        viewModelScope.launch {
            // Comprobacion errores
            val erro = when {
                nombre.isBlank() -> Res.string.erro_categoria_nome
                tipo == TipoCategoria.TALLER && imagen == null -> Res.string.erro_categoria_imaxe
                else -> null
            }

            if (erro != null) {
                _estado.value = FormularioEstado.Error(getString(erro))
            } else {
                _estado.value = FormularioEstado.Enviando
                _estado.value = try {
                    // Los clubs de lectura no llevan imagen siempre envian null
                    val imagenFinal = if (tipo == TipoCategoria.TALLER) imagen else null
                    val datos = DatosCategoria(nombre.trim(), tipo, imagenFinal)
                    if (categoriaId == null) {
                        repositorio.crearCategoria(datos)
                    } else {
                        repositorio.modificarCategoria(categoriaId, datos)
                    }
                    FormularioEstado.Correcto
                } catch (e: ClientRequestException) {
                    // 409 status conflicto , ya existe la categoria
                    if (e.response.status == HttpStatusCode.Conflict) {
                        val texto = if (categoriaId == null) Res.string.erro_categoria_existe
                        else Res.string.erro_categoria_conflito_editar
                        FormularioEstado.Error(getString(texto))
                    } else {
                        FormularioEstado.Error(getString(Res.string.erro_rexistro_datos))
                    }
                } catch (e: Exception) {
                    println("Erro ao gardar a categoría: $e")
                    FormularioEstado.Error(getString(Res.string.erro_conexion))
                }
            }
        }
    }
}