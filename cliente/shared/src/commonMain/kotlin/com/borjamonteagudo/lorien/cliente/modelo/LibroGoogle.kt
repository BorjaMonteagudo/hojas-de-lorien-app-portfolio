package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 *Libro encontrado por Google Books
 */
@Serializable
data class LibroGoogle(
    val googleBooksId: String,
    val isbn: String?,
    val titulo: String,
    val autor: String?,
    val portadaUrl: String?,
    val sinopsis: String?,
    //Campos a null por si Render no ha desplegado , porque sino se quedan a null
    val editorial: String? = null,
    val ano: String? = null,
    val idioma: String? = null
)