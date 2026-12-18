package com.borjamonteagudo.lorien.servidor.controlador;

import com.borjamonteagudo.lorien.servidor.dto.salida.EstadisticasDto;
import com.borjamonteagudo.lorien.servidor.service.EstadisticasService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Estadísticas de la librería
 */
@RestController
@RequestMapping("/api/estadisticas")
public class EstadisticasControlador {

    private final EstadisticasService estadisticasService;

    public EstadisticasControlador(EstadisticasService estadisticasService) {
        this.estadisticasService = estadisticasService;
    }

    /**
     * Endpoint que devuelve 5 estadisticas para mostrar por pantalla
     */
    @GetMapping
    public ResponseEntity<EstadisticasDto> obtenerEstadisticas() {
        return ResponseEntity.ok(estadisticasService.obtenerEstadisticas());
    }
}