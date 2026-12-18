package com.borjamonteagudo.lorien.servidor.dto.salida;

import java.time.LocalDateTime;

/**
 * DTO para los errores de las excepciones
 */
public class ErrorDto {

    private final int estado;

    private final String mensaje;

    private final LocalDateTime fecha;

    public ErrorDto(int estado, String mensaje) {
        this.estado = estado;
        this.mensaje = mensaje;
        this.fecha = LocalDateTime.now();
    }

    public int getEstado() {
        return estado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
