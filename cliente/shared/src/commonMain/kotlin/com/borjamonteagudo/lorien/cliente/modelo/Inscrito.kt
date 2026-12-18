package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Datos de un usuario inscrito
 */
@Serializable
data class Inscrito(
    val id: Long,
    val nombre: String?,
    val apellidos: String?,
    val email: String?,
    val telefono: String?,
    val estado: EstadoInscripcion,
    val fechaInscripcion: String,
    val asistio: Boolean,
    val pagado: Boolean
)

/**
 * Listas de inscritos a un evento y su evento
 */
@Serializable
data class InscritosEvento(
    val evento: Evento,
    val confirmadas: List<Inscrito>,
    val enEspera: List<Inscrito>
)

/**
 * Datos de pago y asistencia a un evento
 */
@Serializable
data class DatosAsistenciaPago(
    val asistio: Boolean,
    val pagado: Boolean
)