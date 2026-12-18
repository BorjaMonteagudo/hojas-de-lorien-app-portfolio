package com.borjamonteagudo.lorien.servidor.repositorio;

import com.borjamonteagudo.lorien.servidor.modelo.Libro;
import com.borjamonteagudo.lorien.servidor.modelo.ListaDeseos;
import com.borjamonteagudo.lorien.servidor.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de la entidad Lista de deseos
 */
public interface ListaDeseosRepositorio extends JpaRepository<ListaDeseos, Long> {
    /**
     * Usuario ya tiene el libro
     */
    boolean existsByLibroAndUsuario(Libro libro, Usuario usuario);

    /**
     * Lista de una persona, lo último añadido primero
     */
    List<ListaDeseos> findByUsuarioIdOrderByFechaAgregadoDesc(Long usuarioId);

    /**
     * Busca el deseo solo si es de esa persona
     */
    Optional<ListaDeseos> findByIdAndUsuarioId(Long id, Long usuarioId);

    /**
     * Borra toda la lista de una persona
     */
    void deleteByUsuarioId(Long usuarioId);
}
