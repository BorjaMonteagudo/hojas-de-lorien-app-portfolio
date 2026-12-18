package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Lo que se manda al valorar un evento
 */
@Serializable
data class DatosValoracion(
    val puntuacion: Int,
    val comentario: String?
)