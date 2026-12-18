package com.borjamonteagudo.lorien.cliente.ui.eventos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.*
import com.borjamonteagudo.lorien.cliente.repositorio.CategoriaRepositorio
import com.borjamonteagudo.lorien.cliente.repositorio.EventoRepositorio
import com.borjamonteagudo.lorien.cliente.repositorio.LibroRepositorio
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import io.ktor.client.plugins.*
import io.ktor.http.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * ViewModel del formulario "Crear evento" ,al abrir carga categorías y libros ,al guardar, comprueba y envía.
 */
class CrearEventoViewModel(
    private val eventos: EventoRepositorio,
    private val categorias: CategoriaRepositorio,
    private val libros: LibroRepositorio,
    private val eventoId: Long? = null //Null para crear, con id para modificar evento
) : ViewModel() {

    //Las listas para las pastillas de la tabla
    private val _opciones = MutableStateFlow<OpcionesEstado>(OpcionesEstado.Cargando)
    val opciones: StateFlow<OpcionesEstado> = _opciones.asStateFlow()

    //Envio
    private val _estado = MutableStateFlow<FormularioEstado>(FormularioEstado.Esperando)
    val estado: StateFlow<FormularioEstado> = _estado.asStateFlow()

    //Búsqueda de libros en Google Books
    private val _busqueda = MutableStateFlow<BusquedaEstado>(BusquedaEstado.Esperando)
    val busqueda: StateFlow<BusquedaEstado> = _busqueda.asStateFlow()

    init {
        cargarOpciones()
    }

    /**
     * Pide categorías y libros
     */
    fun cargarOpciones() {
        _opciones.value = OpcionesEstado.Cargando
        viewModelScope.launch {
            _opciones.value = try {
                //Si se edita, tambien el evento, para rellenar el formulario
                val evento =
                    eventoId?.let { eventos.obtenerPorId(it) }//si hay id, pide el evento | si es null, queda null
                OpcionesEstado.Listas(categorias.listarCategorias(), libros.listarLibros(), evento)
            } catch (e: Exception) {
                println("Erro ao cargar as opcións: $e")
                OpcionesEstado.Error(getString(Res.string.erro_cargar_opcions))
            }
        }
    }

    /**
     * Busca libros en Google Books
     */
    fun buscarLibro(texto: String) {
        if (texto.isBlank()) return
        _busqueda.value = BusquedaEstado.Buscando
        viewModelScope.launch {
            _busqueda.value = try {
                BusquedaEstado.Resultados(libros.buscarEnGoogle(texto.trim()))
            } catch (e: Exception) {
                println("Erro ao buscar libros: $e")
                BusquedaEstado.Error(getString(Res.string.erro_buscar_libro))
            }
        }
    }

    /**
     * Elección de un libro al crear evento club lectura
     */
    fun elegirLibro(libroGoogle: LibroGoogle, alGuardar: (Libro) -> Unit) {
        viewModelScope.launch {
            try {
                val libro = libros.guardar(libroGoogle)
                _busqueda.value = BusquedaEstado.Esperando

                alGuardar(libro)
            } catch (e: Exception) {
                println("Erro ao gardar o libro: $e")
                _busqueda.value = BusquedaEstado.Error(getString(Res.string.erro_gardar_libro))
            }
        }
    }

    /**
     * Funcion que se activa al pulsar guardar que comprueba los datos y envia
     */
    fun crear(
        titulo: String,
        descripcion: String,
        categoria: Categoria?,
        libroId: Long?,
        inicio: String,
        fin: String,
        modalidad: Modalidad,
        urlExterna: String,
        aforo: String,
        precio: String
    ) {
        viewModelScope.launch {
            //Convertir lo escrito fechas a ISO, números a número, null si no es posible
            val inicioIso = aIso(inicio)
            val finIso = aIso(fin)
            val aforoNumero = aforo.trim().toIntOrNull()
            val precioNumero = precio.trim().replace(',', '.').ifBlank { "0" }.toDoubleOrNull()

            // Comprobaciones
            val erro = when {
                categoria == null -> Res.string.erro_evento_categoria
                titulo.isBlank() -> Res.string.erro_evento_titulo
                inicioIso == null || finIso == null -> Res.string.erro_evento_data
                finIso <= inicioIso -> Res.string.erro_evento_fin
                categoria.tipo == TipoCategoria.CLUB && libroId == null -> Res.string.erro_evento_libro
                modalidad == Modalidad.PRESENCIAL && (aforoNumero == null || aforoNumero <= 0) -> Res.string.erro_evento_aforo
                modalidad == Modalidad.PRESENCIAL && (precioNumero == null || precioNumero < 0) -> Res.string.erro_evento_prezo
                modalidad == Modalidad.ONLINE && urlExterna.isBlank() -> Res.string.erro_evento_ligazon
                else -> null
            }

            if (erro != null) {
                _estado.value = FormularioEstado.Error(getString(erro))
            } else if (categoria != null && inicioIso != null && finIso != null) {

                val presencial = modalidad == Modalidad.PRESENCIAL
                val datos = DatosEvento(
                    titulo = titulo.trim(),
                    descripcion = descripcion.trim().ifBlank { null },
                    categoriaId = categoria.id,
                    libroId = if (categoria.tipo == TipoCategoria.CLUB) libroId else null,
                    fechaHoraInicio = inicioIso,
                    fechaHoraFin = finIso,
                    modalidad = modalidad,
                    urlExterna = if (presencial) null else urlExterna.trim(),
                    aforo = if (presencial) aforoNumero else null,
                    precio = if (presencial) precioNumero else null
                )
                _estado.value = FormularioEstado.Enviando
                _estado.value = try {
                    if (eventoId == null) eventos.crearEvento(datos) else eventos.modificar(eventoId, datos)
                    FormularioEstado.Correcto
                } catch (e: ClientRequestException) {
                    //409 Conflicto el estado no lo permite(inscritas, cancelado, terminado
                    if (e.response.status == HttpStatusCode.Conflict) {
                        FormularioEstado.Error(getString(Res.string.erro_evento_conflito))
                    } else {
                        //Error para fecha inicio erronea o formatos
                        FormularioEstado.Error(getString(Res.string.erro_evento_servidor))
                    }
                } catch (e: Exception) {
                    println("Erro ao crear o evento: $e")
                    FormularioEstado.Error(getString(Res.string.erro_conexion))
                }
            }
        }
    }

    /**
     * "2027-03-15 18:30" → "2027-03-15T18:30:00" (lo que espera el servidor). Si no tiene ese formato, null.
     */
    private fun aIso(texto: String): String? {
        val limpio = texto.trim()
        val formato = Regex("""\d{4}-\d{2}-\d{2} \d{2}:\d{2}""")
        return if (formato.matches(limpio)) limpio.replace(' ', 'T') + ":00" else null
    }
}