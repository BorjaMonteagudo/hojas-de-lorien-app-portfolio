package com.borjamonteagudo.lorien.cliente.ui.inscritos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.erro_cargar_inscritos
import cliente.shared.generated.resources.erro_gardar_asistencia
import com.borjamonteagudo.lorien.cliente.modelo.DatosAsistenciaPago
import com.borjamonteagudo.lorien.cliente.modelo.Inscrito
import com.borjamonteagudo.lorien.cliente.repositorio.InscripcionRepositorio
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * ViewModel de los inscritos de un evento, carga las listas y guarda asistencia y pago
 */
class InscritosViewModel(
    private val eventoId: Long,
    private val repositorio: InscripcionRepositorio
) : ViewModel() {

    private val _estado = MutableStateFlow<InscritosEstado>(InscritosEstado.Cargando)
    val estado: StateFlow<InscritosEstado> = _estado.asStateFlow()

    //Solo para avisar si falla un cambio
    private val _accion = MutableStateFlow<FormularioEstado>(FormularioEstado.Esperando)
    val accion: StateFlow<FormularioEstado> = _accion.asStateFlow()

    fun cargar() {
        _estado.value = InscritosEstado.Cargando
        viewModelScope.launch {
            _estado.value = try {
                InscritosEstado.Datos(repositorio.listarInscritos(eventoId))
            } catch (e: Exception) {
                println("Erro ao cargar os inscritos: $e")
                InscritosEstado.Error(getString(Res.string.erro_cargar_inscritos))
            }
        }
    }

    /**
     * Guarda la asistencia y el pago de una persona y la sustituye en la lista
     */
    fun registrar(inscrito: Inscrito, asistio: Boolean, pagado: Boolean) {
        //Solo se puede cambiar algo si ya tenemos las listas
        val actual = _estado.value as? InscritosEstado.Datos ?: return
        viewModelScope.launch {
            try {
                val cambiado = repositorio.registrarAsistenciaPago(inscrito.id, DatosAsistenciaPago(asistio, pagado))
                //Misma lista, pero con la persona cambiada en su sitio
                val confirmadas = actual.inscritos.confirmadas.map { if (it.id == cambiado.id) cambiado else it }
                _estado.value = InscritosEstado.Datos(actual.inscritos.copy(confirmadas = confirmadas))
            } catch (e: Exception) {
                println("Erro ao gardar asistencia e pago: $e")
                _accion.value = FormularioEstado.Error(getString(Res.string.erro_gardar_asistencia))
            }
        }
    }

    //La pantalla avisa cuando ya ha enseñado el error
    fun accionVista() {
        _accion.value = FormularioEstado.Esperando
    }
}