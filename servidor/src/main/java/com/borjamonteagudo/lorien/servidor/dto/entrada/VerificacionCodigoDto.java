package com.borjamonteagudo.lorien.servidor.dto.entrada;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Correo y codigo
 */
public class VerificacionCodigoDto {
    @NotBlank
    @Email
    private String email;
    @NotBlank
    @Pattern(regexp = "\\d{6}", message = "O código ten 6 díxitos")
    private String codigo;

    public VerificacionCodigoDto() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
}
