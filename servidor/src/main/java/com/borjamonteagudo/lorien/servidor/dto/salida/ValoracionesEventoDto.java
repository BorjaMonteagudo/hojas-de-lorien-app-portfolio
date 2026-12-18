package com.borjamonteagudo.lorien.servidor.dto.salida;

import java.util.List;

/**
 * Valoraciones de un evento: media, total, reparto por estrellas y la lista
 */
public class ValoracionesEventoDto {
    private final EventoDto evento;
    private final Double media;
    private final int total;
    private final List<Long> reparto;
    private final List<ValoracionDto> valoraciones;

    public ValoracionesEventoDto(EventoDto evento, Double media, int total,
                                 List<Long> reparto, List<ValoracionDto> valoraciones) {
        this.evento = evento;
        this.media = media;
        this.total = total;
        this.reparto = reparto;
        this.valoraciones = valoraciones;
    }

    public EventoDto getEvento() {
        return evento;
    }

    public Double getMedia() {
        return media;
    }

    public int getTotal() {
        return total;
    }

    public List<Long> getReparto() {
        return reparto;
    }

    public List<ValoracionDto> getValoraciones() {
        return valoraciones;
    }
}