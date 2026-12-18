package com.borjamonteagudo.lorien.cliente.repositorio

import com.borjamonteagudo.lorien.cliente.modelo.*
import com.borjamonteagudo.lorien.cliente.red.urlServidor
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class InscripcionRepositorio(private val cliente: HttpClient) {
    /**
     * Peticion post para inscribirse en un evento
     */
    suspend fun inscribirse(eventoId: Long): Inscripcion {
        return cliente.post("$urlServidor/api/eventos/$eventoId/inscripcion").body()
    }

    /**
     * Peticion delete para cancelar una inscripcion
     */
    suspend fun cancelarInscripcion(eventoId: Long): Inscripcion {
        return cliente.delete("$urlServidor/api/eventos/$eventoId/inscripcion").body()
    }

    /**
     * Peticion get para obtener las reservas del usuario
     */
    suspend fun misReservas(): List<Inscripcion> {
        return cliente.get("$urlServidor/api/inscripciones/mias").body()
    }

    /**
     * Inscritos en un evento
     */
    suspend fun listarInscritos(id: Long): InscritosEvento {
        return cliente.get("$urlServidor/api/eventos/$id/inscripciones").body()
    }

    /**
     * Valoraciones de un evento
     */
    suspend fun listarValoraciones(id: Long): ValoracionesEvento {
        return cliente.get("$urlServidor/api/eventos/$id/valoraciones").body()
    }

    /**
     * Marca asistencia y pago de una persona confirmada
     */
    suspend fun registrarAsistenciaPago(inscripcionId: Long, datos: DatosAsistenciaPago): Inscrito {
        return cliente.put("$urlServidor/api/inscripciones/${inscripcionId}/gestion") {
            contentType(ContentType.Application.Json)
            setBody(datos)
        }.body()
    }

    /**
     * Peticion post para valorar un evento al que se asistio
     */
    suspend fun valorar(eventoId: Long, datos: DatosValoracion): Inscripcion {
        return cliente.post("$urlServidor/api/eventos/$eventoId/valoracion") {
            contentType(ContentType.Application.Json)
            setBody(datos)
        }.body()
    }
}