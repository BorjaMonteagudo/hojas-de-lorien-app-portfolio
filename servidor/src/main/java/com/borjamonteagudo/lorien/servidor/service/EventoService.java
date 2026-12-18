package com.borjamonteagudo.lorien.servidor.service;

import com.borjamonteagudo.lorien.servidor.dto.entrada.EventoEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.EventoDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.EventoGestionDto;
import com.borjamonteagudo.lorien.servidor.exception.ConflictoException;
import com.borjamonteagudo.lorien.servidor.exception.DatosNoValidosException;
import com.borjamonteagudo.lorien.servidor.exception.RecursoNoEncontradoException;
import com.borjamonteagudo.lorien.servidor.modelo.*;
import com.borjamonteagudo.lorien.servidor.repositorio.CategoriaRepositorio;
import com.borjamonteagudo.lorien.servidor.repositorio.EventoRepositorio;
import com.borjamonteagudo.lorien.servidor.repositorio.InscripcionRepositorio;
import com.borjamonteagudo.lorien.servidor.repositorio.LibroRepositorio;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service de la entidad Evento
 */
@Service
public class EventoService {

    private final EventoRepositorio eventoRepositorio;

    private final CategoriaRepositorio categoriaRepositorio;

    private final LibroRepositorio libroRepositorio;

    private final InscripcionRepositorio inscripcionRepositorio;

    public EventoService(EventoRepositorio eventoRepositorio, CategoriaRepositorio categoriaRepositorio, LibroRepositorio libroRepositorio, InscripcionRepositorio inscripcionRepositorio) {
        this.eventoRepositorio = eventoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
        this.libroRepositorio = libroRepositorio;
        this.inscripcionRepositorio = inscripcionRepositorio;
    }

    /**
     * Método que devuelve eventos no cancelados después de la fecha de la consulta
     *
     * @return Lista de eventosDTO
     */
    @Transactional(readOnly = true)
    public List<EventoDto> listarProximos() {
        return eventoRepositorio.findByCanceladoFalseAndFechaHoraInicioAfterOrderByFechaHoraInicioAsc(LocalDateTime.now())
                .stream()
                .map(evento -> new EventoDto(evento, calcularPlazasLibres(evento)))
                .toList();
    }

    /**
     * Devuelve el detalle de un evento
     *
     * @param id Id del evento
     * @return EventoDto
     */
    @Transactional(readOnly = true)
    public EventoDto obtenerPorId(Long id) {
        Evento evento = eventoRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado"));
        return new EventoDto(evento, calcularPlazasLibres(evento));
    }

    /**
     * Método que comprueba las fechas y modalidad
     *
     * @param datos Datos de entrada del evento
     */
    private void comprobarFechasYModalidad(EventoEntradaDto datos) {

        if (!datos.getFechaHoraFin().isAfter(datos.getFechaHoraInicio())) {
            throw new DatosNoValidosException("La fecha de fin debe ser posterior a la de inicio");
        }

        if (datos.getModalidad() == Modalidad.PRESENCIAL && datos.getAforo() == null) {
            throw new DatosNoValidosException("En el evento presencial debe indicar aforo");
        } else if (datos.getModalidad() == Modalidad.ONLINE && (datos.getUrlExterna() == null || datos.getUrlExterna().isBlank())) {
            throw new DatosNoValidosException("El evento online requiere una URL del evento");
        }
    }

    /**
     * Calcula las plazas libres de un evento
     *
     * @param evento Evento
     * @return Plazas libres, o null si evento es online
     */
    private Integer calcularPlazasLibres(Evento evento) {
        if (evento.getModalidad() == Modalidad.ONLINE) {
            return null;
        }
        long confirmadas = inscripcionRepositorio.countByEventoIdAndEstado(evento.getId(), EstadoInscripcion.CONFIRMADA);
        //Aforo menos inscripciones confirmadas - protegemos en caso de que baje el aforo
        // Ej. evento aforo 10 y 8 confirmadas, se baja a 5. Daria -3, sacamos 0, aforo completo
        return Math.max(0, evento.getAforo() - (int) confirmadas);

    }

