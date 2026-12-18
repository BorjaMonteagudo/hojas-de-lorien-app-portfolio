package com.borjamonteagudo.lorien.cliente.ui.reservas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_cargar_reservas
import com.borjamonteagudo.lorien.cliente.modelo.EstadoInscripcion
import com.borjamonteagudo.lorien.cliente.repositorio.InscripcionRepositorio
import com.borjamonteagudo.lorien.cliente.sesion.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getString
import kotlin.time.Clock

/**
 * ViewModel de "mis reservas", pide las reservas y las separa entre proximas o historial
 */
class ReservasViewModel(private val repositorio: InscripcionRepositorio) : ViewModel() {

    private val _estado = MutableStateFlow<ReservasEstado>(ReservasEstado.Cargando)
    val estado: StateFlow<ReservasEstado> = _estado.asStateFlow()

    fun cargar() {
        //Invitado no tiene reservas, no se llama al servidor
        if (Sesion.token == null) {
            _estado.value = ReservasEstado.SinSesion
            return
        }
        _estado.value = ReservasEstado.Cargando
        viewModelScope.launch {
            _estado.value = try {
                val reservas = repositorio.misReservas()
                //Fecha y hora de ahora, en la zona horaria del movil
                val ahora = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

                //Proximos eventos que aun no han empezado y no estan cancelados que el usuario esta inscrito
                val proximas = reservas
                    .filter { LocalDateTime.parse(it.evento.fechaHoraInicio) > ahora && !it.evento.cancelado }
                    .sortedBy { it.evento.fechaHoraInicio }

                //Historial solo con plaza confirmada de eventos ya pasados o cancelados por la libreria
                //De la ultima a la mas antigua
                val historial = reservas
                    .filter { it.estado == EstadoInscripcion.CONFIRMADA }
                    .filter { LocalDateTime.parse(it.evento.fechaHoraInicio) <= ahora || it.evento.cancelado }
                    .sortedByDescending { it.evento.fechaHoraInicio }

                ReservasEstado.Datos(proximas, historial)
            } catch (e: Exception) {
                println("Erro ao cargar as reservas: $e")
                ReservasEstado.Error(getString(Res.string.erro_cargar_reservas))
            }
        }
    }
}