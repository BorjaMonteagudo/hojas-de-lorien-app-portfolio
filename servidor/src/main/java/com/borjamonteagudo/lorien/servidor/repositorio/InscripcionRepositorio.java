package com.borjamonteagudo.lorien.servidor.repositorio;

import com.borjamonteagudo.lorien.servidor.modelo.EstadoInscripcion;
import com.borjamonteagudo.lorien.servidor.modelo.Inscripcion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de la entidad Inscripciton
 */
public interface InscripcionRepositorio extends JpaRepository<Inscripcion, Long> {
    //Cuanta cuantas plazas hay ya segun estado
    long countByEventoIdAndEstado(Long eventoId, EstadoInscripcion estado);

    //Consulta usuario ya tiene inscripcion en el evento
    Optional<Inscripcion> findByUsuarioIdAndEventoId(Long usuarioId, Long eventoId);

    //Primera persona de la lista de espera
    Optional<Inscripcion> findFirstByEventoIdAndEstadoOrderByFechaInscripcionAsc(Long eventoId, EstadoInscripcion estado);

    //Inscripciones de un usuario menos las de un estado (las canceladas), por fecha del evento
    List<Inscripcion> findByUsuarioIdAndEstadoNotOrderByEventoFechaHoraInicioAsc(Long usuarioId, EstadoInscripcion estado);

    //Cuantas personas de un evento, en un estado, se apuntaron antes de una fecha (para la posicion en la lista de espera)
    long countByEventoIdAndEstadoAndFechaInscripcionBefore(Long eventoId, EstadoInscripcion estado, LocalDateTime fecha);

    boolean existsByEventoIdAndEstadoNot(Long eventoId, EstadoInscripcion estado);

    //Inscripciones de un evento en un estado, de la mas antigua a la mas nueva
    List<Inscripcion> findByEventoIdAndEstadoOrderByFechaInscripcionAsc(Long eventoId, EstadoInscripcion estado);

    //Borra todas las inscripciones de un evento (solo se usa al eliminarlo, cuando ya solo quedan canceladas)
    void deleteByEventoId(Long eventoId);

    //Inscripciones de un evento en un estado, de la mas nueva a la mas antigua, para uso en caso de que
    //al modificar un evento se bajo el aforo
    List<Inscripcion> findByEventoIdAndEstadoOrderByFechaInscripcionDesc(Long eventoId, EstadoInscripcion estado);

    //Valoraciones de un evento (las que tienen puntuación), de la más antigua a la más nueva
    List<Inscripcion> findByEventoIdAndPuntuacionIsNotNullOrderByFechaValoracionAsc(Long eventoId);

    //Todas las incripciones de una persona, pasadas y futuras
    List<Inscripcion> findByUsuarioId(Long usuarioId);
}
