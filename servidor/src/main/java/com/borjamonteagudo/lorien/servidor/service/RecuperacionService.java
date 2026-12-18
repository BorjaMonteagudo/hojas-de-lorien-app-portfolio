package com.borjamonteagudo.lorien.servidor.service;

import com.borjamonteagudo.lorien.servidor.dto.entrada.CambioContrasenaDto;
import com.borjamonteagudo.lorien.servidor.dto.entrada.SolicitudCodigoDto;
import com.borjamonteagudo.lorien.servidor.dto.entrada.VerificacionCodigoDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.VerificacionDto;
import com.borjamonteagudo.lorien.servidor.exception.DatosNoValidosException;
import com.borjamonteagudo.lorien.servidor.externo.BrevoConector;
import com.borjamonteagudo.lorien.servidor.modelo.CodigoRecuperacion;
import com.borjamonteagudo.lorien.servidor.repositorio.CodigoRecuperacionRepositorio;
import com.borjamonteagudo.lorien.servidor.repositorio.UsuarioRepositorio;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

import org.slf4j.Logger;

/**
 * Service de recuperacion de la contraseña
 */
@Service
public class RecuperacionService {
    private static final Logger log = LoggerFactory.getLogger(RecuperacionService.class);
    private static final int MAX_INTENTOS = 3;
    private static final SecureRandom ALEATORIO = new SecureRandom();   //Aleatorio seguro, no Random

    private final UsuarioRepositorio usuarioRepositorio;
    private final CodigoRecuperacionRepositorio codigoRepositorio;
    private final PasswordEncoder passwordEncoder;
    private final BrevoConector brevoConector;

    public RecuperacionService(UsuarioRepositorio usuarioRepositorio,
                               CodigoRecuperacionRepositorio codigoRepositorio,
                               PasswordEncoder passwordEncoder, BrevoConector brevoConector) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.codigoRepositorio = codigoRepositorio;
        this.passwordEncoder = passwordEncoder;
        this.brevoConector = brevoConector;
    }

    /**
     * Paso 1. Si el correo existe, crea un código nuevo (anula los anteriores) y lo envía.
     * Si no existe, no hace nada: el controlador responde lo mismo en los dos casos
     *
     * @param datos Correo escrito
     */
    @Transactional
    public void solicitarCodigo(SolicitudCodigoDto datos) {
        String email = datos.getEmail().trim().toLowerCase();
        usuarioRepositorio.findByEmail(email).ifPresent(usuario -> {
            //Solo vale el último código ("Reenviar codigo" anula el anterior)
            codigoRepositorio.findByUsuarioIdAndUsadoFalse(usuario.getId())
                    .forEach(anterior -> anterior.setUsado(true));

            String codigo = String.format("%06d", ALEATORIO.nextInt(1_000_000));   //siempre 6 cifras
            codigoRepositorio.save(new CodigoRecuperacion(usuario, passwordEncoder.encode(codigo)));

            try {
                brevoConector.enviarCodigo(usuario.getEmail(), usuario.getNombre(), codigo);
            } catch (Exception e) {
                log.error("Non se puido enviar o código de recuperación: {}", e.getMessage());
            }
        });
    }

    /**
     * Paso 2. Comprueba el código. Si falla, gasta un intento, al tercer fallo el código deja de valer
     *
     * @param datos Correo y código
     * @return Si es válido y cuántos intentos quedan
     */
    @Transactional
    public VerificacionDto verificarCodigo(VerificacionCodigoDto datos) {
        Optional<CodigoRecuperacion> vigente = buscarVigente(datos.getEmail());
        if (vigente.isEmpty()) {
            return new VerificacionDto(false, 0);   //No existe, caducado o ya usado: hay que pedir otro
        }
        CodigoRecuperacion codigo = vigente.get();
        if (passwordEncoder.matches(datos.getCodigo(), codigo.getCodigoHash())) {
            return new VerificacionDto(true, MAX_INTENTOS - codigo.getIntentos());
        }
        codigo.setIntentos(codigo.getIntentos() + 1);
        if (codigo.getIntentos() >= MAX_INTENTOS) {
            codigo.setUsado(true);   //Agotado
        }
        return new VerificacionDto(false, MAX_INTENTOS - codigo.getIntentos());
    }

    /**
     * Paso 3. Vuelve a comprobar el código y cambia la contraseña. El código queda usado
     *
     * @param datos Correo, código y contraseña nueva
     * @throws DatosNoValidosException si el código no es válido o caducó (400)
     */
    @Transactional
    public void cambiarContrasena(CambioContrasenaDto datos) {
        CodigoRecuperacion codigo = buscarVigente(datos.getEmail())
                .filter(c -> passwordEncoder.matches(datos.getCodigo(), c.getCodigoHash()))
                .orElseThrow(() -> new DatosNoValidosException("El código no es válido o ha caducado"));

        codigo.getUsuario().setContrasenaHash(passwordEncoder.encode(datos.getContrasenaNueva()));
        codigo.setUsado(true);   //Sin save: dirty checking
    }

    /**
     * Último código sin usar y sin caducar de ese correo (vacío si no hay)
     */
    private Optional<CodigoRecuperacion> buscarVigente(String emailEscrito) {
        String email = emailEscrito.trim().toLowerCase();
        return usuarioRepositorio.findByEmail(email)
                .flatMap(usuario -> codigoRepositorio.findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(usuario.getId()))
                .filter(codigo -> codigo.getFechaCaducidad().isAfter(LocalDateTime.now()));
    }
}