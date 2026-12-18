package com.borjamonteagudo.lorien.servidor.dto.salida;

import com.borjamonteagudo.lorien.servidor.modelo.ListaDeseos;

import java.time.LocalDateTime;

/**
 * Libro de la lista de deseos dto salida
 */
public class ListaDeseosDto {
    private final Long id;
    private final LibroDto libro;
    private final LocalDateTime fechaAgregado;

    public ListaDeseosDto(ListaDeseos deseo) {
        this.id = deseo.getId();
        this.libro = new LibroDto(deseo.getLibro());
        this.fechaAgregado = deseo.getFechaAgregado();
    }

    public Long getId() {
        return id;
    }

    public LibroDto getLibro() {
        return libro;
    }

    public LocalDateTime getFechaAgregado() {
        return fechaAgregado;
    }
}
