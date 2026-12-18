package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Una valoración de un evento (ValoracionDto del servidor)
 */
@Serializable
data class Valoracion(
    val id: Long,
    val nombre: String?,
    val apellidos: String?,
    val puntuacion: Int,
    val comentario: String?,
    val fechaValoracion: String
)

/**
 * Todas las valoraciones de un evento
 * (ValoracionesEventoDto del servidor)
 */
@Serializable
data class ValoracionesEvento(
    val evento: Evento,
    val media: Double?,
    val total: Int,
    val reparto: List<Long>,
    val valoraciones: List<Valoracion>
)