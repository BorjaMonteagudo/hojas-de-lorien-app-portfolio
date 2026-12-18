package com.borjamonteagudo.lorien.cliente.ui.novedades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.DatosNovedad
import com.borjamonteagudo.lorien.cliente.modelo.Novedad
import com.borjamonteagudo.lorien.cliente.repositorio.NovedadRepositorio
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * Gestión de novedades del escritorio, lista, crear, editar y eliminar.
 */
class GestionNovedadesViewModel(
    private val novedadRepositorio: NovedadRepositorio
) : ViewModel() {

    //reutiliza el estado de la lista del móvil
    private val _estado = MutableStateFlow<NovedadesEstado>(NovedadesEstado.Cargando)
    val estado: StateFlow<NovedadesEstado> = _estado.asStateFlow()

    //Cómo va guardar o eliminar
    private val _accion = MutableStateFlow<FormularioEstado>(FormularioEstado.Esperando)
    val accion: StateFlow<FormularioEstado> = _accion.asStateFlow()

    //La novedad que se está editando (null = el formulario crea una nueva)
    private val _editando = MutableStateFlow<Novedad?>(null)
    val editando: StateFlow<Novedad?> = _editando.asStateFlow()

    /**
     * Carga la lista con el círculo
     */
    fun cargar() {
        _estado.value = NovedadesEstado.Cargando
        _accion.value = FormularioEstado.Esperando   //quita los cuadros de error anteriores
        viewModelScope.launch { leerDatos() }
    }

    /**
     * Vuelve a pedir la lista sin círculo, para después de guardar o eliminar)
     */
    private suspend fun leerDatos() {
        _estado.value = try {
            NovedadesEstado.Datos(novedadRepositorio.listar())
        } catch (e: Exception) {
            println("Erro: $e")
            NovedadesEstado.Error(getString(Res.string.erro_cargar_novidades))
        }
    }

    /**
     * Pasa el formulario a modo edición con esta novedad
     */
    fun empezarEditar(novedad: Novedad) {
        _editando.value = novedad
        _accion.value = FormularioEstado.Esperando
    }

    /**
     * Cancela editar
     */
    fun cancelarEditar() {
        _editando.value = null
        _accion.value = FormularioEstado.Esperando
    }

    /**
     * Publica novedades o guarda cambios
     */
    fun guardar(titulo: String, texto: String, url: String) {
        viewModelScope.launch {
            //Validacion
            if (titulo.isBlank()) {
                _accion.value = FormularioEstado.Error(getString(Res.string.erro_novidade_titulo))
                return@launch
            }
            //Añade solo https://
            var enlace = url.trim()
            if (enlace.isNotEmpty() && !enlace.startsWith("https://") && !enlace.startsWith("http://")) {
                enlace = "https://$enlace"
            }

            //Enviar
            _accion.value = FormularioEstado.Enviando
            val datos = DatosNovedad(
                titulo = titulo.trim(),
                texto = texto.trim().ifBlank { null },
                url = enlace.ifBlank { null }
            )
            _accion.value = try {
                val actual = _editando.value
                if (actual == null) {
                    novedadRepositorio.crear(datos)
                } else {
                    novedadRepositorio.modificar(actual.id, datos)
                }
                _editando.value = null
                leerDatos()
                FormularioEstado.Correcto
            } catch (e: Exception) {
                println("Erro: $e")
                FormularioEstado.Error(getString(Res.string.erro_gardar_novidade))
            }
        }
    }

    /**
     * Elimina una novedad
     */
    fun eliminar(novedad: Novedad) {
        viewModelScope.launch {
            try {
                novedadRepositorio.eliminar(novedad.id)
                //Si se estaba editando justo esa, el formulario vuelve a nueva publicacion
                if (_editando.value?.id == novedad.id) {
                    _editando.value = null
                }
                leerDatos()
            } catch (e: Exception) {
                println("Erro: $e")
                _accion.value = FormularioEstado.Error(getString(Res.string.erro_eliminar_novidade))
            }
        }
    }

    /**
     *  La pantalla ya enseñó el resultado y vuelve a "Esperando"
     */
    fun accionVista() {
        _accion.value = FormularioEstado.Esperando
    }
}