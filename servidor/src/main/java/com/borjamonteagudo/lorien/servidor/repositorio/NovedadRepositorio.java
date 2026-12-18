package com.borjamonteagudo.lorien.servidor.repositorio;

import com.borjamonteagudo.lorien.servidor.modelo.Novedad;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de la entidad Novedad
 */
public interface NovedadRepositorio extends JpaRepository<Novedad,Long> {
}
