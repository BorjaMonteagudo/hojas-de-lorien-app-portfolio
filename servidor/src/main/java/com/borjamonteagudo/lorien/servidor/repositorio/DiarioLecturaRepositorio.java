package com.borjamonteagudo.lorien.servidor.repositorio;

import com.borjamonteagudo.lorien.servidor.modelo.DiarioLectura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio entidad DiarioLectura
 */
public interface DiarioLecturaRepositorio extends JpaRepository<DiarioLectura, Long> {
    /**
     * Diario de una persona, lo leído más reciente primero
     */
    List<DiarioLectura> findByUsuarioIdOrderByFechaLecturaDesc(Long usuarioId);

    /**s
     * Busca la lectura solo si es de esa persona
     */
    Optional<DiarioLectura> findByIdAndUsuarioId(Long id, Long usuarioId);

    /**
     * Borra todo el diario de una persona
     */
    void deleteByUsuarioId(Long usuarioId);
}
