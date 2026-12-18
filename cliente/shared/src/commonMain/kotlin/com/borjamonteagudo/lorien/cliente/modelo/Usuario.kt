package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Clase modelo de Usuario (servidor-> Usuario)
 */
@Serializable
data class Usuario(
    val id: Long,
    val nombre: String,
    val apellidos: String,
    val email: String,
    val telefono: String?,
    val rol: Rol
)

/**
 * Enum de Rol
 */
@Serializable
enum class Rol {
    LECTOR, LIBRERA
}