package com.borjamonteagudo.lorien.servidor.dto.entrada;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * El correo
 */
public class SolicitudCodigoDto {
    @NotBlank(message = "Escribe o correo")
    @Email(message = "O correo non é válido")
    private String email;

    public SolicitudCodigoDto() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}