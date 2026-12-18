package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Modelo de datos al loguearse DTO que enviamos al servidor
 */
@Serializable
data class DatosLogin(
    val email: String,
    val contrasena: String
)