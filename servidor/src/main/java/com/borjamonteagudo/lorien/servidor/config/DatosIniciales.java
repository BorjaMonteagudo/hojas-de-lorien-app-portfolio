package com.borjamonteagudo.lorien.servidor.config;

import com.borjamonteagudo.lorien.servidor.modelo.*;
import com.borjamonteagudo.lorien.servidor.repositorio.CategoriaRepositorio;
import com.borjamonteagudo.lorien.servidor.repositorio.EventoRepositorio;
import com.borjamonteagudo.lorien.servidor.repositorio.LibroRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Clase para crear datos en la base de datos para pruebas, implementa CommandLineRunner de spring para que cargue
 * cada vez que arranca el programa
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final CategoriaRepositorio categoriaRepositorio;
    private final LibroRepositorio libroRepositorio;
    private final EventoRepositorio eventoRepositorio;

    public DatosIniciales(CategoriaRepositorio categoriaRepositorio, LibroRepositorio libroRepositorio, EventoRepositorio eventoRepositorio) {
        this.categoriaRepositorio = categoriaRepositorio;
        this.libroRepositorio = libroRepositorio;
        this.eventoRepositorio = eventoRepositorio;
    }

    @Override
    public void run(String... args) throws Exception {
        // Evito que se vuelvan a cargar los datos cada vez que arranca la app
        if (categoriaRepositorio.count() > 0) {
            return;
        }

        // Categorías: dos de club y dos de taller
        Categoria novelaHistorica = categoriaRepositorio.save(
                new Categoria("Novela histórica", TipoCategoria.CLUB, null));

        Categoria novelaFantasia = categoriaRepositorio.save(
                new Categoria("Fantasía", TipoCategoria.CLUB, null));

        Categoria crochet = categoriaRepositorio.save(
                new Categoria("Crochet", TipoCategoria.TALLER, "crochet"));

        Categoria encuadernacion = categoriaRepositorio.save(
                new Categoria("Encuadernación", TipoCategoria.TALLER, "encuadernacion"));

        // Libros (el id de Google Books es inventado hasta conectar la API)
        Libro libro = libroRepositorio.save(
                new Libro("prueba-001", null, "Libro de prueba", "Autor de prueba", null, "Sinopsis de prueba."));

        Libro hobbit = libroRepositorio.save(
                new Libro("prueba-002", null, "El hobbit", "J. R. R. Tolkien", null,
                        "Bilbo deja su casa para un viaje lleno de peligros."));

        // Fechas relativas al día de hoy, para que los eventos sigan siendo futuros
        LocalDateTime semanaQueViene = LocalDateTime.now()
                .plusWeeks(1).withHour(18).withMinute(30).withSecond(0).withNano(0);
        LocalDateTime mesQueViene = LocalDateTime.now()
                .plusMonths(1).withHour(19).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime haceDosSemanas = LocalDateTime.now()
                .minusWeeks(2).withHour(18).withMinute(30).withSecond(0).withNano(0);

        // 1. Club presencial, la semana que viene
        eventoRepositorio.save(new Evento(novelaHistorica, libro,
                "Club de novela histórica", "Comentamos el libro del mes.",
                semanaQueViene, semanaQueViene.plusMinutes(90),
                Modalidad.PRESENCIAL, null, 12, new BigDecimal("5.00")));

        // 2. Taller presencial, dos días después
        LocalDateTime inicioCrochet = semanaQueViene.plusDays(2).withHour(17).withMinute(0);
        eventoRepositorio.save(new Evento(crochet, null,
                "Taller de crochet", "Iniciación: puntos básicos y un marcapáginas.",
                inicioCrochet, inicioCrochet.plusHours(2),
                Modalidad.PRESENCIAL, null, 8, new BigDecimal("15.00")));

        // 3. Club en línea (sin aforo ni precio, con enlace)
        LocalDateTime inicioEnLinea = semanaQueViene.plusDays(4).withHour(20).withMinute(0);
        eventoRepositorio.save(new Evento(novelaFantasia, hobbit,
                "Club de fantasía en línea", "Sesión en directo con nuestra colaboradora.",
                inicioEnLinea, inicioEnLinea.plusHours(1),
                Modalidad.ONLINE, "https://www.patreon.com/lorien", null, null));

        // 4. Taller presencial, el mes que viene
        eventoRepositorio.save(new Evento(encuadernacion, null,
                "Taller de encuadernación", "Cose tu propia libreta a mano.",
                mesQueViene, mesQueViene.plusHours(2),
                Modalidad.PRESENCIAL, null, 6, new BigDecimal("25.00")));

        // 5. Club presencial, el mes que viene
        LocalDateTime inicioFantasia = mesQueViene.plusDays(3);
        eventoRepositorio.save(new Evento(novelaFantasia, hobbit,
                "Club de fantasía", "Primera parte de «El hobbit».",
                inicioFantasia, inicioFantasia.plusMinutes(90),
                Modalidad.PRESENCIAL, null, 10, new BigDecimal("5.00")));

        // 6. Evento cancelado (no debe salir en el listado)
        LocalDateTime inicioCancelado = semanaQueViene.plusDays(5).withHour(17).withMinute(0);
        Evento cancelado = new Evento(crochet, null,
                "Taller de crochet (2º turno)", "Segundo turno del taller.",
                inicioCancelado, inicioCancelado.plusHours(2),
                Modalidad.PRESENCIAL, null, 8, new BigDecimal("15.00"));
        cancelado.setCancelado(true);
        eventoRepositorio.save(cancelado);

        // 7. Evento pasado (no debe salir en el listado; servirá para el historial)
        eventoRepositorio.save(new Evento(novelaHistorica, libro,
                "Club de novela histórica (septiembre)", "Sesión anterior del club.",
                haceDosSemanas, haceDosSemanas.plusMinutes(90),
                Modalidad.PRESENCIAL, null, 12, new BigDecimal("5.00")));
    }
}