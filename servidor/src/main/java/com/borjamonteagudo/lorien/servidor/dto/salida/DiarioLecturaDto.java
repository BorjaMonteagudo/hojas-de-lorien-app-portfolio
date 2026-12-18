package com.borjamonteagudo.lorien.servidor.dto.salida;

import com.borjamonteagudo.lorien.servidor.modelo.DiarioLectura;

import java.time.LocalDate;

/**
 * Diario lectura dto
 */
public class DiarioLecturaDto {
    private final Long id;
    private final LibroDto libro;
    private final LocalDate fechaLectura;
    private final String notas;

    public DiarioLecturaDto(DiarioLectura lectura) {
        this.id = lectura.getId();
        this.libro = new LibroDto(lectura.getLibro());
        this.fechaLectura = lectura.getFechaLectura();
        this.notas = lectura.getNotas();
    }

    public Long getId() {
        return id;
    }

    public LibroDto getLibro() {
        return libro;
    }

    public LocalDate getFechaLectura() {
        return fechaLectura;
    }

    public String getNotas() {
        return notas;
    }
}