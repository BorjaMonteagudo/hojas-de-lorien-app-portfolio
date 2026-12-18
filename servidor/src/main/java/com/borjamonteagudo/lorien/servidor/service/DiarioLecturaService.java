package com.borjamonteagudo.lorien.servidor.service;

import com.borjamonteagudo.lorien.servidor.dto.entrada.DiarioLecturaEdicionDto;
import com.borjamonteagudo.lorien.servidor.dto.entrada.DiarioLecturaEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.DiarioLecturaDto;
import com.borjamonteagudo.lorien.servidor.exception.RecursoNoEncontradoException;
import com.borjamonteagudo.lorien.servidor.modelo.DiarioLectura;
import com.borjamonteagudo.lorien.servidor.modelo.Libro;
import com.borjamonteagudo.lorien.servidor.modelo.Usuario;
import com.borjamonteagudo.lorien.servidor.repositorio.DiarioLecturaRepositorio;
import com.borjamonteagudo.lorien.servidor.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Diario de lectura del usuario, ver, añadir, modificar y eliminar lecturas
 */
@Service
public class DiarioLecturaService {
    private final DiarioLecturaRepositorio diarioLecturaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final LibroService libroService;

    public DiarioLecturaService(DiarioLecturaRepositorio diarioLecturaRepositorio,
                                UsuarioRepositorio usuarioRepositorio, LibroService libroService) {
        this.diarioLecturaRepositorio = diarioLecturaRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.libroService = libroService;
    }

    /**
     * Diario de la persona, lo leído más reciente primero
     *
     * @param usuarioId Id del token
     * @return Lecturas con su libro
     */
    @Transactional(readOnly = true)
    public List<DiarioLecturaDto> listar(Long usuarioId) {
        return diarioLecturaRepositorio.findByUsuarioIdOrderByFechaLecturaDesc(usuarioId)
                .stream()
                .map(DiarioLecturaDto::new)
                .toList();
    }

    /**
     * Añade una lectura, el libro se guarda si no estaba en la base de datos
     *
     * @param usuarioId Id del token
     * @param datos     Libro, fecha y notas
     * @return Lectura creada
     */
    @Transactional
    public DiarioLecturaDto anadir(Long usuarioId, DiarioLecturaEntradaDto datos) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        Libro libro = libroService.obtenerOGuardar(datos.getLibro());

        DiarioLectura lectura = new DiarioLectura(usuario, libro, datos.getFechaLectura(), limpiar(datos.getNotas()));
        return new DiarioLecturaDto(diarioLecturaRepositorio.save(lectura));
    }

    /**
     * Cambia la fecha y las notas de un usuario
     *
     * @param usuarioId Id del token
     * @param lecturaId Lectura a modificar
     * @param datos     Fecha y notas nuevas
     * @return Lectura modificada
     */
    @Transactional
    public DiarioLecturaDto modificar(Long usuarioId, Long lecturaId, DiarioLecturaEdicionDto datos) {
        DiarioLectura lectura = buscar(usuarioId, lecturaId);
        lectura.setFechaLectura(datos.getFechaLectura());
        lectura.setNotas(limpiar(datos.getNotas()));
        return new DiarioLecturaDto(lectura);   //Dirty checking
    }

    /**
     * Elimina una lectura del diario
     *
     * @param usuarioId Id del token
     * @param lecturaId Lectura a eliminar
     */
    @Transactional
    public void eliminar(Long usuarioId, Long lecturaId) {
        diarioLecturaRepositorio.delete(buscar(usuarioId, lecturaId));
    }

    /**
     * Busca la lectura de esa persona o lanza 404
     */
    private DiarioLectura buscar(Long usuarioId, Long lecturaId) {
        return diarioLecturaRepositorio.findByIdAndUsuarioId(lecturaId, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Lectura no encontrada"));
    }

    /**
     * Notas vacías o solo con espacios
     */
    private String limpiar(String notas) {
        return (notas == null || notas.isBlank()) ? null : notas.trim();
    }
}