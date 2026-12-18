package com.borjamonteagudo.lorien.servidor.controlador;

import com.borjamonteagudo.lorien.servidor.dto.entrada.EventoEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.EventoDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.EventoGestionDto;
import com.borjamonteagudo.lorien.servidor.service.EventoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/eventos")
public class EventoControlador {

    private final EventoService eventoService;

    public EventoControlador(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    /**
     * Método de peticion get que devuelve en JSON los proximos eventos al momento de la consulta
     *
     * @return Lista de eventoDTO en JSON al cliente
     */
    @GetMapping
    public ResponseEntity<List<EventoDto>> mostrarProximos() {
        return ResponseEntity.ok(eventoService.listarProximos());
    }

    /**
     * Devuelve el detalle de un evento
     *
     * @param id id del evento a buscar
     * @return EventoDTO en JSON
     */
    @GetMapping("/{id}")
    public ResponseEntity<EventoDto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(eventoService.obtenerPorId(id));
    }

    /**
     * Método que crea un evento
     *
     * @param datos Datos para la creación del evento
     * @return 201, CREATED
     */
    @PostMapping
    public ResponseEntity<EventoDto> crearEvento(@Valid @RequestBody EventoEntradaDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventoService.crear(datos));
    }

    /**
     * Endpoint que devuelve una lista da datos de eventos e inscripciones para la gestion
     * en escritorio, rellenar la tabla
     *
     * @return 200 OK y lista de eventos
     */
    @GetMapping("/gestion")
    public ResponseEntity<List<EventoGestionDto>> listarEventosGestion() {
        return ResponseEntity.ok(eventoService.listarGestion());
    }

    /**
     * Método para cancelar un evento
     *
     * @param id Id evento
     * @return NO CONTENT, void
     */
    @PutMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        eventoService.cancelar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Metodo que elimina un evento pero antes elimina las inscripciones canceladas
     *
     * @param id Id evento
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        eventoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Método para modificar un evento
     *
     * @param id    Id evento a modificar
     * @param datos Nuevos datos del evento
     * @return Datos modificados del evento
     */
    @PutMapping("/{id}")
    public ResponseEntity<EventoDto> modificar(@PathVariable Long id, @RequestBody EventoEntradaDto datos) {
        return ResponseEntity.ok(eventoService.modificar(id, datos));
    }
}