    /**
     * Método que crea un evento
     *
     * @param datos Datos de entrada para la creacion del evento
     * @return Datos public del evento creado
     */
    @Transactional
    public EventoDto crear(EventoEntradaDto datos) {

        comprobarFechasYModalidad(datos);

        //Evento nuevo se rellena con los datos y se guarda
        Evento evento = new Evento();
        rellenarEvento(evento, datos);

        Evento guardado = eventoRepositorio.save(evento);

        return new EventoDto(guardado, calcularPlazasLibres(guardado));
    }

    /**
     * Junta un evento con sus numeros de inscripciones
     *
     * @param evento Evento
     * @return DTO de datos para gestion de eventos
     */
    private EventoGestionDto crearGestionDto(Evento evento) {
        long confirmadas = inscripcionRepositorio.countByEventoIdAndEstado(evento.getId(), EstadoInscripcion.CONFIRMADA);
        long enEspera = inscripcionRepositorio.countByEventoIdAndEstado(evento.getId(), EstadoInscripcion.LISTA_ESPERA);
        boolean tieneInscripciones = inscripcionRepositorio.existsByEventoIdAndEstadoNot(evento.getId(), EstadoInscripcion.CANCELADA);
        EventoDto eventoDto = new EventoDto(evento, calcularPlazasLibres(evento));
        return new EventoGestionDto(eventoDto, confirmadas, enEspera, tieneInscripciones);
    }

    /**
     * Lista todos los eventos para la gestion de la librera
     *
     * @return Lista de eventos con sus numeros, por fecha de inicio
     */
    @Transactional(readOnly = true)
    public List<EventoGestionDto> listarGestion() {
        return eventoRepositorio.findAll(Sort.by("fechaHoraInicio"))
                .stream()
                .map(evento -> crearGestionDto(evento))
                .toList();
    }

    /**
     * Cancelacion de un evento, pero las inscripciones persisten
     *
     * @param id Id del evento
     */
    @Transactional
    public void cancelar(Long id) {
        //Usando el bloqueo, nadie se inscribe mientras se cancela
        Evento evento = eventoRepositorio.findConBloqueoById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado"));

        if (evento.isCancelado()) {
            throw new ConflictoException("El evento ya está cancelado");
        }
        if (!evento.getFechaHoraFin().isAfter(LocalDateTime.now())) {
            throw new ConflictoException("No se puede cancelar un evento que ya ha terminado");
        }
        //Transactional abierto
        evento.setCancelado(true);
    }

    /**
     * Eliminacion de un eventos sin inscripciones activas
     * Borra antes las inscripcoiones canceladas
     *
     * @param id Id del evento
     */
    @Transactional
    public void eliminar(Long id) {
        //Lock
        Evento evento = eventoRepositorio.findConBloqueoById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado"));

        if (inscripcionRepositorio.existsByEventoIdAndEstadoNot(id, EstadoInscripcion.CANCELADA)) {
            throw new ConflictoException("El evento tiene inscripciones: cancélalo en vez de eliminarlo");
        }

        //Primero las inscripciones (apuntan al evento) y despues el evento
        inscripcionRepositorio.deleteByEventoId(id);
        eventoRepositorio.delete(evento);
    }

