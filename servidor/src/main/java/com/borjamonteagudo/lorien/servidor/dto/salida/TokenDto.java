package com.borjamonteagudo.lorien.servidor.dto.salida;

import com.borjamonteagudo.lorien.servidor.modelo.Usuario;

/**
 * DTO de respuesta al cliente
 */
public class TokenDto {

    private final String token;

    private final UsuarioDto usuario;

    public TokenDto(String token, Usuario usuario) {
        this.token = token;
        this.usuario = new UsuarioDto(usuario);
    }

    public String getToken() {
        return token;
    }

    public UsuarioDto getUsuario() {
        return usuario;
    }
}


