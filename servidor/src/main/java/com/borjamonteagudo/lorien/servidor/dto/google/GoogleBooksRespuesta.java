package com.borjamonteagudo.lorien.servidor.dto.google;

import java.util.List;

/**
 * Respuesta de la API de Google Books
 */
public record GoogleBooksRespuesta(List<Item> items) {

    //Cada libro de la lista "items"
    public record Item(String id, VolumeInfo volumeInfo) {
    }

    //Los datos del libro
    public record VolumeInfo(String title, List<String> authors, String description,
                             List<Identificador> industryIdentifiers, ImageLinks imageLinks,
                             String language, String publisher, String publishedDate) {
    }

    //Un ISBN (ISBN_13 o ISBN_10) y número
    public record Identificador(String type, String identifier) {
    }

    //Las portadas
    public record ImageLinks(String thumbnail) {
    }
}
