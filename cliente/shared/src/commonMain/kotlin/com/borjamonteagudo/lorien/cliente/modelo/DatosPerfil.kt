package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Datos que se envían para editar el perfil.
 */
@Serializable
data class DatosPerfil(
    val nombre: String,
    val apellidos: String,
    val email: String,
    val telefono: String?,
    val contrasenaActual: String?,
    val contrasenaNueva: String?
)