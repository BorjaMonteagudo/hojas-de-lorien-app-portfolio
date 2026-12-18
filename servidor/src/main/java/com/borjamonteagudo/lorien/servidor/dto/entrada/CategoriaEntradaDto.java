package com.borjamonteagudo.lorien.servidor.dto.entrada;

import com.borjamonteagudo.lorien.servidor.modelo.TipoCategoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada de categoria
 * Datos que envia la librera para crear o modificar una categoría
 */
public class CategoriaEntradaDto {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 60, message = "El nombre debe tener un máximo de 60 caracteres")
    private String nombre;
    @NotNull(message = "El tipo es obligatorio")
    private TipoCategoria tipo;
    @Size(max = 30,message = "La imagen debe tener un máximo de 30 caracteres")
    private String imagen;

    public CategoriaEntradaDto() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoCategoria getTipo() {
        return tipo;
    }

    public void setTipo(TipoCategoria tipo) {
        this.tipo = tipo;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }
}
