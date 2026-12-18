package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Datos Categoria que enviamos al servidor al crear la categoria
 */
@Serializable
data class DatosCategoria(val nombre: String, val tipo: TipoCategoria, val imagen: String?)