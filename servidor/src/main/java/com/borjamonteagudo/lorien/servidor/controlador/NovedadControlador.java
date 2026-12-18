package com.borjamonteagudo.lorien.servidor.controlador;

import com.borjamonteagudo.lorien.servidor.dto.entrada.NovedadEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.NovedadDto;
import com.borjamonteagudo.lorien.servidor.service.NovedadService;
import jakarta.validation.Valid;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador de novedades
 */
@RestController
@RequestMapping("/api/novedades")
public class NovedadControlador {

    private final NovedadService novedadService;

    public NovedadControlador(NovedadService novedadService) {
        this.novedadService = novedadService;
    }

    /**
     * Método que devuelve novedades, de la más reciente a la más antigua
     *
     * @return 200 lista de novedades
     */
    @GetMapping
    public ResponseEntity<List<NovedadDto>> listarNovedades() {
        return ResponseEntity.ok(novedadService.listarNovedades());
    }

    /**
     * Método que devuelve una novedad por id
     *
     * @param id Id de la novedad a buscar
     * @return
     */
    @GetMapping("/{id}")
    public ResponseEntity<NovedadDto> obtenerNovedad(@PathVariable Long id) {
        return ResponseEntity.ok(novedadService.obtenerNovedad(id));
    }

    /**
     * Método que crea una novedad
     *
     * @param datos Datos que crean una novedad
     * @return 201 Datos de la novedad creada
     */
    @PostMapping
    public ResponseEntity<NovedadDto> crearNovedad(@Valid @RequestBody NovedadEntradaDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(novedadService.crearNovedad(datos));
    }

    /**
     * Método que modifica una novedad
     *
     * @param id    Id de novedad
     * @param datos Datos nuevos para modificar la novedad
     * @return 200 Novedad con nuevos datos
     */
    @PutMapping("/{id}")
    public ResponseEntity<NovedadDto> modificarNovedad(@PathVariable Long id,
                                                       @Valid @RequestBody NovedadEntradaDto datos) {
        return ResponseEntity.ok(novedadService.modificarNovedad(id, datos));
    }

    /**
     * Método que elimina una novedad
     *
     * @param id Id del evento a eliminar
     * @return 204 status y vacio
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarNovedad(@PathVariable Long id) {
        novedadService.eliminarNovedad(id);
        return ResponseEntity.noContent().build();
    }
}