package com.borjamonteagudo.lorien.cliente.red

import com.borjamonteagudo.lorien.cliente.sesion.Sesion
import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

/**
 * Cliente Http de la app (Único)
 * Convierte el Json de las respuestas en Objetos Kotlin
 */
val clienteHttp = HttpClient {
    //Si la respuesta no es un HttpStatus 2xx,(400,404,500...) lanza excepcion en vez de leer el cuerpo
    expectSuccess = true

    install(ContentNegotiation) {
        json(Json {
            //Si el servidor envia un campo que el modelo no tiene se ignora
            ignoreUnknownKeys = true
        })
    }

    // Si hay sesión, añade el token a TODAS las peticiones
    defaultRequest {
        Sesion.token?.let { token -> bearerAuth(token) }
    }

    // Si el servidor responde 401 y teníamos sesión, el token ya no vale (caducó):
    // se cierra la sesión y la persona pasa a invitado
    HttpResponseValidator {
        handleResponseExceptionWithRequest { excepcion, _ ->
            if (excepcion is ClientRequestException &&
                excepcion.response.status == HttpStatusCode.Unauthorized &&
                Sesion.token != null
            ) {
                Sesion.cerrar()
            }
        }
    }
}