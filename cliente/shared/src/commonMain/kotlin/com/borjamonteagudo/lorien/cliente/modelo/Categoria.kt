package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Categoría de un evento (servidor -> CategoriaDTO)
 */
@Serializable
data class Categoria(

    val id: Long,
    val nombre: String,
    val tipo: TipoCategoria,
    val imagen: String?  //Solo los talleres
)

/**
 * Tipo de categoria
 */
@Serializable
enum class TipoCategoria {
    CLUB,
    TALLER
}
