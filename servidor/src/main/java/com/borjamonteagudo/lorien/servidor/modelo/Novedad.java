package com.borjamonteagudo.lorien.servidor.modelo;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "novedad")
public class Novedad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150)
    private String titulo;
    @Column(columnDefinition = "text")
    private String texto;
    @Column(length = 500)
    private String url;
    @Column(nullable = false)
    private LocalDateTime fechaPublicacion;

    public Novedad() {
    }

    public Novedad(String titulo, String texto, String url) {
        this.titulo = titulo;
        this.texto = texto;
        this.url = url;
        this.fechaPublicacion = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }


    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public LocalDateTime getFechaPublicacion() {
        return fechaPublicacion;
    }


}