    /**
     * Ajusta las inscripciones al nuevo aforo
     * Si baja, las ultimas confirmadas pasan a lista de espera (conservan su fecha quedan las primeras de la lista)
     * Si sube, las primeras de la lista de espera pasan a confirmadas.
     *
     * @param evento Evento (ya con el aforo nuevo)
     */
    private void ajustarAforo(Evento evento) {
        long confirmadas = inscripcionRepositorio.countByEventoIdAndEstado(evento.getId(), EstadoInscripcion.CONFIRMADA);
        int aforo = evento.getAforo();

        if (confirmadas > aforo) {
            //Sobran plazas, las ultimas en apuntarse pasan a espera
            int sobran = (int) confirmadas - aforo;
            inscripcionRepositorio
                    .findByEventoIdAndEstadoOrderByFechaInscripcionDesc(evento.getId(), EstadoInscripcion.CONFIRMADA)
                    .stream()
                    .limit(sobran)
                    .forEach(inscripcion -> inscripcion.setEstado(EstadoInscripcion.LISTA_ESPERA));
        } else if (confirmadas < aforo) {
            //Hay plazas libres, suben las primeras de la lista de espera (si hay)
            int libres = aforo - (int) confirmadas;
            inscripcionRepositorio
                    .findByEventoIdAndEstadoOrderByFechaInscripcionAsc(evento.getId(), EstadoInscripcion.LISTA_ESPERA)
                    .stream()
                    .limit(libres)
                    .forEach(inscripcion -> inscripcion.setEstado(EstadoInscripcion.CONFIRMADA));
        }
    }

    /**
     * Modificación de un evento y ajusta las inscripciones en caso de cambio de aforo
     *
     * @param id    Id del evento
     * @param datos Datos nuevos del evento
     * @return Datos publicos del evento modificado
     */
    @Transactional
    public EventoDto modificar(Long id, EventoEntradaDto datos) {

        comprobarFechasYModalidad(datos);

        //Uso del lock
        Evento evento = eventoRepositorio.findConBloqueoById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado"));

        if (evento.isCancelado()) {
            throw new ConflictoException("No se puede editar un evento cancelado");
        }

        if (!evento.getFechaHoraFin().isAfter(LocalDateTime.now())) {
            throw new ConflictoException("No se puede editar un evento que ya ha terminado");
        }
        //Los eventos en liña no tienen inscripciones
        if (datos.getModalidad() == Modalidad.ONLINE
                && inscripcionRepositorio.existsByEventoIdAndEstadoNot(id, EstadoInscripcion.CANCELADA)) {
            throw new ConflictoException("No se puede pasar a en liña un evento con inscripciones");
        }
        //Evento existente se rellena con los datos nuevos
        rellenarEvento(evento, datos);

        //La regla del aforo, solo en los presenciales
        if (evento.getModalidad() == Modalidad.PRESENCIAL) {
            ajustarAforo(evento);
        }

        return new EventoDto(evento, calcularPlazasLibres(evento));
    }

    /**
     * Rellena un evento (nuevo o existente) con los datos de entrada
     *
     * @param evento Evento a rellenar
     * @param datos  Datos de entrada
     */
    private void rellenarEvento(Evento evento, EventoEntradaDto datos) {
        Categoria categoriaEvento = categoriaRepositorio.findById(datos.getCategoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("La categoría no existe"));

        Libro libro = null;
        if (categoriaEvento.getTipo() == TipoCategoria.CLUB) {
            if (datos.getLibroId() == null) {
                throw new DatosNoValidosException("Los clubs de lectura necesitan un libro");
            }
            libro = libroRepositorio.findById(datos.getLibroId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("El libro no existe"));
        }

        //Online solo URL, presencial aforo y precio
        Integer aforo = null;
        BigDecimal precio = null;
        String urlExterna = null;
        if (datos.getModalidad() == Modalidad.PRESENCIAL) {
            aforo = datos.getAforo();
            precio = datos.getPrecio();
        } else {
            urlExterna = datos.getUrlExterna().trim();
        }

        evento.setCategoria(categoriaEvento);
        evento.setLibro(libro);
        evento.setTitulo(datos.getTitulo().trim());
        evento.setDescripcion(datos.getDescripcion());
        evento.setFechaHoraInicio(datos.getFechaHoraInicio());
        evento.setFechaHoraFin(datos.getFechaHoraFin());
        evento.setModalidad(datos.getModalidad());
        evento.setUrlExterna(urlExterna);
        evento.setAforo(aforo);
        evento.setPrecio(precio);
    }
}
