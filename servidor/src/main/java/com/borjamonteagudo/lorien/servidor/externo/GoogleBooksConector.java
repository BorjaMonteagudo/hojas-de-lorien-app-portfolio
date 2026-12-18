package com.borjamonteagudo.lorien.servidor.externo;

import com.borjamonteagudo.lorien.servidor.dto.google.GoogleBooksRespuesta;
import com.borjamonteagudo.lorien.servidor.dto.salida.LibroGoogleDto;
import com.borjamonteagudo.lorien.servidor.exception.ServicioExternoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Comparator;
import java.util.List;

/**
 * Conecta con la API de Google Books para buscar libros
 */
@Component
public class GoogleBooksConector {
    private static final Logger log = LoggerFactory.getLogger(GoogleBooksConector.class);
    private final RestClient restClient;
    private final String clave;

    public GoogleBooksConector(@Value("${google.books.clave}") String clave) {
        this.restClient = RestClient.builder()
                .baseUrl("https://www.googleapis.com/books/v1")
                .build();
        this.clave = clave;
    }

    /**
     * Busca libros en Google Books y los ordena por idioma
     *
     * @param texto Libro buscado
     * @return Lista de libros con coincidencias, o lista vacía si no hay resultados
     */
    public List<LibroGoogleDto> buscar(String texto) {
        GoogleBooksRespuesta respuesta;
        try {
            respuesta = restClient.get()
                    .uri(uri -> uri.path("/volumes")
                            .queryParam("q", prepararBusqueda(texto))
                            .queryParam("maxResults", 20)
                            .queryParam("printType", "books")
                            .queryParam("key", clave)
                            .build())
                    .retrieve()
                    .body(GoogleBooksRespuesta.class);
        } catch (RestClientException e) {
            log.warn("Fallo al buscar en Google Books: {}", e.getMessage());
            throw new ServicioExternoException("Non se puido buscar en Google Books. Proba de novo máis tarde.");
        }
        //Sin resultados, Google no manda "items"
        if (respuesta == null || respuesta.items() == null) return List.of();

        return respuesta.items().stream()
                .filter(item -> item.volumeInfo() != null && item.volumeInfo().title() != null)
                //Orden por números de menor a mayor, 0,1,2 (idiomas - > prioridadIdioma)
                .sorted(Comparator.comparingInt(item -> prioridadIdioma(item.volumeInfo().language())))
                .map(LibroGoogleDto::new)
                .toList();
    }

    //Orden de los idiomas, gallego (0), castellano (1), el resto (2)
    private int prioridadIdioma(String idioma) {
        if ("gl".equals(idioma)) return 0;
        if ("es".equals(idioma)) return 1;
        return 2;
    }

    //Metodo para buscar el libro por isbn
    private String prepararBusqueda(String texto) {
        String soloNumeros = texto.replace("-", "").replace(" ", "");
        boolean esIsbn = soloNumeros.matches("\\d{13}|\\d{9}[\\dXx]");
        return esIsbn ? "isbn:" + soloNumeros : texto;
    }
}
