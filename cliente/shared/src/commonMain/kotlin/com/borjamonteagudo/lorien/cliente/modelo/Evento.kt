package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Datos de Evento, igual (servidor -> evento)
 */
@Serializable
data class Evento(
    val id: Long,
    val titulo: String,
    val descripcion: String?,
    val fechaHoraInicio: String,
    val fechaHoraFin: String,
    val modalidad: Modalidad,
    val urlExterna: String?,
    val aforo: Int?,
    val precio: Double?,
    val cancelado: Boolean,
    val categoria: Categoria,
    val libro: Libro?,
    val plazasLibres:Int?
)

/**
 * Enum de tipos de modalidad de evento
 */
@Serializable
enum class Modalidad {
    PRESENCIAL,
    ONLINE
}