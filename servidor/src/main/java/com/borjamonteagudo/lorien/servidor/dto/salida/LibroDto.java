package com.borjamonteagudo.lorien.servidor.dto.salida;

import com.borjamonteagudo.lorien.servidor.modelo.Libro;

/**
 * Dto de la entidad libro
 */
public class LibroDto {
    private final Long id;
    private final String titulo;
    private final String autor;
    private final String portadaUrl;
    private final String sinopsis;
    private final String isbn;
    private final String googleBooksId;


    public LibroDto(Libro libro) {
        this.id = libro.getId();
        this.titulo = libro.getTitulo();
        this.autor = libro.getAutor();
        this.portadaUrl = libro.getPortadaUrl();
        this.sinopsis = libro.getSinopsis();
        this.isbn = libro.getIsbn();
        this.googleBooksId = libro.getGoogleBooksId();
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getPortadaUrl() {
        return portadaUrl;
    }

    public String getSinopsis() {
        return sinopsis;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getGoogleBooksId() {
        return googleBooksId;
    }
}
