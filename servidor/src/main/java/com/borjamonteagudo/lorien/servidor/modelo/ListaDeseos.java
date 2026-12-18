package com.borjamonteagudo.lorien.servidor.modelo;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entidad Lista de deseos
 */
@Entity
@Table(name = "lista_deseos", uniqueConstraints = {
        @UniqueConstraint(name = "uk_lista_deseos_usuario_libro",
                columnNames = {"usuario_id", "libro_id"})
})
public class ListaDeseos {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "libro_id", nullable = false)
    private Libro libro;
    @Column(nullable = false)
    private LocalDateTime fechaAgregado;

    public ListaDeseos() {
    }

    public ListaDeseos(Usuario usuario, Libro libro) {
        this.usuario = usuario;
        this.libro = libro;
        this.fechaAgregado = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }


    public Libro getLibro() {
        return libro;
    }


    public LocalDateTime getFechaAgregado() {
        return fechaAgregado;
    }
}
