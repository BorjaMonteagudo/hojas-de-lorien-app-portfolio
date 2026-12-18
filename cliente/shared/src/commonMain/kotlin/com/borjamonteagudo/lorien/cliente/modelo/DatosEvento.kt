package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Datos enviados al servidor para crear categoria
 */
@Serializable
data class DatosEvento(
    val titulo: String,
    val descripcion: String?,
    val categoriaId: Long,
    val libroId: Long?,
    val fechaHoraInicio: String,
    val fechaHoraFin: String,
    val modalidad: Modalidad,
    val urlExterna: String?,
    val aforo: Int?,
    val precio: Double?
)