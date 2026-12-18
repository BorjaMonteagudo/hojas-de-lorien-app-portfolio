package com.borjamonteagudo.lorien.cliente.ui.novedades

import com.borjamonteagudo.lorien.cliente.modelo.Novedad

/**
 * Estados de detalle de una novedad
 */
sealed interface NovedadEstado {
    data object Cargando : NovedadEstado
    data class Datos(val novedad: Novedad) : NovedadEstado
    data class Error(val mensaje: String) : NovedadEstado
}