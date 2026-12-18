package com.borjamonteagudo.lorien.servidor.service;

import com.borjamonteagudo.lorien.servidor.dto.entrada.AsistenciaPagoDto;
import com.borjamonteagudo.lorien.servidor.dto.entrada.ValoracionEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.*;
import com.borjamonteagudo.lorien.servidor.exception.ConflictoException;
import com.borjamonteagudo.lorien.servidor.exception.RecursoNoEncontradoException;
import com.borjamonteagudo.lorien.servidor.modelo.*;
import com.borjamonteagudo.lorien.servidor.repositorio.EventoRepositorio;
import com.borjamonteagudo.lorien.servidor.repositorio.InscripcionRepositorio;
import com.borjamonteagudo.lorien.servidor.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servcei de la entidad inscripcion
 */
@Service
public class InscripcionService {

    private final InscripcionRepositorio inscripcionRepositorio;

    private final EventoRepositorio eventoRepositorio;

    private final UsuarioRepositorio usuarioRepositorio;

    public InscripcionService(InscripcionRepositorio inscripcionRepositorio, EventoRepositorio eventoRepositorio, UsuarioRepositorio usuarioRepositorio) {
        this.inscripcionRepositorio = inscripcionRepositorio;
        this.eventoRepositorio = eventoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    /**
     * Método que inscribe a un usuario en un evento
     *
     * @param usuarioId Id del Usuario a inscribir
     * @param eventoId  Id del evento a inscribir
     * @return datos de la inscripcion
     */
    @Transactional
    public InscripcionDto inscripcion(Long usuarioId, Long eventoId) {
        //Obtenemos evento y usuario
        Evento evento = eventoRepositorio.findConBloqueoById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado"));

        Usuario usuario = usuarioRepositorio.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        //Validaciones
        if (evento.getModalidad() == Modalidad.ONLINE) {
            throw new ConflictoException("Los eventos online no tienen inscripción");
        }
        if (evento.isCancelado()) {
            throw new ConflictoException("El evento está cancelado");
        }
        if (!evento.getFechaHoraInicio().isAfter(LocalDateTime.now())) {
            throw new ConflictoException("El evento ya ha empezado");
        }
        //Inscripcion anterior
        Inscripcion anterior = inscripcionRepositorio.findByUsuarioIdAndEventoId(usuarioId, eventoId).orElse(null);
        if (anterior != null && anterior.getEstado() != EstadoInscripcion.CANCELADA) {
            throw new ConflictoException("Ya estás inscrito en este evento");
        }

        //Plazas libres
        long plazasConfirmadas = inscripcionRepositorio.countByEventoIdAndEstado(eventoId, EstadoInscripcion.CONFIRMADA);
        //Estado confirmado o lista de espera
        EstadoInscripcion estado;
        if (plazasConfirmadas < evento.getAforo()) {
            estado = EstadoInscripcion.CONFIRMADA;
        } else {
            estado = EstadoInscripcion.LISTA_ESPERA;
        }

        //Inscripcion
        Inscripcion inscripcion;
        if (anterior != null) {
            anterior.reinscribirse(estado);
            inscripcion = anterior;
        } else {
            inscripcion = inscripcionRepositorio.save(new Inscripcion(usuario, evento, estado));
        }
        return new InscripcionDto(inscripcion, calcularPosicionEspera(inscripcion));
    }

    /**
     * Cancela la inscripcion de un usuario a un evento
     *
     * @param usuarioId Id del usuario
     * @param eventoId  Id del evento
     * @return Datos de la inscripcion cancelada
     */
    @Transactional
    public InscripcionDto cancelarInscripcion(Long usuarioId, Long eventoId) {

        //Buscamos evento con bloqueo
        Evento evento = eventoRepositorio.findConBloqueoById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado"));

        //Localizamos inscripcion
        Inscripcion inscripcion = inscripcionRepositorio.findByUsuarioIdAndEventoId(usuarioId, eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No tienes inscripción en este evento"));
        //Validamos cancelaciones
        if (inscripcion.getEstado() == EstadoInscripcion.CANCELADA) {
            throw new RecursoNoEncontradoException("No tienes inscripción en este evento");
        }
        if (!evento.getFechaHoraInicio().isAfter(LocalDateTime.now())) {
            throw new ConflictoException("No se puede cancelar un evento que ya ha empezado");
        }
        EstadoInscripcion estadoAnterior = inscripcion.getEstado();
        inscripcion.setEstado(EstadoInscripcion.CANCELADA);

        if (estadoAnterior == EstadoInscripcion.CONFIRMADA) {
            inscripcionRepositorio.findFirstByEventoIdAndEstadoOrderByFechaInscripcionAsc(eventoId, EstadoInscripcion.LISTA_ESPERA)
                    .ifPresent(siguiente -> siguiente.setEstado(EstadoInscripcion.CONFIRMADA));
        }
        return new InscripcionDto(inscripcion);
    }

    /**
     * Método para el usuario valore un evento al que ha acudido y tenia cita confirmada
     *
     * @param usuarioId Id del usuario (sale del token)
     * @param eventoId  Id del evento
     * @param datos     Puntuación (1 a 5) y comentario
     * @return Datos de la inscripción ya valorada
     */
    @Transactional
    public InscripcionDto valorar(Long usuarioId, Long eventoId, ValoracionEntradaDto datos) {
        Evento evento = eventoRepositorio.findById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado"));

        //Su inscripción en ese evento
        Inscripcion inscripcion = inscripcionRepositorio.findByUsuarioIdAndEventoId(usuarioId, eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No tienes inscripción en este evento"));
        if (inscripcion.getEstado() == EstadoInscripcion.CANCELADA) {
            throw new RecursoNoEncontradoException("No tienes inscripción en este evento");
        }

        //Validaciones
        if (inscripcion.getEstado() != EstadoInscripcion.CONFIRMADA) {
            throw new ConflictoException("Solo se pueden valorar los eventos en los que tenías plaza");
        }
        if (evento.isCancelado()) {
            throw new ConflictoException("No se puede valorar un evento cancelado");
        }
        if (evento.getFechaHoraFin().isAfter(LocalDateTime.now())) {
            throw new ConflictoException("Solo se puede valorar un evento que ya ha terminado");
        }
        if (!inscripcion.isAsistio()) {
            throw new ConflictoException("Solo se pueden valorar los eventos a los que asististe");
        }
        if (inscripcion.getPuntuacion() != null) {
            throw new ConflictoException("Ya has valorado este evento");
        }

        String comentario = datos.getComentario() == null || datos.getComentario().isBlank()
                ? null : datos.getComentario().trim();

        //Transactional hace el update al terminar el método
        inscripcion.valorar(datos.getPuntuacion(), comentario);
        return new InscripcionDto(inscripcion);
    }

    /**
     * Método que lista las reservas de un usuario, las canceladas se omiten
     *
     * @param usuarioId Usuario
     * @return Lista de inscripciones por orden de fecha de inicio
     */
    @Transactional(readOnly = true)
    public List<InscripcionDto> listarMisReservas(Long usuarioId) {

        List<Inscripcion> inscripciones = inscripcionRepositorio.findByUsuarioIdAndEstadoNotOrderByEventoFechaHoraInicioAsc(usuarioId, EstadoInscripcion.CANCELADA);

        return inscripciones.stream()
                .map(inscripcion -> new InscripcionDto(inscripcion, calcularPosicionEspera(inscripcion)))
                .toList();


    }

    /**
     * Inscritos de un evento, confirmados y en lista de espera
     *
     * @param eventoId Id del evento
     * @return El evento y sus dos listas de inscritos
     */
    @Transactional(readOnly = true)
    public InscritosEventoDto listarInscritos(Long eventoId) {
        Evento evento = eventoRepositorio.findById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado"));

        List<InscritoDto> confirmadas = inscripcionRepositorio
                .findByEventoIdAndEstadoOrderByFechaInscripcionAsc(eventoId, EstadoInscripcion.CONFIRMADA)
                .stream()
                .map(InscritoDto::new)
                .toList();

        List<InscritoDto> enEspera = inscripcionRepositorio
                .findByEventoIdAndEstadoOrderByFechaInscripcionAsc(eventoId, EstadoInscripcion.LISTA_ESPERA)
                .stream()
                .map(InscritoDto::new)
                .toList();

        return new InscritosEventoDto(new EventoDto(evento), confirmadas, enEspera);
    }

    /**
     * Valoraciones de un evento para la gestion, media, total, reparto por estrellas y la lista
     *
     * @param eventoId Id del evento
     * @return Las valoraciones del evento
     */
    @Transactional(readOnly = true)
    public ValoracionesEventoDto listarValoraciones(Long eventoId) {
        Evento evento = eventoRepositorio.findById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado"));

        //Solo las inscripciones que tienen puntuación
        List<Inscripcion> valoradas = inscripcionRepositorio
                .findByEventoIdAndPuntuacionIsNotNullOrderByFechaValoracionAsc(eventoId);

        int total = valoradas.size();

        //Cuántas hay de cada estrella
        long[] cuenta = new long[6];
        int suma = 0;
        for (Inscripcion valorada : valoradas) {
            cuenta[valorada.getPuntuacion()]++;
            suma += valorada.getPuntuacion();
        }

        //Media (null si nadie ha valorado todavía)
        Double media = null;
        if (total > 0) {
            media = (double) suma / total;
        }

        //Reparto de 5 a 1
        List<Long> reparto = List.of(cuenta[5], cuenta[4], cuenta[3], cuenta[2], cuenta[1]);

        List<ValoracionDto> lista = valoradas.stream()
                .map(ValoracionDto::new)
                .toList();

        return new ValoracionesEventoDto(new EventoDto(evento), media, total, reparto, lista);
    }

    /**
     * Método que marca el pago y la asistencia como hechos o no
     *
     * @param inscripcionId Id de la inscripcion
     * @param datos         Asistencia y pago
     * @return La persona inscrita con los datos ya cambiados
     */
    @Transactional
    public InscritoDto registrarAsistenciaPago(Long inscripcionId, AsistenciaPagoDto datos) {
        Inscripcion inscripcion = inscripcionRepositorio.findById(inscripcionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Inscripción no encontrada"));

        //Solo quien tiene plaza puede asistir y pagar
        if (inscripcion.getEstado() != EstadoInscripcion.CONFIRMADA) {
            throw new ConflictoException("Solo se puede marcar la asistencia y el pago de inscripciones confirmadas");
        }

        //Sin save Transactional hace el update al terminar el metodo
        inscripcion.setAsistio(datos.getAsistio());
        inscripcion.setPagado(datos.getPagado());

        return new InscritoDto(inscripcion);
    }

    /**
     * Calcula de la posicion en la lista de espera
     *
     * @param inscripcion Inscripcion
     * @return Nº de posicion o null si no esta en la lista de espera
     */
    private Integer calcularPosicionEspera(Inscripcion inscripcion) {
        if (inscripcion.getEstado() != EstadoInscripcion.LISTA_ESPERA) {
            return null;
        }
        long antes = inscripcionRepositorio.countByEventoIdAndEstadoAndFechaInscripcionBefore(inscripcion.getEvento().getId(), EstadoInscripcion.LISTA_ESPERA, inscripcion.getFechaInscripcion());
        return (int) antes + 1;
    }
}
