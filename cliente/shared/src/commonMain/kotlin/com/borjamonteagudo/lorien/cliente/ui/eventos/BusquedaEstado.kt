package com.borjamonteagudo.lorien.cliente.ui.eventos

import com.borjamonteagudo.lorien.cliente.modelo.LibroGoogle

/**
 * Cómo va la búsqueda de libros en Google Books del formulario
 */
sealed interface BusquedaEstado {
    //Todavía no se ha buscado (o ya se eligió uno)
    data object Esperando : BusquedaEstado

    //Esperando la respuesta del servidor
    data object Buscando : BusquedaEstado

    //Los libros encontrados
    data class Resultados(val libros: List<LibroGoogle>) : BusquedaEstado

    //No se pudo buscar o guardar
    data class Error(val mensaje: String) : BusquedaEstado
}