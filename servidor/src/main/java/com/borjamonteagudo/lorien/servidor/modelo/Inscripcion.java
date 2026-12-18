package com.borjamonteagudo.lorien.servidor.modelo;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entidad Inscripcion
 */
@Entity
@Table(name = "inscripcion", uniqueConstraints = {
        @UniqueConstraint(name = "uk_inscripcion_usuario_evento", columnNames = {"usuario_id", "evento_id"})
},
        check = {
                @CheckConstraint(name = "ck_inscripcion_puntuacion",
                        constraint = "puntuacion is null or puntuacion between 1 and 5")
        })
public class Inscripcion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id") //opcional, si borran su cuenta puede quedar nulo
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @Enumerated(EnumType.STRING)
    @Column(length = 15, nullable = false)
    private EstadoInscripcion estado;

    @Column(nullable = false)
    private LocalDateTime fechaInscripcion;

    @Column(nullable = false)
    private boolean asistio;

    @Column(nullable = false)
    private boolean pagado;


    private Integer puntuacion;

    @Column(columnDefinition = "text")
    private String comentario;

    private LocalDateTime fechaValoracion;

    public Inscripcion() {

    }

    public Inscripcion(Usuario usuario, Evento evento, EstadoInscripcion estado) {
        this.usuario = usuario;
        this.evento = evento;
        this.estado = estado;
        this.fechaInscripcion = LocalDateTime.now();
        this.asistio = true;
        this.pagado = false;
    }

    public Long getId() {
        return id;
    }


    public Usuario getUsuario() {
        return usuario;
    }


    public Evento getEvento() {
        return evento;
    }


    public EstadoInscripcion getEstado() {
        return estado;
    }

    public void setEstado(EstadoInscripcion estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaInscripcion() {
        return fechaInscripcion;
    }

    public boolean isAsistio() {
        return asistio;
    }

    public void setAsistio(boolean asistio) {
        this.asistio = asistio;
    }

    public boolean isPagado() {
        return pagado;
    }

    public void setPagado(boolean pagado) {
        this.pagado = pagado;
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


    /**
     * Método que se usa para dejar una puntuacion y un comentario
     *
     * @param puntuacion Puntuacion otorgada
     * @param comentario Comentario
     */
    public void valorar(int puntuacion, String comentario) {
        this.puntuacion = puntuacion;
        this.comentario = comentario;
        this.fechaValoracion = LocalDateTime.now();
    }

    /**
     * Método que pone a usuario a null en los casos que un usuario borre su cuenta
     */
    public void anonimizar() {
        this.usuario = null;
    }

    /**
     * Reactiva una inscripcion cancelada
     *
     * @param estado CONFIRMADO o LISTA_ESPERA
     */
    public void reinscribirse(EstadoInscripcion estado) {
        this.estado = estado;
        this.fechaInscripcion = LocalDateTime.now();
        this.pagado = false;
    }
}
