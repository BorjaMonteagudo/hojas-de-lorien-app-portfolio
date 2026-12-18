package com.borjamonteagudo.lorien.cliente.repositorio

import com.borjamonteagudo.lorien.cliente.modelo.DatosEvento
import com.borjamonteagudo.lorien.cliente.modelo.Evento
import com.borjamonteagudo.lorien.cliente.modelo.EventoGestion
import com.borjamonteagudo.lorien.cliente.red.urlServidor
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

/**
 * Repositorio de eventos. Comunica con API del servidor
 * Recibe el cliente HTTP en el constructor
 */
class EventoRepositorio(private val cliente: HttpClient) {
    /**
     * Proximos eventos por fecha no cancelados
     * GET /api/eventos
     */
    suspend fun listarProximos(): List<Evento> {
        return cliente.get("$urlServidor/api/eventos").body()
    }

    /**
     * Método que obtiene un evento por id
     * GET /api/eventos/{id}
     */
    suspend fun obtenerPorId(id: Long): Evento {
        return cliente.get("$urlServidor/api/eventos/$id").body()
    }

    /**
     * Método que envia datos para crear evento
     */
    suspend fun crearEvento(datos: DatosEvento): Evento {
        return cliente.post("$urlServidor/api/eventos") {
            contentType(ContentType.Application.Json)
            setBody(datos)
        }.body()
    }

    /**
     * Método que envia una lista de datos para la gestionn de eventos
     */
    suspend fun listarGestion(): List<EventoGestion> {
        return cliente.get("$urlServidor/api/eventos/gestion").body()
    }

    /**
     * Metodo que cancela evento
     */
    suspend fun cancelar(id: Long) {
        cliente.put("$urlServidor/api/eventos/$id/cancelar")
    }

    /**
     * Metodo que elimina un evento
     */
    suspend fun eliminar(id: Long) {
        cliente.delete("$urlServidor/api/eventos/$id")
    }

    /**
     * Petición para modificar un evento
     */
    suspend fun modificar(id: Long, datos: DatosEvento): Evento {
        return cliente.put("$urlServidor/api/eventos/$id") {
            contentType(ContentType.Application.Json)
            setBody(datos)
        }.body()
    }
}