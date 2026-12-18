package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Datos dto de registro DTO que enviamos al servidor
 */
@Serializable
data class DatosRegistro(
    val nombre: String,
    val apellidos: String,
    val email: String,
    val telefono: String?,
    val contrasena: String,
    val mayorDe14: Boolean,
    val aceptarPrivacidad: Boolean
)