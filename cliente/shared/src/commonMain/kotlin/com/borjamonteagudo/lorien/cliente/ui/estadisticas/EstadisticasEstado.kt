package com.borjamonteagudo.lorien.cliente.ui.estadisticas

import com.borjamonteagudo.lorien.cliente.modelo.Estadisticas

/**
 * Estado de pantalla estadisticas
 */
sealed interface EstadisticasEstado {
    data object Cargando : EstadisticasEstado
    data class Datos(val estadisticas: Estadisticas) : EstadisticasEstado
    data class Error(val mensaje: String) : EstadisticasEstado
}