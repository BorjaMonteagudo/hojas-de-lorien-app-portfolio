package com.borjamonteagudo.lorien.servidor.dto.salida;

/**
 * Dto de salida para la lista de eventos del escritorio
 */
public class EventoGestionDto {

    private final EventoDto evento;

    private final long confirmadas;

    private final long enEspera;

    private final boolean tieneInscripciones;

    public EventoGestionDto(EventoDto evento, long confirmadas, long enEspera, boolean tieneInscripciones) {
        this.evento = evento;
        this.confirmadas = confirmadas;
        this.enEspera = enEspera;
        this.tieneInscripciones = tieneInscripciones;
    }

    public EventoDto getEvento() {
        return evento;
    }

    public long getConfirmadas() {
        return confirmadas;
    }

    public long getEnEspera() {
        return enEspera;
    }

    public boolean isTieneInscripciones() {
        return tieneInscripciones;
    }
}
