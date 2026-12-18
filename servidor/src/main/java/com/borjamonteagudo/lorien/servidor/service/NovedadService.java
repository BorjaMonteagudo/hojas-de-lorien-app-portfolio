package com.borjamonteagudo.lorien.servidor.service;

import com.borjamonteagudo.lorien.servidor.dto.entrada.NovedadEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.NovedadDto;
import com.borjamonteagudo.lorien.servidor.exception.RecursoNoEncontradoException;
import com.borjamonteagudo.lorien.servidor.modelo.Novedad;
import com.borjamonteagudo.lorien.servidor.repositorio.NovedadRepositorio;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Novedad Service
 */
@Service
public class NovedadService {

    private final NovedadRepositorio novedadRepositorio;

    public NovedadService(NovedadRepositorio novedadRepositorio) {
        this.novedadRepositorio = novedadRepositorio;
    }

    /**
     * Método que devuleve todas las novedaddes, de la más reciente a la más antigüa
     *
     * @return lista de novedades
     */
    @Transactional(readOnly = true)
    public List<NovedadDto> listarNovedades() {
        return novedadRepositorio.findAll(Sort.by(Sort.Direction.DESC, "fechaPublicacion"))
                .stream()
                .map(NovedadDto::new)
                .toList();
    }

    /**
     * Devuele una novedad por id
     *
     * @param id Id
     * @return Novedad
     */
    @Transactional(readOnly = true)
    public NovedadDto obtenerNovedad(Long id) {
        return new NovedadDto(buscar(id));
    }

    /**
     * Crea una novedad nueva
     *
     * @param datos Datos de la novedad, titulo, texto y enlace (opcional)
     * @return Novedad nueva
     */
    @Transactional
    public NovedadDto crearNovedad(NovedadEntradaDto datos) {
        Novedad novedad = new Novedad(
                datos.getTitulo().trim(),
                vacioANull(datos.getTexto()),
                vacioANull(datos.getUrl()));
        return new NovedadDto(novedadRepositorio.save(novedad));
    }

    /**
     * Método que modifica el titulo, texto y enlace de la novedad.
     *
     * @param id    Id de la novedad
     * @param datos Nuevos datos
     * @return Novedad modificada
     */
    @Transactional
    public NovedadDto modificarNovedad(Long id, NovedadEntradaDto datos) {
        Novedad novedad = buscar(id);
        novedad.setTitulo(datos.getTitulo().trim());
        novedad.setTexto(vacioANull(datos.getTexto()));
        novedad.setUrl(vacioANull(datos.getUrl()));
        return new NovedadDto(novedad);
    }

    /**
     * Elimina una novedad
     *
     * @param id Id de la novedad a borrar
     */
    @Transactional
    public void eliminarNovedad(Long id) {
        novedadRepositorio.delete(buscar(id));
    }

    /**
     * Busca una entidad por por id
     *
     * @param id Id de la novedad
     * @return
     */
    private Novedad buscar(Long id) {
        return novedadRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Non existe a novidade"));
    }

    /**
     * Método que convierte un texto vacío a null
     *
     * @param texto
     * @return null o texto
     */
    private String vacioANull(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }
}