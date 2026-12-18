package com.borjamonteagudo.lorien.cliente.modelo

import kotlinx.serialization.Serializable

/**
 * Estadísticas de la librería
 */
@Serializable
data class Estadisticas(
    val librosPopulares: List<LibroPopular>,
    val librosValorados: List<LibroValorado>,
    val asistenciaPorMes: List<MesAsistencia>,
    val sociosFieles: List<SocioFiel>,
    val ocupacionMedia: Double?
)

@Serializable
data class LibroPopular(val titulo: String, val autor: String?, val inscripciones: Long)

@Serializable
data class LibroValorado(val titulo: String, val autor: String?, val media: Double)

@Serializable
data class MesAsistencia(val mes: String, val asistencias: Long, val faltas: Long)

@Serializable
data class SocioFiel(val nombre: String?, val apellidos: String?, val asistencias: Long)