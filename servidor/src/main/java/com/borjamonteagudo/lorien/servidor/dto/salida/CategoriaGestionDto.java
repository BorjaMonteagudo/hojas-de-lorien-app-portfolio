package com.borjamonteagudo.lorien.servidor.dto.salida;

import com.borjamonteagudo.lorien.servidor.modelo.Categoria;
import com.borjamonteagudo.lorien.servidor.modelo.TipoCategoria;

/**
 * Categoría con el número de eventos dto salida
 */
public class CategoriaGestionDto {
    private final Long id;
    private final String nombre;
    private final TipoCategoria tipo;
    private final String imagen;
    private final long eventos;

    public CategoriaGestionDto(Categoria categoria, long eventos) {
        this.id = categoria.getId();
        this.nombre = categoria.getNombre();
        this.tipo = categoria.getTipo();
        this.imagen = categoria.getImagen();
        this.eventos = eventos;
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

    public long getEventos() {
        return eventos;
    }
}