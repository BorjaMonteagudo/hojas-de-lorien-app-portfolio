package com.borjamonteagudo.lorien.cliente.ui.novedades

import com.borjamonteagudo.lorien.cliente.modelo.Novedad

/**
 * Estados de las novedades
 */
sealed interface NovedadesEstado {
    data object Cargando : NovedadesEstado
    data class Datos(val novedades: List<Novedad>) : NovedadesEstado
    data class Error(val mensaje: String) : NovedadesEstado
}