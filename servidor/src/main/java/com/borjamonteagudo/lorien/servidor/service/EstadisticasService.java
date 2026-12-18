package com.borjamonteagudo.lorien.servidor.service;

import com.borjamonteagudo.lorien.servidor.dto.salida.EstadisticasDto;
import com.borjamonteagudo.lorien.servidor.modelo.EstadoInscripcion;
import com.borjamonteagudo.lorien.servidor.modelo.Evento;
import com.borjamonteagudo.lorien.servidor.modelo.Inscripcion;
import com.borjamonteagudo.lorien.servidor.modelo.Modalidad;
import com.borjamonteagudo.lorien.servidor.repositorio.EstadisticasRepositorio;
import com.borjamonteagudo.lorien.servidor.repositorio.InscripcionRepositorio;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Service de las estadisticas para gestion de la libreria
 */
@Service
public class EstadisticasService {

    //Cantidad de datos a mostrar, paginacion
    private static final int TOP = 3;
    //Meses tiene el gráfico
    private static final int MESES = 6;

    private final EstadisticasRepositorio estadisticasRepositorio;
    private final InscripcionRepositorio inscripcionRepositorio;

    public EstadisticasService(EstadisticasRepositorio estadisticasRepositorio,
                               InscripcionRepositorio inscripcionRepositorio) {
        this.estadisticasRepositorio = estadisticasRepositorio;
        this.inscripcionRepositorio = inscripcionRepositorio;
    }

    /**
     * Método que obtiene distintas estadisticas
     *
     * @return Dto con libros populares, libros valorados, asistencia por mes, socios fieles y ocupación media
     */
    @Transactional(readOnly = true)
    public EstadisticasDto obtenerEstadisticas() {
        LocalDateTime ahora = LocalDateTime.now();
        Pageable top = PageRequest.of(0, TOP);

        List<EstadisticasDto.LibroPopular> populares = estadisticasRepositorio.librosPopulares(
                EstadoInscripcion.CONFIRMADA, Modalidad.PRESENCIAL, ahora, top);
        List<EstadisticasDto.LibroValorado> valorados = estadisticasRepositorio.librosValorados(
                Modalidad.PRESENCIAL, ahora, top);
        List<EstadisticasDto.SocioFiel> fieles = estadisticasRepositorio.sociosFieles(
                EstadoInscripcion.CONFIRMADA, Modalidad.PRESENCIAL, ahora, top);

        return new EstadisticasDto(populares, valorados, asistenciaPorMes(ahora), fieles, ocupacionMedia(ahora));
    }

    /**
     * Asistencias y faltas de cada uno de los últimos 6 meses (también los que no tienen eventos, con 0)
     *
     * @param ahora Tiempo actual
     * @return Lista de estadisticas de asistencia por mes
     */
    private List<EstadisticasDto.MesAsistencia> asistenciaPorMes(LocalDateTime ahora) {
        YearMonth mesActual = YearMonth.from(ahora);
        YearMonth primerMes = mesActual.minusMonths(MESES - 1);//Mes actual

        List<Inscripcion> inscripciones = estadisticasRepositorio.confirmadasDesde(
                EstadoInscripcion.CONFIRMADA, Modalidad.PRESENCIAL, ahora, primerMes.atDay(1).atStartOfDay());

        List<EstadisticasDto.MesAsistencia> meses = new ArrayList<>();
        for (int i = 0; i < MESES; i++) {
            YearMonth mes = primerMes.plusMonths(i);
            long asistencias = 0;
            long faltas = 0;
            for (Inscripcion inscripcion : inscripciones) {
                YearMonth mesDelEvento = YearMonth.from(inscripcion.getEvento().getFechaHoraInicio());
                if (mesDelEvento.equals(mes)) {
                    if (inscripcion.isAsistio()) {
                        asistencias++;
                    } else {
                        faltas++;
                    }
                }
            }
            meses.add(new EstadisticasDto.MesAsistencia(mes.toString(), asistencias, faltas));
        }
        return meses;
    }

    /**
     * Media de ocupacion de los eventos terminados, entre 0 y 1
     * Null si no hay ninguno
     *
     * @param ahora Tiempo
     * @return Media de eventos
     */
    private Double ocupacionMedia(LocalDateTime ahora) {
        List<Evento> eventos = estadisticasRepositorio.eventosRematados(Modalidad.PRESENCIAL, ahora);

        double suma = 0;
        int contados = 0;
        for (Evento evento : eventos) {
            Integer aforo = evento.getAforo();
            if (aforo == null || aforo == 0) {
                continue;
            }
            long confirmadas = inscripcionRepositorio.countByEventoIdAndEstado(evento.getId(), EstadoInscripcion.CONFIRMADA);
            suma += (double) confirmadas / aforo;
            contados++;
        }

        if (contados == 0) {
            return null;
        }
        return suma / contados;
    }
}