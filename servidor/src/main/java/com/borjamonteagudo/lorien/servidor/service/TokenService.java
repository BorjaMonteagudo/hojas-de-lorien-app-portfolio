package com.borjamonteagudo.lorien.servidor.service;

import com.borjamonteagudo.lorien.servidor.modelo.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Servicio que genera los token de inicio de sesion
 */
@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;

    private final long duracionDias;

    public TokenService(JwtEncoder jwtEncoder, @Value("${lorien.jwt.duracion-dias}") long duracionDias) {
        this.jwtEncoder = jwtEncoder;
        this.duracionDias = duracionDias;
    }

    /**
     * Genera un token firmado para el usuario
     * @param usuario usuario que ha iniciado sesion
     * @return token en forma de texto
     */
    public String generarToken(Usuario usuario) {

        Instant ahora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder() //Claim/datos del token
                .subject(usuario.getId().toString())  //Quien es -> usuario , sub es el id
                .claim("rol", usuario.getRol().toString()) //rol -> lector o librera
                .issuedAt(ahora) //Cuando se crea
                .expiresAt(ahora.plus(duracionDias, ChronoUnit.DAYS)) //Cuando expira
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build(); //Cabeza token, dice que algoritmo se firma

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
