package com.borjamonteagudo.lorien.servidor.dto.salida;

import java.util.List;

/**
 * Estadísticas de gestión
 *
 * @param librosPopulares  top de libros por inscripciones confirmadas
 * @param librosValorados  top de libros por media de puntuaciones
 * @param asistenciaPorMes asistencias y faltas de los últimos 6 meses
 * @param sociosFieles     top de personas por número de asistencias
 * @param ocupacionMedia   media de (confirmadas / aforo) entre 0 y 1, o null si no hay eventos
 */
public record EstadisticasDto(
        List<LibroPopular> librosPopulares,
        List<LibroValorado> librosValorados,
        List<MesAsistencia> asistenciaPorMes,
        List<SocioFiel> sociosFieles,
        Double ocupacionMedia
) {
    /**
     * Un libro con su número de inscripciones confirmadas
     */
    public record LibroPopular(String titulo, String autor, long inscripciones) {
    }

    /**
     * Un libro con la media de sus valoraciones
     */
    public record LibroValorado(String titulo, String autor, double media) {
    }

    /**
     * Un mes con sus asistencias y faltas
     */
    public record MesAsistencia(String mes, long asistencias, long faltas) {
    }

    /**
     * Una persona con su número de asistencias
     */
    public record SocioFiel(String nombre, String apellidos, long asistencias) {
    }
}