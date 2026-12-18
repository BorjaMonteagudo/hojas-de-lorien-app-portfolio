package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Libro , igual que LibroDTO del servidor
 */
@Serializable
data class Libro(
    val id: Long,
    val titulo: String,
    val autor: String?,
    val portadaUrl: String?,
    val sinopsis: String?,
    val isbn: String? = null,
    val googleBooksId: String? = null
)

/**
 * Convierte un libro ya guardado en el formato que el servidor recibe al añadir
 * (lo usa «Desfacer» para volver a añadir un libro quitado de la lista)
 */
fun Libro.comoLibroGoogle() = LibroGoogle(
    googleBooksId = googleBooksId ?: "",
    isbn = isbn,
    titulo = titulo,
    autor = autor,
    portadaUrl = portadaUrl,
    sinopsis = sinopsis
)