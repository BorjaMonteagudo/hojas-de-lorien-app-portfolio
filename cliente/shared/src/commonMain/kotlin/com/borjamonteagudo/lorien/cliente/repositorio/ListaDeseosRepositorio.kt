package com.borjamonteagudo.lorien.cliente.repositorio

import com.borjamonteagudo.lorien.cliente.modelo.Deseo
import com.borjamonteagudo.lorien.cliente.modelo.LibroGoogle
import com.borjamonteagudo.lorien.cliente.red.urlServidor
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

/**
 * Lista de deseos del usuario con sesión iniciada
 */
class ListaDeseosRepositorio(val cliente: HttpClient) {

    /** Obtiene lista deseos */
    suspend fun listar(): List<Deseo> =
        cliente.get("$urlServidor/api/deseos").body()

    /** Añade un deseo a la lista de deseos del usuario */
    suspend fun anadir(libro: LibroGoogle): Deseo =
        cliente.post("$urlServidor/api/deseos") {
            contentType(ContentType.Application.Json)
            setBody(libro)
        }.body()

    /** Borra un item de la lista de deseos */
    suspend fun eliminar(id: Long) {
        cliente.delete("$urlServidor/api/deseos/$id")
    }
}