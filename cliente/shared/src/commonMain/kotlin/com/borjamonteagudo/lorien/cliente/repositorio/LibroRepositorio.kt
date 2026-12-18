package com.borjamonteagudo.lorien.cliente.repositorio

import com.borjamonteagudo.lorien.cliente.modelo.Libro
import com.borjamonteagudo.lorien.cliente.modelo.LibroGoogle
import com.borjamonteagudo.lorien.cliente.red.urlServidor
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

/**
 * Repositorio de libros que se comunica con servidor
 */
class LibroRepositorio(val cliente: HttpClient) {

    /**
     * Obtener libros ordenados por nombres
     */
    suspend fun listarLibros(): List<Libro> {
        return cliente.get("$urlServidor/api/libros").body()
    }

    /**
     * Busca libros en Google Books 
     * GET /api/libros/buscar?q=texto
     */
    suspend fun buscarEnGoogle(texto: String): List<LibroGoogle> {
        return cliente.get("$urlServidor/api/libros/buscar") {
            parameter("q", texto)
        }.body()
    }

    /**
     * Guarda el libro elegido de Google Books (o devuelve el que ya estaba)
     * POST /api/libros
     */
    suspend fun guardar(libro: LibroGoogle): Libro {
        return cliente.post("$urlServidor/api/libros") {
            contentType(ContentType.Application.Json)
            setBody(libro)
        }.body()
    }
}