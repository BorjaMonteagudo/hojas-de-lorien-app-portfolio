package com.borjamonteagudo.lorien.cliente.repositorio

import com.borjamonteagudo.lorien.cliente.modelo.EdicionLectura
import com.borjamonteagudo.lorien.cliente.modelo.LecturaDiario
import com.borjamonteagudo.lorien.cliente.modelo.NuevaLectura
import com.borjamonteagudo.lorien.cliente.red.urlServidor
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

/**
 * Diario de lectura de la lectora con sesión iniciada
 */
class DiarioRepositorio(val cliente: HttpClient) {

    /** Lista las lecturas del diario */
    suspend fun listar(): List<LecturaDiario> =
        cliente.get("$urlServidor/api/diario").body()

    /** Añade lecturas al diario */
    suspend fun anadir(datos: NuevaLectura): LecturaDiario =
        cliente.post("$urlServidor/api/diario") {
            contentType(ContentType.Application.Json)
            setBody(datos)
        }.body()

    /** Modifica lectura de diario */
    suspend fun modificar(id: Long, datos: EdicionLectura): LecturaDiario =
        cliente.put("$urlServidor/api/diario/$id") {
            contentType(ContentType.Application.Json)
            setBody(datos)
        }.body()

    /** Elimina una lectura del diario */
    suspend fun eliminar(id: Long) {
        cliente.delete("$urlServidor/api/diario/$id")
    }
}