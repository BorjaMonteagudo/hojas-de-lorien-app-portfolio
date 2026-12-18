package com.borjamonteagudo.lorien.cliente.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_cancelar_inscricion
import cliente.shared.generated.resources.erro_cargar_evento
import cliente.shared.generated.resources.erro_inscribirse
import com.borjamonteagudo.lorien.cliente.repositorio.EventoRepositorio
import com.borjamonteagudo.lorien.cliente.repositorio.InscripcionRepositorio
import com.borjamonteagudo.lorien.cliente.sesion.Sesion
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * ViewModel de la pantalla de detalleEvento: guarda estado y pide evento al repositorio por id
 */
class DetalleViewModel(
    private val id: Long,
    private val repositorio: EventoRepositorio,
    private val inscripcionRepositorio: InscripcionRepositorio
) : ViewModel() {
    //Estado que solo el viewModel puede cambiar
    private val _estado = MutableStateFlow<DetalleEstado>(DetalleEstado.Cargando)

    // Estado solo de lectura: es el que observa la pantalla
    val estado: StateFlow<DetalleEstado> = _estado.asStateFlow()

    //Como va el boton que se acaba de pulsar (inscribirse o cancelar)
    private val _accion = MutableStateFlow<FormularioEstado>(FormularioEstado.Esperando)
    val accion: StateFlow<FormularioEstado> = _accion.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.value = DetalleEstado.Cargando
        viewModelScope.launch {
            _estado.value = leerDatos()
        }
    }

    /**
     * Vuelve a pedir los datos sin el círculo de carga.
     * Solo si ya estaban cargados (al volver de otra pantalla)
     */
    fun recargar() {
        if (_estado.value is DetalleEstado.Datos) {
            viewModelScope.launch {
                _estado.value = leerDatos()
            }
        }
    }

    /**
     * Pide el evento, y si hay iniciada sesion, la inscripcion en ella.
     * Se usa al abrir la pantalla y despues de inscribirse o cancelar inscripcion
     */
    private suspend fun leerDatos(): DetalleEstado {
        return try {
            val evento = repositorio.obtenerPorId(id)

            val miInscripcion = if (Sesion.token != null) {
                inscripcionRepositorio.misReservas().find {
                    it.evento.id == id
                }
            } else {
                null
            }
            DetalleEstado.Datos(evento, miInscripcion)
        } catch (e: Exception) {
            println("Error o cargar o evento : $e")
            DetalleEstado.Error(getString(Res.string.erro_cargar_evento))
        }
    }

    /**
     * ^Peticion de inscripcion en un evento
     */
    fun inscribirse() {
        _accion.value = FormularioEstado.Enviando
        viewModelScope.launch {
            try {
                inscripcionRepositorio.inscribirse(id)
                //Volver a leer datos ya que cambian las plazas libres y ahora tengo inscripcion
                _estado.value = leerDatos()
                _accion.value = FormularioEstado.Correcto
            } catch (e: Exception) {
                println("Erro ao inscribirse: $e")
                _accion.value = FormularioEstado.Error(getString(Res.string.erro_inscribirse))
            }
        }
    }

    /**
     * Peticion de cancelarcion plaza en un evento
     */
    fun cancelarInscripcion() {
        _accion.value = FormularioEstado.Enviando
        viewModelScope.launch {
            try {
                inscripcionRepositorio.cancelarInscripcion(id)
                _estado.value = leerDatos()
                _accion.value = FormularioEstado.Correcto
            } catch (e: Exception) {
                println("Erro ao cancelar a inscricion: $e")
                _accion.value = FormularioEstado.Error(getString(Res.string.erro_cancelar_inscricion))
            }
        }
    }

    //La pantalla avisa cuando ya ha enseñado el mensaje, para no enseñarlo dos veces
    fun accionVista() {
        _accion.value = FormularioEstado.Esperando
    }
}