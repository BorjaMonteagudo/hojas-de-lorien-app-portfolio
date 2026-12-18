package com.borjamonteagudo.lorien.cliente.ui.detalle

import com.borjamonteagudo.lorien.cliente.modelo.Evento
import com.borjamonteagudo.lorien.cliente.modelo.Inscripcion

/**
 * Estados posibles en detalles de evento
 */
sealed interface DetalleEstado {
    //Estado cargando
    data object Cargando : DetalleEstado

    // Error en la peticion
    data class Error(val mensaje: String) : DetalleEstado

    //Detalle evento
    data class Datos(val evento: Evento, val inscripcion: Inscripcion?) : DetalleEstado
}