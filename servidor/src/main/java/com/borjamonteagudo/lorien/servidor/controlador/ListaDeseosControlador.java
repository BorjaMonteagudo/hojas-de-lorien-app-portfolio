package com.borjamonteagudo.lorien.servidor.controlador;

import com.borjamonteagudo.lorien.servidor.dto.entrada.LibroEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.ListaDeseosDto;
import com.borjamonteagudo.lorien.servidor.service.ListaDeseosService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Lista de deseos controlador
 */
@RestController
@RequestMapping("/api/deseos")
public class ListaDeseosControlador {
    private final ListaDeseosService listaDeseosService;

    public ListaDeseosControlador(ListaDeseosService listaDeseosService) {
        this.listaDeseosService = listaDeseosService;
    }

    /**
     * Lista de deseos del usuario "actual"
     *
     * @param jwt Token
     * @return Lista de deseos del usuario
     */
    @GetMapping
    public ResponseEntity<List<ListaDeseosDto>> listar(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(listaDeseosService.listar(Long.valueOf(jwt.getSubject())));
    }

    /**
     * Metood que añade un libro a la lista de deseos
     *
     * @param jwt   Token
     * @param datos LDatos del linbro a añadir
     * @return Libro
     */
    @PostMapping
    public ResponseEntity<ListaDeseosDto> anadir(@AuthenticationPrincipal Jwt jwt,
                                                 @Valid @RequestBody LibroEntradaDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(listaDeseosService.anadir(Long.valueOf(jwt.getSubject()), datos));
    }

    /**
     * Elimina un libro de la lista de deseso
     *
     * @param jwt Token
     * @param id  Id libro
     * @return No content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        listaDeseosService.eliminar(Long.valueOf(jwt.getSubject()), id);
        return ResponseEntity.noContent().build();
    }
}
