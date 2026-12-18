package com.borjamonteagudo.lorien.servidor.dto.salida;

import com.borjamonteagudo.lorien.servidor.modelo.Categoria;
import com.borjamonteagudo.lorien.servidor.modelo.TipoCategoria;

/**
 * Respuesta de categoriía al cliente (transporte de datos)
 */
public class CategoriaDto {

    private final Long id;
    private final String nombre;
    private final TipoCategoria tipo;
    private final String imagen;

    public CategoriaDto(Categoria categoria) {
        this.id = categoria.getId();
        this.nombre = categoria.getNombre();
        this.tipo = categoria.getTipo();
        this.imagen = categoria.getImagen();
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoCategoria getTipo() {
        return tipo;
    }

    public String getImagen() {
        return imagen;
    }
}
