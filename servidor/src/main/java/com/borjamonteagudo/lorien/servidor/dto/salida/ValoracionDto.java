package com.borjamonteagudo.lorien.servidor.dto.salida;

import com.borjamonteagudo.lorien.servidor.modelo.Inscripcion;
import com.borjamonteagudo.lorien.servidor.modelo.Usuario;

import java.time.LocalDateTime;

/**
 * Valoración de un evento de un usuario
 */
public class ValoracionDto {
    private final Long id;
    private final String nombre;
    private final String apellidos;
    private final Integer puntuacion;
    private final String comentario;
    private final LocalDateTime fechaValoracion;

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public Integer getPuntuacion() {
        return puntuacion;
    }

    public String getComentario() {
        return comentario;
    }

    public LocalDateTime getFechaValoracion() {
        return fechaValoracion;
    }

    public ValoracionDto(Inscripcion inscripcion) {
        this.id = inscripcion.getId();
        this.puntuacion = inscripcion.getPuntuacion();
        this.comentario = inscripcion.getComentario();
        this.fechaValoracion = inscripcion.getFechaValoracion();

        //Si borró su cuenta, la valoración se queda pero sin nombre
        Usuario usuario = inscripcion.getUsuario();
        if (usuario != null) {
            this.nombre = usuario.getNombre();
            this.apellidos = usuario.getApellidos();
        } else {
            this.nombre = null;
            this.apellidos = null;
        }
    }
}