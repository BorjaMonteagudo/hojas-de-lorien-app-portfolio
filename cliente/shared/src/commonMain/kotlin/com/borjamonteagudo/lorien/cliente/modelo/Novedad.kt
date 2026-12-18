package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Una novedad de la librería tal como la envía el servidor
 */
@Serializable
data class Novedad(
    val id: Long,
    val titulo: String,
    val texto: String?,
    val url: String?,
    val fechaPublicacion: String
)

/**
 * Datos al crear o modificar una novedad
 */
@Serializable
data class DatosNovedad(
    val titulo: String,
    val texto: String?,
    val url: String?
)