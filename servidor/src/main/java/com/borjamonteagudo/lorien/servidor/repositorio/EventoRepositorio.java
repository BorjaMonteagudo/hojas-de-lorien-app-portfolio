package com.borjamonteagudo.lorien.servidor.repositorio;

import com.borjamonteagudo.lorien.servidor.modelo.Categoria;
import com.borjamonteagudo.lorien.servidor.modelo.Evento;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio entidad Evento
 */
public interface EventoRepositorio extends JpaRepository<Evento, Long> {

    /**
     * Lista de eventos no cancelados y que empiezan despues de ahora, ordenados por fecha
     *
     * @param ahora Momento en el tiempo para buscar el evento
     * @return Lista de eventos
     */
    List<Evento> findByCanceladoFalseAndFechaHoraInicioAfterOrderByFechaHoraInicioAsc(LocalDateTime ahora);

    /**
     * Consulta eventos de cierta categoria, en el caso de borrar saber si tiene eventos y no permitir borrarlo
     *
     * @param categoria Categoria a buscar si existe
     * @return True si existe la categoria, false en caso contrario
     */
    boolean existsByCategoria(Categoria categoria);

    /**
     * Busca el evento y lo bloquea hasta que termine la transacción.
     *
     * @param id Id del evento
     * @return Evento o optional para manejo de excepciones
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Evento> findConBloqueoById(Long id);

    //Contador de eventos con una categoria
    long countByCategoria(Categoria categoria);
}
