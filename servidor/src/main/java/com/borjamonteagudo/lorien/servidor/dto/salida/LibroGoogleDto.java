package com.borjamonteagudo.lorien.servidor.dto.salida;

import com.borjamonteagudo.lorien.servidor.dto.google.GoogleBooksRespuesta;

import java.util.List;

/**
 * Dto de salida de los libros (google books)
 */
public class LibroGoogleDto {
    private final String googleBooksId;
    private final String isbn;
    private final String titulo;
    private final String autor;
    private final String portadaUrl;
    private final String sinopsis;
    private final String editorial;
    private final String ano;
    private final String idioma;

    public LibroGoogleDto(GoogleBooksRespuesta.Item item) {
        GoogleBooksRespuesta.VolumeInfo info = item.volumeInfo();
        this.googleBooksId = item.id();
        this.titulo = info.title();
        this.autor = info.authors() == null ? null : String.join(", ", info.authors());
        this.sinopsis = info.description();
        this.isbn = buscarIsbn13(info.industryIdentifiers());
        this.portadaUrl = (info.imageLinks() == null || info.imageLinks().thumbnail() == null) ? null
                : info.imageLinks().thumbnail().replace("http://", "https://"); //Render usa https
        this.editorial = info.publisher();
        this.ano = (info.publishedDate() == null || info.publishedDate().length() < 4) ? null
                : info.publishedDate().substring(0, 4);
        this.idioma = info.language();
    }

    //Devuelve el ISBN de 13 cifras, o null si Google no lo trae
    private static String buscarIsbn13(List<GoogleBooksRespuesta.Identificador> identificadores) {
        if (identificadores == null) return null;
        return identificadores.stream()
                .filter(i -> "ISBN_13".equals(i.type()))
                .map(GoogleBooksRespuesta.Identificador::identifier)
                .findFirst()
                .orElse(null);
    }

    public String getGoogleBooksId() {
        return googleBooksId;
    }

    public String getIsbn() {
        return isbn;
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

    public String getEditorial() {
        return editorial;
    }

    public String getAno() {
        return ano;
    }

    public String getIdioma() {
        return idioma;
    }
}
