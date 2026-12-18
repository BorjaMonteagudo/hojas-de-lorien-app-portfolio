package com.borjamonteagudo.lorien.cliente.ui.inscritos

import com.borjamonteagudo.lorien.cliente.modelo.InscritosEvento

sealed interface InscritosEstado {

    data object Cargando : InscritosEstado

    data class Error(val mensaje: String) : InscritosEstado

    data class Datos(val inscritos: InscritosEvento) : InscritosEstado
}