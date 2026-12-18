package com.borjamonteagudo.lorien.servidor.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class SecurityConfig {

    private final SecretKey claveJwt;

    public SecurityConfig(@Value("${lorien.jwt.secreto}") String secreto) {
        byte[] bytes = Base64.getDecoder().decode(secreto);
        this.claveJwt = new SecretKeySpec(bytes, "HmacSHA256");
    }

    /**
     * Define una cadena de filtros de seguridad que se ejecutan antes de los controladores
     * La API no usa sesiones ni cookies
     *
     * @param http objeto que proporciona spring para configurar la seguridad web
     * @return la cadena de filtros configurada
     * @throws Exception si falla la construcción de la configuracion
     */
    @Bean
    public SecurityFilterChain filtroSeguridadSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                //Sin sesiones, el servidor no recuerda quien ha iniciado sesion
                //Cada peticion trae su token
                .sessionManagement(sesion -> sesion
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                //Lee el token de la cabecera Authorization y lo comprueba con el JwtDecoder(firma y caducidad)
                .oauth2ResourceServer(servidor -> servidor
                        //configuracion uso del convertidor de roles
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorRoles())))
                //Lista de rutas
                .authorizeHttpRequests(rutas -> rutas
                        .requestMatchers(HttpMethod.GET, "/api/eventos/gestion", "/api/eventos/*/inscripciones", "/api/eventos/*/valoraciones", "/api/categorias/gestion").hasRole("LIBRERA")
                        .requestMatchers(HttpMethod.GET, "/api/libros/buscar").hasAnyRole("LIBRERA", "LECTOR")
                        .requestMatchers(HttpMethod.GET, "/api/eventos/**", "/api/categorias/**", "/api/novedades/**", "/api/libros/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/registro", "/api/auth/login", "/api/auth/recuperacion/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/categorias", "/api/eventos", "/api/novedades", "/api/libros").hasRole("LIBRERA")
                        .requestMatchers(HttpMethod.PUT, "/api/categorias/*", "/api/eventos/*", "/api/novedades/*").hasRole("LIBRERA")
                        .requestMatchers(HttpMethod.DELETE, "/api/categorias/*", "/api/eventos/*", "/api/novedades/*").hasRole("LIBRERA")
                        .requestMatchers("/api/estadisticas/**").hasRole("LIBRERA")
                        .requestMatchers(HttpMethod.DELETE, "/api/auth/yo").hasRole("LECTOR")
                        .requestMatchers(HttpMethod.POST, "/api/eventos/*/inscripcion", "/api/eventos/*/valoracion").hasRole("LECTOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/eventos/*/inscripcion").hasRole("LECTOR")
                        .requestMatchers(HttpMethod.GET, "/api/inscripciones/mias").hasRole("LECTOR")
                        .requestMatchers("/api/diario/**", "/api/deseos/**").hasRole("LECTOR") //(GET, POST, PUT y DELETE)
                        .requestMatchers(HttpMethod.PUT, "/api/inscripciones/*/gestion", "/api/eventos/*/cancelar").hasRole("LIBRERA")
                        .anyRequest().authenticated());

        return http.build();
    }

    /**
     * Codificador de constraseñas con BCrypt.
     * Genera un hash con salt aleatoria, dificulta ataques.
     *
     * @return codificador BCrypy que Spring inyectará en los servicios
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    //======================== JWT TOkens ============================================

    /**
     * Crea la firma de los tokens con la clase secreta (HS256)
     *
     * @return codificador que se usa en TokenService
     */
    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(claveJwt));
    }

    /**
     * Comprueba la firma si es correcta y la caducidad de los tokens JWT de las peticiones
     *
     * @return Decodificar que usa Spring Security
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(claveJwt)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    //=========================== "ROLE_ " Spring ======================================

    /**
     * Convierte el dato "rol" del token en la autoridad que entiende Srping Security
     *
     * @return convertidor
     */
    private JwtAuthenticationConverter convertidorRoles() {
        // Parte que saca las autoridades del token
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        // busca autoridades en el dato rol
        roles.setAuthoritiesClaimName("rol");
        // pone un prefijo personalizado en vez del "SCOPE_" por defecto
        roles.setAuthorityPrefix("ROLE_");
        //Convierte el token entero en el "usuario y sus autoridades"
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(roles);
        return convertidor;
    }
}
