package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

@Serializable
data class Inscripcion(
    val id: Long,
    val estado: EstadoInscripcion,
    val fechaInscripcion: String,
    val asistio: Boolean,
    val evento: Evento,
    val pagado: Boolean,
    val posicionEspera: Int?,
    val puntuacion: Int? = null,
    val comentario: String? = null
)

@Serializable
enum class EstadoInscripcion {
    CONFIRMADA, LISTA_ESPERA, CANCELADA
}