package com.borjamonteagudo.lorien.cliente.ui.eventos

import com.borjamonteagudo.lorien.cliente.modelo.Categoria
import com.borjamonteagudo.lorien.cliente.modelo.Evento
import com.borjamonteagudo.lorien.cliente.modelo.Libro

/**
 * Las listas que necesita el formulario (categorías y libros), cargadas al abrirlo.
 */
sealed interface OpcionesEstado {
    data object Cargando : OpcionesEstado
    data class Error(val mensaje: String) : OpcionesEstado
    data class Listas(val categorias: List<Categoria>, val libros: List<Libro>, val evento: Evento? = null) :
        OpcionesEstado
}