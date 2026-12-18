package com.borjamonteagudo.lorien.servidor.dto.salida;

import com.borjamonteagudo.lorien.servidor.modelo.Evento;
import com.borjamonteagudo.lorien.servidor.modelo.Modalidad;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Dto de la entidad Evento
 */
public class EventoDto {

    private final Long id;
    private final String titulo;
    private final String descripcion;
    private final LocalDateTime fechaHoraInicio;
    private final LocalDateTime fechaHoraFin;
    private final Modalidad modalidad;
    private final String urlExterna;
    private final Integer aforo;
    private final BigDecimal precio;
    private final CategoriaDto categoria;
    private final LibroDto libro;
    private final boolean cancelado;
    private final Integer plazasLibres;

    /**
     * Evento que no calcula plazas libres
     *
     * @param evento Entidad evento
     */
    public EventoDto(Evento evento) {
        this(evento, null);
    }

    /**
     * Constructor eventoDTO calculando plazas libres del evento
     *
     * @param evento       Evento
     * @param plazasLibres Plazas libres del evento
     */
    public EventoDto(Evento evento, Integer plazasLibres) {
        this.id = evento.getId();
        this.titulo = evento.getTitulo();
        this.descripcion = evento.getDescripcion();
        this.fechaHoraInicio = evento.getFechaHoraInicio();
        this.fechaHoraFin = evento.getFechaHoraFin();
        this.modalidad = evento.getModalidad();
        this.urlExterna = evento.getUrlExterna();
        this.aforo = evento.getAforo();
        this.precio = evento.getPrecio();
        this.categoria = new CategoriaDto(evento.getCategoria());

        if (evento.getLibro() != null) {
            this.libro = new LibroDto(evento.getLibro());
        } else {
            this.libro = null;
        }
        this.cancelado = evento.isCancelado();
        this.plazasLibres = plazasLibres;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDateTime getFechaHoraInicio() {
        return fechaHoraInicio;
    }

    public LocalDateTime getFechaHoraFin() {
        return fechaHoraFin;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public String getUrlExterna() {
        return urlExterna;
    }

    public Integer getAforo() {
        return aforo;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public CategoriaDto getCategoria() {
        return categoria;
    }

    public LibroDto getLibro() {
        return libro;
    }

    public boolean isCancelado() {
        return cancelado;
    }

    public Integer getPlazasLibres() {
        return plazasLibres;
    }
}
