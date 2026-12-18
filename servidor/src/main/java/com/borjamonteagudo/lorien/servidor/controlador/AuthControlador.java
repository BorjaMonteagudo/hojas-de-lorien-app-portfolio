package com.borjamonteagudo.lorien.servidor.controlador;

import com.borjamonteagudo.lorien.servidor.dto.entrada.LoginDto;
import com.borjamonteagudo.lorien.servidor.dto.entrada.PerfilEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.entrada.RegistroDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.TokenDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.UsuarioDto;
import com.borjamonteagudo.lorien.servidor.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthControlador {

    private final AuthService authService;

    public AuthControlador(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registro de una nueva cuenta
     *
     * @param datos Datos del formulario de registro, validados antes de entrar en el método
     * @return 201 Creado con los datos del usuario creado
     */
    @PostMapping("/registro")
    public ResponseEntity<TokenDto> registrar(@Valid @RequestBody RegistroDto datos) {
        TokenDto respuesta = authService.registrar(datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenDto> iniciarSesion(@Valid @RequestBody LoginDto data) {
        TokenDto token = authService.iniciarSesion(data);
        return ResponseEntity.ok(token);
    }

    /**
     * Devuelve los datos de la persona que ha iniciado sesion segun su token
     *
     * @param jwt token comprobado por Spring Security
     * @return 200 y datos de usuario
     */
    @GetMapping("/yo")
    public ResponseEntity<UsuarioDto> yo(@AuthenticationPrincipal Jwt jwt) {
        Long id = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(authService.obtenerUsuario(id));
    }

    /**
     * Modifica los datos de la persona que ha iniciado sesión
     *
     * @param jwt   Token
     * @param datos Datos nuevos del perfil
     * @return 200 y los datos actualizados
     */
    @PutMapping("/yo")
    public ResponseEntity<UsuarioDto> modificarPerfil(@AuthenticationPrincipal Jwt jwt,
                                                      @Valid @RequestBody PerfilEntradaDto datos) {
        Long id = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(authService.modificarPerfil(id, datos));
    }

    /**
     * Elimina la cuenta de la persona que ha iniciado sesión
     * Solo clientes
     *
     * @param jwt Token
     * @return 204 sin cuerpo
     */
    @DeleteMapping("/yo")
    public ResponseEntity<Void> eliminarCuenta(@AuthenticationPrincipal Jwt jwt) {
        Long id = Long.valueOf(jwt.getSubject());
        authService.eliminarCuenta(id);
        return ResponseEntity.noContent().build();
    }
}
