package com.borjamonteagudo.lorien.servidor.dto.entrada;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dto de entrada de libro, (cliente/librero manda un post para guardar un libro ex.)
 */
public class LibroEntradaDto {
    @NotBlank(message = "El id de Google Books es obligatorio")
    @Size(max = 40, message = "El id de Google Books debe tener un máximo de 40 caracteres")
    private String googleBooksId;

    @Size(max = 13, message = "El ISBN debe tener un máximo de 13 caracteres")
    private String isbn;

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 255, message = "El título debe tener un máximo de 255 caracteres")
    private String titulo;

    @Size(max = 255, message = "El autor debe tener un máximo de 255 caracteres")
    private String autor;

    @Size(max = 500, message = "La portada debe tener un máximo de 500 caracteres")
    private String portadaUrl;

    private String sinopsis;

    public LibroEntradaDto() {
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
