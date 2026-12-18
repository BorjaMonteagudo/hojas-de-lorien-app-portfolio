package com.borjamonteagudo.lorien.servidor.service;

import com.borjamonteagudo.lorien.servidor.dto.entrada.LibroEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.LibroDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.LibroGoogleDto;
import com.borjamonteagudo.lorien.servidor.externo.GoogleBooksConector;
import com.borjamonteagudo.lorien.servidor.modelo.Libro;
import com.borjamonteagudo.lorien.servidor.repositorio.LibroRepositorio;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service de libro listar, buscar en Google Books y guardar
 */
@Service
public class LibroService {
    private final LibroRepositorio libroRepositorio;
    private final GoogleBooksConector googleBooksConector;

    public LibroService(LibroRepositorio libroRepositorio, GoogleBooksConector googleBooksConector) {
        this.libroRepositorio = libroRepositorio;
        this.googleBooksConector = googleBooksConector;
    }

    /**
     * Método que muestra todos los libros ordenados por titulo
     *
     * @return Lista de libros con formato DTO de salida
     */
    @Transactional(readOnly = true)
    public List<LibroDto> listarLibros() {
        return libroRepositorio.findAll(Sort.by("titulo"))
                .stream()
                .map(LibroDto::new)
                .toList();
    }

    /**
     * Busca libros en google books
     *
     * @param texto Libro a buscar
     * @return Libros de Google Books o si el texto esta vacía o no se escribe nada
     */
    public List<LibroGoogleDto> buscarEnGoogle(String texto) {
        if (texto == null || texto.isBlank()) return List.of();
        return googleBooksConector.buscar(texto.trim());
    }

    /**
     * Devuelve el libro de la base de datos y si no estaba lo guarda.
     *
     * @param datos Libro elegido de Google Books
     * @return Libro
     */
    @Transactional
    public Libro obtenerOGuardar(LibroEntradaDto datos) {
        return libroRepositorio.findByGoogleBooksId(datos.getGoogleBooksId())
                .orElseGet(() -> libroRepositorio.save(new Libro(
                        datos.getGoogleBooksId(),
                        datos.getIsbn(),
                        datos.getTitulo(),
                        datos.getAutor(),
                        datos.getPortadaUrl(),
                        datos.getSinopsis()
                )));
    }

    /**
     * Guarda el libro elegido de Google Books, si ya estaba guardado devuelve el que había
     *
     * @param datos Libro elegido
     * @return Libro guardado
     */
    @Transactional
    public LibroDto guardar(LibroEntradaDto datos) {
        return new LibroDto(obtenerOGuardar(datos));
    }
}
