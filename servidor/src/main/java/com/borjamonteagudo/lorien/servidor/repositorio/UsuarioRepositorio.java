package com.borjamonteagudo.lorien.servidor.repositorio;

import com.borjamonteagudo.lorien.servidor.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio de la entidad Usuario
 */
public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {
    //Consulta si el email existe
    boolean existsByEmail(String email);

    //Busca un email en la base de datos por email
    Optional<Usuario> findByEmail(String email);

    //Comprueba si un id distinto(otra persoan) usa ese correo (alguien con ese correo que no sea su "dueño"-id)
    boolean existsByEmailAndIdNot(String email, Long id);
}
