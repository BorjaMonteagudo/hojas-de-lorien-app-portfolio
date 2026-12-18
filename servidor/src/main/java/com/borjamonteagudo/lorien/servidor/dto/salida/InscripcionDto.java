package com.borjamonteagudo.lorien.servidor.dto.salida;

import com.borjamonteagudo.lorien.servidor.modelo.EstadoInscripcion;
import com.borjamonteagudo.lorien.servidor.modelo.Inscripcion;

import java.time.LocalDateTime;

/**
 * DTO de la inscripcion, datos que devolvemos al cliente
 */
public class InscripcionDto {

    private final Long id;

    private final EstadoInscripcion estado;

    private final LocalDateTime fechaInscripcion;

    private final EventoDto evento;

    private final boolean asistio;

    private final boolean pagado;

    private final Integer posicionEspera;
    private final Integer puntuacion;

    private final String comentario;

    public InscripcionDto(Inscripcion inscripcion) {
        this(inscripcion, null);
    }

    public InscripcionDto(Inscripcion inscripcion, Integer posicionEspera) {
        this.id = inscripcion.getId();
        this.estado = inscripcion.getEstado();
        this.fechaInscripcion = inscripcion.getFechaInscripcion();
        this.asistio = inscripcion.isAsistio();
        this.pagado = inscripcion.isPagado();
        this.posicionEspera = posicionEspera;
        this.evento = new EventoDto(inscripcion.getEvento());
        this.puntuacion = inscripcion.getPuntuacion();
        this.comentario = inscripcion.getComentario();
    }

    public Long getId() {
        return id;
    }

    public EstadoInscripcion getEstado() {
        return estado;
    }

    public LocalDateTime getFechaInscripcion() {
        return fechaInscripcion;
    }

    public EventoDto getEvento() {
        return evento;
    }

    public boolean isAsistio() {
        return asistio;
    }

    public boolean isPagado() {
        return pagado;
    }

    public Integer getPosicionEspera() {
        return posicionEspera;
    }

    public Integer getPuntuacion() {
        return puntuacion;
    }

    public String getComentario() {
        return comentario;
    }
}
