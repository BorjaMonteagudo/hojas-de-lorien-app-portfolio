package com.borjamonteagudo.lorien.servidor.controlador;

import com.borjamonteagudo.lorien.servidor.dto.entrada.DiarioLecturaEdicionDto;
import com.borjamonteagudo.lorien.servidor.dto.entrada.DiarioLecturaEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.DiarioLecturaDto;
import com.borjamonteagudo.lorien.servidor.service.DiarioLecturaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Diario de lectura controlador
 */
@RestController
@RequestMapping("/api/diario")
public class DiarioLecturaControlador {
    private final DiarioLecturaService diarioLecturaService;

    public DiarioLecturaControlador(DiarioLecturaService diarioLecturaService) {
        this.diarioLecturaService = diarioLecturaService;
    }

    /**
     * Metodo que lista el diario de lectura del usuario
     *
     * @param jwt Token
     * @return Lista con el diario de lectura(libros)
     */
    @GetMapping
    public ResponseEntity<List<DiarioLecturaDto>> listar(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(diarioLecturaService.listar(Long.valueOf(jwt.getSubject())));
    }

    /**
     * Método que añade una lectura al diario
     *
     * @param jwt   Token
     * @param datos Datos a añadir
     * @return Datps del libro añadido
     */
    @PostMapping
    public ResponseEntity<DiarioLecturaDto> anadir(@AuthenticationPrincipal Jwt jwt,
                                                   @Valid @RequestBody DiarioLecturaEntradaDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(diarioLecturaService.anadir(Long.valueOf(jwt.getSubject()), datos));
    }

    /**
     * Metodo que modifica los datos de el diario de lectura
     *
     * @param jwt   Token
     * @param id    Id del libro a modificar
     * @param datos Datos a modificar
     * @return Datos del libro modificados
     */
    @PutMapping("/{id}")
    public ResponseEntity<DiarioLecturaDto> modificar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                                      @Valid @RequestBody DiarioLecturaEdicionDto datos) {
        return ResponseEntity.ok(diarioLecturaService.modificar(Long.valueOf(jwt.getSubject()), id, datos));
    }

    /**
     * Método que elimina una lectura del diario del usuario
     *
     * @param jwt Token
     * @param id  Id libro a eliminar del diario
     * @return No content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        diarioLecturaService.eliminar(Long.valueOf(jwt.getSubject()), id);
        return ResponseEntity.noContent().build();
    }
}