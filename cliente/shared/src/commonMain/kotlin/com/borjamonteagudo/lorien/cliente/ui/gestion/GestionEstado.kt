package com.borjamonteagudo.lorien.cliente.ui.gestion

import com.borjamonteagudo.lorien.cliente.modelo.EventoGestion

/**
 * Filtros de la tabla (chips superiroes)
 */
enum class FiltroGestion {
    TODOS, ACTIVOS, REMATADOS, CANCELADOS
}

/**
 * Estado de un evento en la tabla de eventos de el escritorio
 */
enum class EstadoEvento {
    ACTIVO, COMPLETO, REMATADO, CANCELADO
}

/**
 * Una fila de la tabla, el evento con sus numeros y su estado ya calculado
 */
data class FilaGestion(val gestion: EventoGestion, val estado: EstadoEvento)

//=======================================================================================

/**
 * Estados de la pantalla de gestion de eventos
 */
sealed interface GestionEstado {
    //CARGANDO
    data object Cargando : GestionEstado

    //ERROR
    data class Error(val mensaje: String) : GestionEstado

    //Las cuatro listas ya separadas segun estado (fila)
    data class Datos(
        val todos: List<FilaGestion>,
        val activos: List<FilaGestion>,
        val rematados: List<FilaGestion>,
        val cancelados: List<FilaGestion>
    ) : GestionEstado
}

