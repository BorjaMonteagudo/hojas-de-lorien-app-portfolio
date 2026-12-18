package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Categoría con su número de eventos
 */
@Serializable
data class CategoriaGestion(
    val id: Long,
    val nombre: String,
    val tipo: TipoCategoria,
    val imagen: String?,
    val eventos: Long
)