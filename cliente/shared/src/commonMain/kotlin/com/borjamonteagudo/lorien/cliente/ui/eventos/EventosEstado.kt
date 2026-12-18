package com.borjamonteagudo.lorien.cliente.ui.eventos

import com.borjamonteagudo.lorien.cliente.modelo.Evento

/**
 * Estados posibles de las pantallas de eventos
 */
sealed interface EventosEstado {
    //Estado cargando
    data object Cargando : EventosEstado

    // Error en la petición
    data class Error(val mensaje: String) : EventosEstado

    // Eventos
    data class Datos(val eventos: List<Evento>) : EventosEstado
}