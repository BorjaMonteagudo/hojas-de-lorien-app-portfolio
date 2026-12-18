package com.borjamonteagudo.lorien.servidor.externo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Envía correos con la API HTTP de Brevo (puerto 443)
 */
@Component
public class BrevoConector {
    private final RestClient restClient;
    private final String remitente;

    public BrevoConector(@Value("${brevo.clave}") String clave,
                         @Value("${brevo.remitente}") String remitente) {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.brevo.com/v3")
                .defaultHeader("api-key", clave)    //La clave va en una cabecera, no en la URL
                .build();
        this.remitente = remitente;
    }

    /**
     * Envía el código de recuperación
     *
     * @param email  Destinataria
     * @param nombre Su nombre para el saludo
     * @param codigo Código de 6 dígitos
     */
    public void enviarCodigo(String email, String nombre, String codigo) {
        String texto = "Ola, " + nombre + ":\n\n"
                + "O teu código para recuperar o contrasinal é: " + codigo + "\n\n"
                + "Caduca en 15 minutos. Se non o pediches ti, ignora este correo.\n\n"
                + "Hojas de Lórien";

        //El JSON que pide Brevo, montado con Map (Jackson lo convierte)
        Map<String, Object> cuerpo = Map.of(
                "sender", Map.of("name", "Hojas de Lórien", "email", remitente),
                "to", List.of(Map.of("email", email, "name", nombre)),
                "subject", "Código para recuperar o teu contrasinal",
                "textContent", texto
        );

        restClient.post()
                .uri("/smtp/email")
                .contentType(MediaType.APPLICATION_JSON)
                .body(cuerpo)
                .retrieve()
                .toBodilessEntity();   //Solo nos importa que vaya bien (201)
    }
}