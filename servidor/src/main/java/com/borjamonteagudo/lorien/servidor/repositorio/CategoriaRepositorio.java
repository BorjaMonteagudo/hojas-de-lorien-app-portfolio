package com.borjamonteagudo.lorien.servidor.repositorio;

import com.borjamonteagudo.lorien.servidor.modelo.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Interfaz que implementa JPARepository que nos da CRUB básicos.
 */
public interface CategoriaRepositorio extends JpaRepository<Categoria, Long> {

    //Consulta por nombre en minusculas todo
    boolean existsByNombreIgnoreCase(String nombre);
    //Comprobamos al editar una categoria si existe otra con ese nombre sin contar la misma que editamos
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
