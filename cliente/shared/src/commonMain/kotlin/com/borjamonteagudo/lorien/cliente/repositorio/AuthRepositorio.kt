package com.borjamonteagudo.lorien.cliente.repositorio

import com.borjamonteagudo.lorien.cliente.modelo.*
import com.borjamonteagudo.lorien.cliente.red.urlServidor
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

/**
 * Peticiones de autenticacion al servidor /api/auth
 */
class AuthRepositorio(private val cliente: HttpClient) {
    /**
     * Inicia sesion y devuelve el token y datos de usuario
     */
    suspend fun login(datos: DatosLogin): Token = cliente.post("$urlServidor/api/auth/login") {
        contentType(ContentType.Application.Json)
        setBody(datos)
    }.body()

    /**
     * Crea una cuenta de lector/a, devuelve lo mismo que el login, sesion queda iniciada al registrarse
     */
    suspend fun registro(datos: DatosRegistro): Token = cliente.post("$urlServidor/api/auth/registro") {
        contentType(ContentType.Application.Json)
        setBody(datos)
    }.body()

    /**
     * Modifica el perfil de la persona con sesión y devuelve sus datos actualizados
     */
    suspend fun modificarPerfil(datos: DatosPerfil): Usuario {
        return cliente.put("$urlServidor/api/auth/yo") {
            contentType(ContentType.Application.Json)
            setBody(datos)
        }.body()
    }

    /**
     * Elimina la cuenta de la persona con sesión
     */
    suspend fun eliminarCuenta() {
        cliente.delete("$urlServidor/api/auth/yo")
    }
    //Pasos de recuperacion de codigo
    /** Paso 1. POST /api/auth/recuperacion/solicitar →  solciitud del codigo*/
    suspend fun solicitarCodigo(email: String) {
        cliente.post("$urlServidor/api/auth/recuperacion/solicitar") {
            contentType(ContentType.Application.Json)
            setBody(SolicitudCodigo(email))
        }
    }

    /** Paso 2. POST …/verificar → { valido, intentosRestantes } -> verificar el codigo*/
    suspend fun verificarCodigo(email: String, codigo: String): ResultadoVerificacion =
        cliente.post("$urlServidor/api/auth/recuperacion/verificar") {
            contentType(ContentType.Application.Json)
            setBody(VerificacionCodigo(email, codigo))
        }.body()

    /** Paso 3. POST …/cambiar →Nueva contraseña-> 204, o 400 si el código ya no vale */
    suspend fun cambiarContrasena(email: String, codigo: String, nueva: String) {
        cliente.post("$urlServidor/api/auth/recuperacion/cambiar") {
            contentType(ContentType.Application.Json)
            setBody(CambioContrasena(email, codigo, nueva))
        }
    }
}