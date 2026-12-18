package com.borjamonteagudo.lorien.servidor.service;

import com.borjamonteagudo.lorien.servidor.dto.entrada.CategoriaEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.CategoriaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.CategoriaGestionDto;
import com.borjamonteagudo.lorien.servidor.exception.ConflictoException;
import com.borjamonteagudo.lorien.servidor.exception.DatosNoValidosException;
import com.borjamonteagudo.lorien.servidor.exception.RecursoNoEncontradoException;
import com.borjamonteagudo.lorien.servidor.modelo.Categoria;
import com.borjamonteagudo.lorien.servidor.modelo.TipoCategoria;
import com.borjamonteagudo.lorien.servidor.repositorio.CategoriaRepositorio;
import com.borjamonteagudo.lorien.servidor.repositorio.EventoRepositorio;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service de Categoria
 */
@Service
public class CategoriaService {

    private final CategoriaRepositorio categoriaRepositorio;

    private final EventoRepositorio eventoRepositorio;

    public CategoriaService(CategoriaRepositorio categoriaRepositorio, EventoRepositorio eventoRepositorio) {
        this.categoriaRepositorio = categoriaRepositorio;
        this.eventoRepositorio = eventoRepositorio;
    }

    /**
     * Método que lista todas las categorias por nombre y cada una convertida a DTO
     *
     * @return Lista de DTO de categoria
     */
    @Transactional(readOnly = true)
    public List<CategoriaDto> listarTodas() {
        return categoriaRepositorio.findAll(Sort.by("nombre"))
                .stream()
                .map(CategoriaDto::new)
                .toList();
    }

    /**
     * Método que crea y guarda una categoría en bd
     *
     * @param datos Datos para la creacion de la nueva categoria
     * @return categoría creada con su id
     * @throws DatosNoValidosException si es un taller sin imagen HttpStatus 400
     * @throws ConflictoException      si ya existe categoría con ese nombre HttpStatus 409
     */
    @Transactional
    public CategoriaDto crear(CategoriaEntradaDto datos) {

        String nombre = datos.getNombre().trim();

        String imagen = imagenSegunTipo(datos);

        boolean existe = categoriaRepositorio.existsByNombreIgnoreCase(nombre);
        if (existe) {
            throw new ConflictoException("Ya existe una categoría con ese nombre");
        }

        Categoria guardada = categoriaRepositorio.save(new Categoria(nombre, datos.getTipo(), imagen));
        return new CategoriaDto(guardada);
    }

    /**
     * Método que decide imagen que se guarda según la categoría (Crear/editar)
     *
     * @param datos Datos de entrada de categoria
     * @return clave de la imagen si es taller, null club lectura
     */
    private String imagenSegunTipo(CategoriaEntradaDto datos) {
        String imagen = null;
        if (datos.getTipo() == TipoCategoria.TALLER) {
            if (datos.getImagen() == null || datos.getImagen().isBlank()) {
                throw new DatosNoValidosException("Los talleres necesitan una imagen");
            }
            imagen = datos.getImagen().trim();
        }
        return imagen;
    }

    /**
     * Método que modifica los datos de una categoria existente
     *
     * @param id    Id de la categoria a modificar
     * @param datos Datos modificados de la categoria
     * @return Datos publicos de la categoria modificada
     */
    @Transactional
    public CategoriaDto modificar(Long id, CategoriaEntradaDto datos) {

        String nombre = datos.getNombre().trim();

        String imagen = imagenSegunTipo(datos);

        Categoria categoria = categoriaRepositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoría"));
        //No se puede cambiar el tipo de categoria si ya pertenece a eventos
        if (categoria.getTipo() != datos.getTipo() && eventoRepositorio.existsByCategoria(categoria)) {
            throw new ConflictoException("No se puede cambiar el tipo de categoría que tiene eventos");
        }
        //Comprueba que no exista una categoria con el nombre modificado que no sea la misma
        if (categoriaRepositorio.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictoException("Ya existe una categoría con ese nombre");
        }

        categoria.setNombre(nombre);
        categoria.setImagen(imagen);
        categoria.setTipo(datos.getTipo());

        //Anotacion Transactional al terminar el metodo la compara y si cambia algo, automatico UPDATE, sin necesidad de save()
        return new CategoriaDto(categoria);
    }

    /**
     * Método que elimina una categoria
     *
     * @param id Id de la categoria a eliminar
     */
    @Transactional
    public void eliminar(Long id) {

        Categoria categoriaEliminar = categoriaRepositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoría"));

        if (eventoRepositorio.existsByCategoria(categoriaEliminar)) {
            throw new ConflictoException("No se puede eliminar una categoría que tiene eventos");
        }
        categoriaRepositorio.delete(categoriaEliminar);
    }

    /**
     * Lista de categorías con el número de eventos de cada una
     */
    @Transactional(readOnly = true)
    public List<CategoriaGestionDto> listarGestion() {
        return categoriaRepositorio.findAll(Sort.by("nombre"))
                .stream()
                .map(categoria -> new CategoriaGestionDto(categoria, eventoRepositorio.countByCategoria(categoria)))
                .toList();
    }
}
