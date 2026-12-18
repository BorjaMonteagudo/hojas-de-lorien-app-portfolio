package com.borjamonteagudo.lorien.cliente.ui.valoraciones

import com.borjamonteagudo.lorien.cliente.modelo.ValoracionesEvento

/**
 * Estados de la pantalla de valoraciones de un evento
 */
sealed interface ValoracionesEstado {
    data object Cargando : ValoracionesEstado
    data class Datos(val valoraciones: ValoracionesEvento) : ValoracionesEstado
    data class Error(val mensaje: String) : ValoracionesEstado
}