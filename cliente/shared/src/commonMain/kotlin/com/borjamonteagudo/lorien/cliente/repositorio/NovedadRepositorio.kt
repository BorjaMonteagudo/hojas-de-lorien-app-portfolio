package com.borjamonteagudo.lorien.cliente.repositorio

import com.borjamonteagudo.lorien.cliente.modelo.DatosNovedad
import com.borjamonteagudo.lorien.cliente.modelo.Novedad
import com.borjamonteagudo.lorien.cliente.red.urlServidor
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

/**
 * Peticiones al servidor para las novedades
 */
class NovedadRepositorio(private val cliente: HttpClient) {

    /**
     * Novedades, de la más reciente a la más antigua
     */
    suspend fun listar(): List<Novedad> {
        return cliente.get("$urlServidor/api/novedades").body()
    }

    /**
     * Buscar novedad por Id
     */
    suspend fun obtenerPorId(id: Long): Novedad {
        return cliente.get("$urlServidor/api/novedades/$id").body()
    }

    /**
     * Crea una novedad
     */
    suspend fun crear(datos: DatosNovedad): Novedad {
        return cliente.post("$urlServidor/api/novedades") {
            contentType(ContentType.Application.Json)
            setBody(datos)
        }.body()
    }

    /**
     * Modifica una novedad
     */
    suspend fun modificar(id: Long, datos: DatosNovedad): Novedad {
        return cliente.put("$urlServidor/api/novedades/$id") {
            contentType(ContentType.Application.Json)
            setBody(datos)
        }.body()
    }

    /**
     * Elimina una novedad
     */
    suspend fun eliminar(id: Long) {
        cliente.delete("$urlServidor/api/novedades/$id")
    }
}