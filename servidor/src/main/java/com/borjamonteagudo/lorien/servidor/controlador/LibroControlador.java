package com.borjamonteagudo.lorien.servidor.controlador;

import com.borjamonteagudo.lorien.servidor.dto.entrada.LibroEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.LibroDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.LibroGoogleDto;
import com.borjamonteagudo.lorien.servidor.service.LibroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * COntroller de libros
 */
@RestController
@RequestMapping("/api/libros")
public class LibroControlador {

    private final LibroService libroService;

    public LibroControlador(LibroService libroService) {
        this.libroService = libroService;
    }

    /**
     * Método que devuelve listado de libros ordenados por nombre
     *
     * @return Lista de libros
     */
    @GetMapping
    public ResponseEntity<List<LibroDto>> mostrarLibros() {
        return ResponseEntity.status(HttpStatus.OK).body(libroService.listarLibros());
    }

    /**
     * Busca libros en Google Books
     *
     * @param q Texto a buscar
     * @return Libros encontrados
     */
    @GetMapping("/buscar")
    public ResponseEntity<List<LibroGoogleDto>> buscarEnGoogle(@RequestParam String q) {
        return ResponseEntity.status(HttpStatus.OK).body(libroService.buscarEnGoogle(q));
    }

    /**
     * Guarda el libro elegido en Google Books,o devuelve el que ya estaba en BD
     *
     * @param datos Libro elegido
     * @return El libro con su id
     */
    @PostMapping
    public ResponseEntity<LibroDto> guardar(@Valid @RequestBody LibroEntradaDto datos) {
        return ResponseEntity.status(HttpStatus.OK).body(libroService.guardar(datos));
    }
}
