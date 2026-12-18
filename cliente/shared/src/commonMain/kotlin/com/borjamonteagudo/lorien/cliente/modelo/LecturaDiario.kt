package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Lectura del diario(DiarioLecturaDto)
 */
@Serializable
data class LecturaDiario(
    val id: Long,
    val libro: Libro,
    val fechaLectura: String,
    val notas: String? = null
)

/**
 * Lo que se MANDA al añadir una lectura (DiarioLecturaEntradaDto)
 */
@Serializable
data class NuevaLectura(
    val libro: LibroGoogle,
    val fechaLectura: String,
    val notas: String?
)

/**
 * Lo que se MANDA al editar una lectura (DiarioLecturaEdicionDto)
 */
@Serializable
data class EdicionLectura(
    val fechaLectura: String,
    val notas: String?
)