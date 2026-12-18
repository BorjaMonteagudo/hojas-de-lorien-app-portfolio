package com.borjamonteagudo.lorien.cliente.repositorio

import com.borjamonteagudo.lorien.cliente.modelo.Categoria
import com.borjamonteagudo.lorien.cliente.modelo.CategoriaGestion
import com.borjamonteagudo.lorien.cliente.modelo.DatosCategoria
import com.borjamonteagudo.lorien.cliente.red.urlServidor
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

/**
 * Repositorio de Categoria, comunica con el API del servidor,
 * Recibe cliente Http constructor
 */
class CategoriaRepositorio(private val cliente: HttpClient) {
    /**
     * Categorias listado
     */
    suspend fun listarCategorias(): List<Categoria> {
        return cliente.get("$urlServidor/api/categorias").body()
    }

    /**
     * Crea categoria y devuelve la categoria creada con su id
     */
    suspend fun crearCategoria(datos: DatosCategoria): Categoria =
        cliente.post("$urlServidor/api/categorias") {
            contentType(ContentType.Application.Json)
            setBody(datos)
        }.body()

    /**
     * Modifica una categoria y devuelve la categoria modificada
     */
    suspend fun modificarCategoria(id: Long, datos: DatosCategoria): Categoria =
        cliente.put("$urlServidor/api/categorias/$id") {
            contentType(ContentType.Application.Json)
            setBody(datos)
        }.body()

    /**
     * Elimina una categoria
     * 409 si tiene eventos
     */
    suspend fun eliminarCategoria(id: Long) {
        cliente.delete("$urlServidor/api/categorias/$id")
    }

    /**
     * Categorías con el número de eventos de cada una
     */
    suspend fun listarGestion(): List<CategoriaGestion> {
        return cliente.get("$urlServidor/api/categorias/gestion").body()
    }
}

