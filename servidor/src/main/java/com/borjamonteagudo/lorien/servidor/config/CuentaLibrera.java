package com.borjamonteagudo.lorien.servidor.config;

import com.borjamonteagudo.lorien.servidor.modelo.Rol;
import com.borjamonteagudo.lorien.servidor.modelo.Usuario;
import com.borjamonteagudo.lorien.servidor.repositorio.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea la cuenta de la librera al arrancar el servidor si no existe.
 * Correo y contraseña se leen de variables de entorno
 */
@Component
public class CuentaLibrera implements CommandLineRunner {

    private final UsuarioRepositorio usuarioRepositorio;

    private final PasswordEncoder passwordEncoder;

    private final String email;

    private final String contrasena;

    public CuentaLibrera(UsuarioRepositorio usuarioRepositorio, PasswordEncoder passwordEncoder,
                         @Value("${lorien.librera.email}") String email, @Value("${lorien.librera.contrasena}") String contrasena) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.passwordEncoder = passwordEncoder;
        this.email = email.toLowerCase();
        this.contrasena = contrasena;
    }

    @Override
    public void run(String... args) throws Exception {
        if (usuarioRepositorio.existsByEmail(email)) {
            return;
        }

        Usuario librera = new Usuario("Maruxa", "Lema", email, null, passwordEncoder.encode(contrasena), Rol.LIBRERA);

        usuarioRepositorio.save(librera);
    }
}
