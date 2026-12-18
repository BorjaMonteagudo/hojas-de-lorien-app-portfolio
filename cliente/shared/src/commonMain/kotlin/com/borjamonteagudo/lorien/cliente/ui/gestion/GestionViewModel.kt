package com.borjamonteagudo.lorien.cliente.ui.gestion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_cargar_xestion
import cliente.shared.generated.resources.erro_xestion_accion
import com.borjamonteagudo.lorien.cliente.modelo.EventoGestion
import com.borjamonteagudo.lorien.cliente.repositorio.EventoRepositorio
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getString
import kotlin.time.Clock

class GestionViewModel(private val repositorio: EventoRepositorio) : ViewModel() {
    private val _estado = MutableStateFlow<GestionEstado>(GestionEstado.Cargando)
    val estado: StateFlow<GestionEstado> = _estado.asStateFlow()

    //Como va la accion que se acaba de pulsar (cancelar o eliminar), para avisar si falla
    private val _accion = MutableStateFlow<FormularioEstado>(FormularioEstado.Esperando)
    val accion: StateFlow<FormularioEstado> = _accion.asStateFlow()

    fun cargar() {
        _estado.value = GestionEstado.Cargando
        viewModelScope.launch {
            _estado.value = leerDatos()
        }
    }

    /**
     * Pide los eventos y los prepara (estado y filtros), no pone "cargando" tras una accion
     */
    private suspend fun leerDatos(): GestionEstado {
        return try {
            val ahora = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            //Cada evento con su estado ya calculado
            val filas = repositorio.listarGestion().map { gestion ->
                FilaGestion(gestion, estadoDe(gestion, ahora))
            }
            GestionEstado.Datos(
                todos = filas,
                activos = filas.filter { it.estado == EstadoEvento.ACTIVO || it.estado == EstadoEvento.COMPLETO },
                rematados = filas.filter { it.estado == EstadoEvento.REMATADO },
                cancelados = filas.filter { it.estado == EstadoEvento.CANCELADO }
            )
        } catch (e: Exception) {
            println("Erro ao cargar a xestión de eventos: $e")
            GestionEstado.Error(getString(Res.string.erro_cargar_xestion))
        }
    }

    /**
     * Estado de un evento para su chip
     */
    private fun estadoDe(gestion: EventoGestion, ahora: LocalDateTime): EstadoEvento {
        val evento = gestion.evento
        return when {
            evento.cancelado -> EstadoEvento.CANCELADO
            LocalDateTime.parse(evento.fechaHoraFin) <= ahora -> EstadoEvento.REMATADO
            evento.plazasLibres == 0 -> EstadoEvento.COMPLETO
            else -> EstadoEvento.ACTIVO
        }
    }

    /**
     * Cancelar evento
     */
    fun cancelar(id: Long) {
        ejecutar { repositorio.cancelar(id) }
    }

    /**
     * Eliminar evento
     */
    fun eliminar(id: Long) {
        ejecutar { repositorio.eliminar(id) }
    }

    /**
     * Hace la accion en el servidor y, si va bien, vuelve a cargar la tabla.
     * Si falla, avisa con el mensaje de error.
     */
    private fun ejecutar(accionServidor: suspend () -> Unit) {
        _accion.value = FormularioEstado.Enviando
        viewModelScope.launch {
            try {
                accionServidor()
                _accion.value = FormularioEstado.Esperando
                _estado.value = leerDatos()
            } catch (e: Exception) {
                println("Erro na accion de xestion: $e")
                _accion.value = FormularioEstado.Error(getString(Res.string.erro_xestion_accion))
            }
        }
    }

    fun accionVista() {
        _accion.value = FormularioEstado.Esperando
    }
}