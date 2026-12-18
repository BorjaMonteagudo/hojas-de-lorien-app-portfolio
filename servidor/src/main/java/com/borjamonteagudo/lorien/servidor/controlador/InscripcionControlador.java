package com.borjamonteagudo.lorien.servidor.controlador;

import com.borjamonteagudo.lorien.servidor.dto.entrada.AsistenciaPagoDto;
import com.borjamonteagudo.lorien.servidor.dto.entrada.ValoracionEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.InscripcionDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.InscritoDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.InscritosEventoDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.ValoracionesEventoDto;
import com.borjamonteagudo.lorien.servidor.service.InscripcionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador inscripciones de usuarios
 */
@RestController
@RequestMapping("/api")
public class InscripcionControlador {

    private final InscripcionService inscripcionService;

    public InscripcionControlador(InscripcionService inscripcionService) {
        this.inscripcionService = inscripcionService;
    }

    /**
     * Inscribe a la persona que ha iniciado sesion en el evento
     *
     * @param id  Id del evento
     * @param jwt Token
     * @return 201 y datos de la inscripcion
     */
    @PostMapping("/eventos/{id}/inscripcion")
    public ResponseEntity<InscripcionDto> inscripcion(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        //Id del usuario que sale del token
        Long usuarioId = Long.valueOf(jwt.getSubject());

        InscripcionDto inscripcion = inscripcionService.inscripcion(usuarioId, id);
        return ResponseEntity.status(HttpStatus.CREATED).body(inscripcion);
    }

    /**
     * Cancela la inscripcion del usuario de la sesión
     *
     * @param id  Id del evento
     * @param jwt Token
     * @return 200 y datos de la inscripcion
     */
    @DeleteMapping("/eventos/{id}/inscripcion")
    public ResponseEntity<InscripcionDto> cancelarInscripcion(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        //Usuario
        Long usuarioId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.OK).body(inscripcionService.cancelarInscripcion(usuarioId, id));
    }

    /**
     * Valoración de la persona de la sesión a un evento al que asistió
     *
     * @param id    Id del evento
     * @param datos Puntuación y comentario
     * @param jwt   Token
     * @return 200 y datos de la inscripción valorada
     */
    @PostMapping("/eventos/{id}/valoracion")
    public ResponseEntity<InscripcionDto> valorar(@PathVariable Long id,
                                                  @Valid @RequestBody ValoracionEntradaDto datos,
                                                  @AuthenticationPrincipal Jwt jwt) {
        Long usuarioId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(inscripcionService.valorar(usuarioId, id, datos));
    }

    /**
     * Devuelve una lista de inscripciones del usuario
     *
     * @param jwt Token
     * @return Lista de inscripciones
     */
    @GetMapping("/inscripciones/mias")
    public ResponseEntity<List<InscripcionDto>> listarMisReservas(@AuthenticationPrincipal Jwt jwt) {
        Long usuarioId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(inscripcionService.listarMisReservas(usuarioId));
    }

    /**
     * Devuelve el evento y las listas de inscritos confirmados y en lista de espera
     *
     * @param id Id del evento
     * @return Datos de inscripcion en un evento
     */
    @GetMapping("/eventos/{id}/inscripciones")
    public ResponseEntity<InscritosEventoDto> listarInscritos(@PathVariable Long id) {
        return ResponseEntity.ok(inscripcionService.listarInscritos(id));
    }

    /**
     * Valoraciones de un evento, la media, total, reparto y lista
     *
     * @param id Id del evento
     * @return 200 y las valoraciones
     */
    @GetMapping("/eventos/{id}/valoraciones")
    public ResponseEntity<ValoracionesEventoDto> listarValoraciones(@PathVariable Long id) {
        return ResponseEntity.ok(inscripcionService.listarValoraciones(id));
    }

    /**
     * Método que registra los cambios de pago y asistencia efectuados por el app escritorio
     *
     * @param id    Id inscripcion
     * @param datos Datos de la inscripcion
     * @return Status 200 y los datos de inscripcion
     */
    @PutMapping("/inscripciones/{id}/gestion")
    public ResponseEntity<InscritoDto> registrarAsistenciaYPago(@PathVariable Long id, @Valid @RequestBody AsistenciaPagoDto datos) {
        return ResponseEntity.ok(inscripcionService.registrarAsistenciaPago(id, datos));
    }
}
