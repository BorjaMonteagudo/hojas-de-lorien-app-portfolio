package com.borjamonteagudo.lorien.servidor.service;

import com.borjamonteagudo.lorien.servidor.dto.entrada.LibroEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.ListaDeseosDto;
import com.borjamonteagudo.lorien.servidor.exception.ConflictoException;
import com.borjamonteagudo.lorien.servidor.exception.RecursoNoEncontradoException;
import com.borjamonteagudo.lorien.servidor.modelo.Libro;
import com.borjamonteagudo.lorien.servidor.modelo.ListaDeseos;
import com.borjamonteagudo.lorien.servidor.modelo.Usuario;
import com.borjamonteagudo.lorien.servidor.repositorio.ListaDeseosRepositorio;
import com.borjamonteagudo.lorien.servidor.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lista de deseos del usuario ver, añadir y quitar libros
 */
@Service
public class ListaDeseosService {
    private final ListaDeseosRepositorio listaDeseosRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final LibroService libroService;

    public ListaDeseosService(ListaDeseosRepositorio listaDeseosRepositorio, UsuarioRepositorio usuarioRepositorio,
                              LibroService libroService) {
        this.listaDeseosRepositorio = listaDeseosRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.libroService = libroService;
    }

    /**
     * Lista de deseos de la persona, lo último añadido primero
     *
     * @param usuarioId Id del token
     * @return Deseos con su libro
     */
    @Transactional(readOnly = true)   //El DTO lee el libro (LAZY)
    public List<ListaDeseosDto> listar(Long usuarioId) {
        return listaDeseosRepositorio.findByUsuarioIdOrderByFechaAgregadoDesc(usuarioId)
                .stream()
                .map(ListaDeseosDto::new)
                .toList();
    }

    /**
     * Añade un libro de Google Books a la lista, el libro se guarda si no estaba en la base de datos
     *
     * @param usuarioId Id del token
     * @param datos     Libro elegido
     * @return Deseo creado
     */
    @Transactional
    public ListaDeseosDto anadir(Long usuarioId, LibroEntradaDto datos) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        Libro libro = libroService.obtenerOGuardar(datos);

        if (listaDeseosRepositorio.existsByLibroAndUsuario(libro, usuario)) {
            throw new ConflictoException("Este libro ya está en tu lista de deseos");
        }
        return new ListaDeseosDto(listaDeseosRepositorio.save(new ListaDeseos(usuario, libro)));
    }

    /**
     * Quita un libro de la lista
     *
     * @param usuarioId Id del token
     * @param deseoId   Deseo a quitar
     */
    @Transactional
    public void eliminar(Long usuarioId, Long deseoId) {
        ListaDeseos deseo = listaDeseosRepositorio.findByIdAndUsuarioId(deseoId, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Deseo no encontrado"));
        listaDeseosRepositorio.delete(deseo);
    }
}