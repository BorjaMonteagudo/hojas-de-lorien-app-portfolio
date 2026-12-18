package com.borjamonteagudo.lorien.servidor.repositorio;

import com.borjamonteagudo.lorien.servidor.modelo.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio de la clase libro
 */
public interface LibroRepositorio extends JpaRepository<Libro, Long> {
    //Busca en la base de datos por el id de google books
    Optional<Libro> findByGoogleBooksId(String googleBooksid);
}
