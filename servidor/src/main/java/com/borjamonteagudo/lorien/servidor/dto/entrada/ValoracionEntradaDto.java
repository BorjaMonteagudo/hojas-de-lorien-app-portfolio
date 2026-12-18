package com.borjamonteagudo.lorien.servidor.dto.entrada;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Valoración que manda el usuario de un evento al que asistió
 */
public class ValoracionEntradaDto {
    @NotNull(message = "La puntuación es obligatoria")
    @Min(value = 1, message = "La puntuación mínima es 1")
    @Max(value = 5, message = "La puntuación máxima es 5")
    private Integer puntuacion;

    @Size(max = 1000, message = "El comentario debe tener un máximo de 1000 caracteres")
    private String comentario;

    public ValoracionEntradaDto() {
    }

    public Integer getPuntuacion() {
        return puntuacion;
    }

    public String getComentario() {
        return comentario;
    }
}