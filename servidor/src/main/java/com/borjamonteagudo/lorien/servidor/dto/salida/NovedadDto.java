package com.borjamonteagudo.lorien.servidor.dto.salida;

import com.borjamonteagudo.lorien.servidor.modelo.Novedad;

import java.time.LocalDateTime;

/**
 * Novedad Dto salida
 */
public class NovedadDto {
    private final Long id;
    private final String titulo;
    private final String texto;
    private final String url;
    private final LocalDateTime fechaPublicacion;

    public NovedadDto(Novedad novedad) {
        this.id = novedad.getId();
        this.titulo = novedad.getTitulo();
        this.texto = novedad.getTexto();
        this.url = novedad.getUrl();
        this.fechaPublicacion = novedad.getFechaPublicacion();
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getTexto() {
        return texto;
    }

    public String getUrl() {
        return url;
    }

    public LocalDateTime getFechaPublicacion() {
        return fechaPublicacion;
    }
}