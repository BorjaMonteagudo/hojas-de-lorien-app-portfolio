package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Libro de la lista de deseos(ListaDeseosDto)
 */
@Serializable
data class Deseo(
    val id: Long,
    val libro: Libro,
    val fechaAgregado: String
)