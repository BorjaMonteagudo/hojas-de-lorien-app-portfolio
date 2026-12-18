package com.borjamonteagudo.lorien.servidor.dto.entrada;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Datos para modificar una lectura (el libro no se cambia)
 */
public class DiarioLecturaEdicionDto {
    @NotNull(message = "Indica a data de lectura")
    @PastOrPresent(message = "A data de lectura non pode ser futura")
    private LocalDate fechaLectura;

    @Size(max = 2000, message = "As notas son demasiado longas")
    private String notas;

    public DiarioLecturaEdicionDto() {
    }

    public LocalDate getFechaLectura() {
        return fechaLectura;
    }

    public void setFechaLectura(LocalDate fechaLectura) {
        this.fechaLectura = fechaLectura;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }
}