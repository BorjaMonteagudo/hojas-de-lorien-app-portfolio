package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

@Serializable
data class EventoGestion(
    val evento: Evento,
    val confirmadas: Long,
    val enEspera: Long,
    val tieneInscripciones: Boolean
)