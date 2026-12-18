package com.borjamonteagudo.lorien.servidor.repositorio;

import com.borjamonteagudo.lorien.servidor.dto.salida.EstadisticasDto;
import com.borjamonteagudo.lorien.servidor.modelo.EstadoInscripcion;
import com.borjamonteagudo.lorien.servidor.modelo.Evento;
import com.borjamonteagudo.lorien.servidor.modelo.Inscripcion;
import com.borjamonteagudo.lorien.servidor.modelo.Modalidad;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Consultas de agregación para las estadísticas
 * Todas miran solo eventos presenciales, terminados y no cancelados
 */
public interface EstadisticasRepositorio extends Repository<Inscripcion, Long> {

    /**
     * Libros con más inscripciones confirmadas (sumando todos los eventos del mismo libro)
     *
     * @param confirmada Estado de la inscripcion
     * @param presencial Modalidad del evento
     * @param ahora      Tiempo
     * @param pagina     Paginación
     * @return Lista de libros
     */
    @Query("""
            select new com.borjamonteagudo.lorien.servidor.dto.salida.EstadisticasDto$LibroPopular(
                l.titulo, l.autor, count(i))
            from Inscripcion i
            join i.evento e
            join e.libro l
            where i.estado = :confirmada
              and e.modalidad = :presencial
              and e.cancelado = false
              and e.fechaHoraFin < :ahora
            group by l.id, l.titulo, l.autor
            order by count(i) desc, l.titulo
            """)
    List<EstadisticasDto.LibroPopular> librosPopulares(@Param("confirmada") EstadoInscripcion confirmada,
                                                       @Param("presencial") Modalidad presencial,
                                                       @Param("ahora") LocalDateTime ahora,
                                                       Pageable pagina);

    /**
     * Libros con mejor media de puntuación
     *
     * @param presencial Modalidad del evento
     * @param ahora      Tiempo
     * @param pagina     Paginacion
     * @return Lista de libros con mejor media de puntiacion
     */
    @Query("""
            select new com.borjamonteagudo.lorien.servidor.dto.salida.EstadisticasDto$LibroValorado(
                l.titulo, l.autor, avg(i.puntuacion))
            from Inscripcion i
            join i.evento e
            join e.libro l
            where i.puntuacion is not null
              and e.modalidad = :presencial
              and e.cancelado = false
              and e.fechaHoraFin < :ahora
            group by l.id, l.titulo, l.autor
            order by avg(i.puntuacion) desc
            """)
    List<EstadisticasDto.LibroValorado> librosValorados(@Param("presencial") Modalidad presencial,
                                                        @Param("ahora") LocalDateTime ahora,
                                                        Pageable pagina);

    /**
     * Personas con más asistencias
     *
     * @param confirmada Estado de la inscripcion
     * @param presencial Modalidad del evento
     * @param ahora      Tiempo
     * @param pagina     Paginacion
     * @return Lista de socios con mas asistencias
     */
    @Query("""
            select new com.borjamonteagudo.lorien.servidor.dto.salida.EstadisticasDto$SocioFiel(
                u.nombre, u.apellidos, count(i))
            from Inscripcion i
            join i.evento e
            join i.usuario u
            where i.estado = :confirmada
              and i.asistio = true
              and e.modalidad = :presencial
              and e.cancelado = false
              and e.fechaHoraFin < :ahora
            group by u.id, u.nombre, u.apellidos
            order by count(i) desc
            """)
    List<EstadisticasDto.SocioFiel> sociosFieles(@Param("confirmada") EstadoInscripcion confirmada,
                                                 @Param("presencial") Modalidad presencial,
                                                 @Param("ahora") LocalDateTime ahora,
                                                 Pageable pagina);

    /**
     * Inscripciones confirmadas de eventos terminados desde una fecha (para asistencia y faltas por mes)
     * El reparto por meses se hace en el servicio
     *
     * @param confirmada Estado de inscripcion
     * @param presencial Modalidad del evento
     * @param ahora      Tiempo, momento actual
     * @param desde      Tiempo a contar desde
     * @return Lista de inscripciones
     */
    @Query("""
            select i
            from Inscripcion i
            join fetch i.evento e
            where i.estado = :confirmada
              and e.modalidad = :presencial
              and e.cancelado = false
              and e.fechaHoraFin < :ahora
              and e.fechaHoraInicio >= :desde
            """)
    List<Inscripcion> confirmadasDesde(@Param("confirmada") EstadoInscripcion confirmada,
                                       @Param("presencial") Modalidad presencial,
                                       @Param("ahora") LocalDateTime ahora,
                                       @Param("desde") LocalDateTime desde);

    /**
     * Eventos presenciales terminados y no cancelados (ocupación media)
     *
     * @param presencial Modalidad del evento
     * @param ahora      Tiempo
     * @return Lista de eventos presenciales terminados
     */
    @Query("""
            select e
            from Evento e
            where e.modalidad = :presencial
              and e.cancelado = false
              and e.fechaHoraFin < :ahora
            """)
    List<Evento> eventosRematados(@Param("presencial") Modalidad presencial,
                                  @Param("ahora") LocalDateTime ahora);
}