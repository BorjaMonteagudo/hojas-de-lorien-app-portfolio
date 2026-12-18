package com.borjamonteagudo.lorien.servidor.modelo;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Entidad DiarioLectura
 */
@Entity
@Table(name = "diario_lectura")
public class DiarioLectura {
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
    private LocalDate fechaLectura;
    @Column(columnDefinition = "text")
    private String notas;

    public DiarioLectura() {
    }

    public DiarioLectura(Usuario usuario, Libro libro, LocalDate fechaLectura, String notas) {
        this.usuario = usuario;
        this.libro = libro;
        this.fechaLectura = fechaLectura;
        this.notas = notas;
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

    public void setLibro(Libro libro) {
        this.libro = libro;
    }

    public LocalDate getFechaLectura() {
        return fechaLectura;
    }

    public void setFechaLectura(LocalDate fechaLectura) {
        this.fechaLectura = fechaLectura;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }
}
