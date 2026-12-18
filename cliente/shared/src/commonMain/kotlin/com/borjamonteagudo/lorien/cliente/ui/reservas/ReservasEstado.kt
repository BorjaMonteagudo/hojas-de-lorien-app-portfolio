package com.borjamonteagudo.lorien.cliente.ui.reservas

import com.borjamonteagudo.lorien.cliente.modelo.Inscripcion

/**
 * Estados posibles en "Mis Reservas"
 */
sealed interface ReservasEstado {
    //Estado Cargando
    data object Cargando : ReservasEstado

    //Estado Error
    data class Error(val mensaje: String) : ReservasEstado

    //Usuario sin sesion iniciada
    data object SinSesion : ReservasEstado

    //Estado correcto "mis reservas"
    data class Datos(val proximas: List<Inscripcion>, val historial: List<Inscripcion>) : ReservasEstado
}