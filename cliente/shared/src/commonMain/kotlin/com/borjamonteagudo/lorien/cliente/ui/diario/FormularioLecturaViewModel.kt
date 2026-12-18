package com.borjamonteagudo.lorien.cliente.ui.diario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.EdicionLectura
import com.borjamonteagudo.lorien.cliente.modelo.LibroGoogle
import com.borjamonteagudo.lorien.cliente.modelo.NuevaLectura
import com.borjamonteagudo.lorien.cliente.repositorio.DiarioRepositorio
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import com.borjamonteagudo.lorien.cliente.ui.fechaDesdeTexto
import com.borjamonteagudo.lorien.cliente.ui.hoy
import com.borjamonteagudo.lorien.cliente.ui.textoDesdeFecha
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * Datos libro del formulario
 */
data class LibroFormulario(val titulo: String, val autor: String?, val portadaUrl: String?)

/** Carga de los datos del formulario*/
sealed interface CargaLectura {
    data object Cargando : CargaLectura
    data class Error(val mensaje: String) : CargaLectura
    data class Lista(val libro: LibroFormulario, val fecha: String, val notas: String) : CargaLectura
}

/**
 * Formulario de una lectura del diario
 */
class FormularioLecturaViewModel(
    private val repositorio: DiarioRepositorio,
    private val libroNuevo: LibroGoogle? = null,
    private val lecturaId: Long? = null
) : ViewModel() {

    // Al añadir, los datos ya están, el libro de la ruta y los campos vacíos
    private val _carga = MutableStateFlow<CargaLectura>(
        if (libroNuevo != null) {
            CargaLectura.Lista(LibroFormulario(libroNuevo.titulo, libroNuevo.autor, libroNuevo.portadaUrl), "", "")
        } else {
            CargaLectura.Cargando
        }
    )
    val carga: StateFlow<CargaLectura> = _carga.asStateFlow()

    private val _estado = MutableStateFlow<FormularioEstado>(FormularioEstado.Esperando)
    val estado: StateFlow<FormularioEstado> = _estado.asStateFlow()

    /** Al editar busca la lectura en el diario */
    fun cargar() {
        val id = lecturaId ?: return
        viewModelScope.launch {
            _carga.value = try {
                val lectura = repositorio.listar().first { it.id == id }
                CargaLectura.Lista(
                    LibroFormulario(lectura.libro.titulo, lectura.libro.autor, lectura.libro.portadaUrl),
                    textoDesdeFecha(lectura.fechaLectura),
                    lectura.notas ?: ""
                )
            } catch (e: Exception) {
                println("Erro ao cargar a lectura: $e")
                CargaLectura.Error(getString(Res.string.erro_cargar_diario))
            }
        }
    }

    /** Comprueba la fecha y guarda*/
    fun guardar(fechaTexto: String, notas: String) {
        viewModelScope.launch {
            val fecha = fechaDesdeTexto(fechaTexto)
            if (fecha == null) {
                _estado.value = FormularioEstado.Error(getString(Res.string.erro_lectura_data))
                return@launch
            }
            if (fecha > hoy()) {
                _estado.value = FormularioEstado.Error(getString(Res.string.erro_lectura_futura))
                return@launch
            }

            _estado.value = FormularioEstado.Enviando
            _estado.value = try {
                val notasLimpias = notas.trim().ifEmpty { null }
                if (lecturaId == null) {
                    repositorio.anadir(NuevaLectura(libroNuevo!!, fecha.toString(), notasLimpias))
                } else {
                    repositorio.modificar(lecturaId, EdicionLectura(fecha.toString(), notasLimpias))
                }
                FormularioEstado.Correcto
            } catch (e: Exception) {
                println("Erro ao gardar a lectura: $e")
                FormularioEstado.Error(getString(Res.string.erro_gardar_lectura))
            }
        }
    }

    /** Elimina libro de ldiario */
    fun eliminar() {
        val id = lecturaId ?: return
        viewModelScope.launch {
            _estado.value = FormularioEstado.Enviando
            _estado.value = try {
                repositorio.eliminar(id)
                FormularioEstado.Correcto
            } catch (e: Exception) {
                println("Erro ao eliminar a lectura: $e")
                FormularioEstado.Error(getString(Res.string.erro_eliminar_lectura))
            }
        }
    }

    fun accionVista() {
        _estado.value = FormularioEstado.Esperando
    }
}