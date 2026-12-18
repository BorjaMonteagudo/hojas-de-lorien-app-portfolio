package com.borjamonteagudo.lorien.cliente.ui.categorias

import com.borjamonteagudo.lorien.cliente.modelo.CategoriaGestion


/**
 * Estados posibles de las pantallas de Categorias
 */
sealed interface CategoriasEstado {
    //Estado cargando
    data object Cargando : CategoriasEstado

    // Error en la petición
    data class Error(val mensaje: String) : CategoriasEstado

    // Eventos
    data class Datos(val categorias: List<CategoriaGestion>) : CategoriasEstado
}