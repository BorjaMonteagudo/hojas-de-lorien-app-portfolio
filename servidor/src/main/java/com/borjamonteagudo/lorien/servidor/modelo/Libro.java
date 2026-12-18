package com.borjamonteagudo.lorien.servidor.modelo;

import jakarta.persistence.*;

/**
 * Entidad Libro
 */
@Entity
@Table(name = "libro")
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false, length = 40)
    private String googleBooksId;
    @Column(length = 13)
    private String isbn;
    @Column(nullable = false)
    private String titulo;

    private String autor;
    @Column(length = 500)
    private String portadaUrl;
    @Column(columnDefinition = "text")
    private String sinopsis;

    public Libro() {
    }

    public Libro(String googleBooksId, String isbn, String titulo, String autor, String portadaUrl, String sinopsis) {
        this.googleBooksId = googleBooksId;
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.portadaUrl = portadaUrl;
        this.sinopsis = sinopsis;
    }

    public Long getId() {
        return id;
    }


    public String getGoogleBooksId() {
        return googleBooksId;
    }

    public void setGoogleBooksId(String googleBooksId) {
        this.googleBooksId = googleBooksId;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getPortadaUrl() {
        return portadaUrl;
    }

    public void setPortadaUrl(String portadaUrl) {
        this.portadaUrl = portadaUrl;
    }

    public String getSinopsis() {
        return sinopsis;
    }

    public void setSinopsis(String sinopsis) {
        this.sinopsis = sinopsis;
    }
}
