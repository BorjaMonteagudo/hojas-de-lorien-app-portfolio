package com.borjamonteagudo.lorien.servidor.dto.entrada;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

/**
 * Novedad dto entrada, datos para crear o modificar una novedad
 */
public class NovedadEntradaDto {
    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150, message = "El título no puede tener más de 150 caracteres")
    private String titulo;

    private String texto;

    @Size(max = 500, message = "El enlace no puede tener más de 500 caracteres")
    @URL(message = "El enlace no tiene formato válido")
    private String url;

    public NovedadEntradaDto() {
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}