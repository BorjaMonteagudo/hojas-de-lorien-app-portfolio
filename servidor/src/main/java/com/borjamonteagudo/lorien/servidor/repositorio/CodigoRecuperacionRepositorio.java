package com.borjamonteagudo.lorien.servidor.repositorio;

import com.borjamonteagudo.lorien.servidor.modelo.CodigoRecuperacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de Codigo de recuperacion
 */
public interface CodigoRecuperacionRepositorio extends JpaRepository<CodigoRecuperacion, Long> {
    /**
     * Códigos sin usar de una persona (para anularlos al pedir uno nuevo)
     */
    List<CodigoRecuperacion> findByUsuarioIdAndUsadoFalse(Long usuarioId);

    /**
     * El último código sin usar de una persona
     */
    Optional<CodigoRecuperacion> findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(Long usuarioId);

    /**
     * Borra todos sus códigos (al eliminar la cuenta)
     */
    void deleteByUsuarioId(Long usuarioId);
}
