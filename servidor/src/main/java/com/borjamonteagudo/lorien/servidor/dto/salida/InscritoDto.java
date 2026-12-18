package com.borjamonteagudo.lorien.servidor.dto.salida;

import com.borjamonteagudo.lorien.servidor.modelo.EstadoInscripcion;
import com.borjamonteagudo.lorien.servidor.modelo.Inscripcion;
import com.borjamonteagudo.lorien.servidor.modelo.Usuario;

import java.time.LocalDateTime;

/**
 * Una persona inscrita en un evento
 * Si la persona borro su cuenta, los datos personales van a null.
 */
public class InscritoDto {

    private final Long id;

    private final String nombre;

    private final String apellidos;

    private final String email;

    private final String telefono;

    private final EstadoInscripcion estado;

    private final LocalDateTime fechaInscripcion;

    private final boolean asistio;

    private final boolean pagado;

    public InscritoDto(Inscripcion inscripcion) {
        this.id = inscripcion.getId();

        //Si la persona borro su cuenta, la inscripcion queda sin usuario (anonimizada)
        Usuario usuario = inscripcion.getUsuario();
        if (usuario != null) {
            this.nombre = usuario.getNombre();
            this.apellidos = usuario.getApellidos();
            this.email = usuario.getEmail();
            this.telefono = usuario.getTelefono();
        } else {
            this.nombre = null;
            this.apellidos = null;
            this.email = null;
            this.telefono = null;
        }

        this.estado = inscripcion.getEstado();
        this.fechaInscripcion = inscripcion.getFechaInscripcion();
        this.asistio = inscripcion.isAsistio();
        this.pagado = inscripcion.isPagado();
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public EstadoInscripcion getEstado() {
        return estado;
    }

    public LocalDateTime getFechaInscripcion() {
        return fechaInscripcion;
    }

    public boolean isAsistio() {
        return asistio;
    }

    public boolean isPagado() {
        return pagado;
    }
}
