package com.borjamonteagudo.lorien.servidor.dto.salida;

import java.util.List;

/**
 * Inscritos de un evento el evento y sus dos listas,
 * Uso en vista escritorio de inscritos
 */
public class InscritosEventoDto {

    private final EventoDto evento;

    private final List<InscritoDto> confirmadas;

    private final List<InscritoDto> enEspera;

    public InscritosEventoDto(EventoDto evento, List<InscritoDto> confirmadas, List<InscritoDto> enEspera) {
        this.evento = evento;
        this.confirmadas = confirmadas;
        this.enEspera = enEspera;
    }

    public EventoDto getEvento() {
        return evento;
    }

    public List<InscritoDto> getConfirmadas() {
        return confirmadas;
    }

    public List<InscritoDto> getEnEspera() {
        return enEspera;
    }
}
