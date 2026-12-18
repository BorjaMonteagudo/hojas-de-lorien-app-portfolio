package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/** Paso 1 (se MANDA): el correo */
@Serializable
data class SolicitudCodigo(val email: String)

/** Paso 2 (se MANDA): correo y código */
@Serializable
data class VerificacionCodigo(val email: String, val codigo: String)

/** Paso 2 (se RECIBE): VerificacionDto del servidor */
@Serializable
data class ResultadoVerificacion(val valido: Boolean, val intentosRestantes: Int)

/** Paso 3 (se MANDA): correo, código y contraseña nueva */
@Serializable
data class CambioContrasena(val email: String, val codigo: String, val contrasenaNueva: String)