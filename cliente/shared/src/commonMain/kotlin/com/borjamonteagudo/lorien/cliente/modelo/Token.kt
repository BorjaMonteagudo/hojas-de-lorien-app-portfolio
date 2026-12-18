package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Modelo Token dto
 */
@Serializable
data class Token(
    val token: String,
    val usuario: Usuario
)