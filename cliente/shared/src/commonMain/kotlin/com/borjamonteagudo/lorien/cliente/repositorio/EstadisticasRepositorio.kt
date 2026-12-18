package com.borjamonteagudo.lorien.cliente.repositorio

import com.borjamonteagudo.lorien.cliente.modelo.Estadisticas
import com.borjamonteagudo.lorien.cliente.red.urlServidor
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*

/**
 * Peticiones al servidor para las estadísticas
 */
class EstadisticasRepositorio(private val cliente: HttpClient) {

    /**
     * Petición de estadísticas a mostrar por pantalla
     */
    suspend fun obtener(): Estadisticas {
        return cliente.get("$urlServidor/api/estadisticas").body()
    }
}