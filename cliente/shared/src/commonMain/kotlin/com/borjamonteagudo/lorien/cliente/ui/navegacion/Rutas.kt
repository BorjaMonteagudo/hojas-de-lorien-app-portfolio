package com.borjamonteagudo.lorien.cliente.ui.navegacion

import kotlinx.serialization.Serializable

/**
 * Secciones de la aplicación. Cada una es una ruta de navegación
 */
@Serializable
data object RutaEventos       // las dos

@Serializable
data object RutaReservas      // lectores

@Serializable
data object RutaNovedades     // las dos

@Serializable
data object RutaPerfil        // las dos

@Serializable
data object RutaCategorias    // librera

@Serializable
data object RutaEstatisticas  // librera

@Serializable
data class RutaDetalleEvento(val id: Long)

@Serializable
data object RutaCrearCategoria //librera

@Serializable
data object RutaCrearEvento

@Serializable
data class RutaInscritos(val id: Long)

@Serializable
data class RutaEditarEvento(val id: Long)

@Serializable
data class RutaValorar(val id: Long, val titulo: String, val categoria: String)

@Serializable
data class RutaValoraciones(val id: Long)

@Serializable
data class RutaNovedad(val id: Long)

@Serializable
data class RutaEditarCategoria(val id: Long)

@Serializable
data object RutaSobreLibreria

@Serializable
data class RutaTextoLegal(val tipo: String)

@Serializable
data object RutaEditarPerfil

@Serializable
data object RutaDiario

@Serializable
data object RutaDeseos

@Serializable
data object RutaEngadirDeseo

@Serializable
data object RutaBuscarLibroDiario

@Serializable
data class RutaEngadirLectura(
    val googleBooksId: String,
    val titulo: String,
    val autor: String?,
    val portadaUrl: String?,
    val isbn: String?,
    val sinopsis: String?
)

@Serializable
data class RutaEditarLectura(val id: Long)