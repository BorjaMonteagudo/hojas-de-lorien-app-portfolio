package com.borjamonteagudo.lorien.servidor.controlador;

import com.borjamonteagudo.lorien.servidor.dto.entrada.CambioContrasenaDto;
import com.borjamonteagudo.lorien.servidor.dto.entrada.SolicitudCodigoDto;
import com.borjamonteagudo.lorien.servidor.dto.entrada.VerificacionCodigoDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.VerificacionDto;
import com.borjamonteagudo.lorien.servidor.service.RecuperacionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Recuperar la contraseña sin sesión iniciada (F3)
 */
@RestController
@RequestMapping("/api/auth/recuperacion")
public class RecuperacionControlador {
    private final RecuperacionService recuperacionService;

    public RecuperacionControlador(RecuperacionService recuperacionService) {
        this.recuperacionService = recuperacionService;
    }

    /**
     * Paso 1: siempre 204, exista o no el correo (no se revela qué correos están registrados)
     */
    @PostMapping("/solicitar")
    public ResponseEntity<Void> solicitar(@Valid @RequestBody SolicitudCodigoDto datos) {
        recuperacionService.solicitarCodigo(datos);
        return ResponseEntity.noContent().build();
    }

    /**
     * Paso 2: 200 con { valido, intentosRestantes }
     */
    @PostMapping("/verificar")
    public ResponseEntity<VerificacionDto> verificar(@Valid @RequestBody VerificacionCodigoDto datos) {
        return ResponseEntity.ok(recuperacionService.verificarCodigo(datos));
    }

    /**
     * Paso 3: 204, o 400 si el código ya no vale
     */
    @PostMapping("/cambiar")
    public ResponseEntity<Void> cambiar(@Valid @RequestBody CambioContrasenaDto datos) {
        recuperacionService.cambiarContrasena(datos);
        return ResponseEntity.noContent().build();
    }
}