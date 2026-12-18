package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.runtime.Composable
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.dias_semana
import cliente.shared.generated.resources.meses_cortos
import cliente.shared.generated.resources.meses_largos
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringArrayResource
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Funciones para mostrar las fechas que envia el servidor
 * Plantilla ->"2026-10-20T17:00:00"
 * año 0–3 · mes 5–6 · día 8–9 · hora 11–15
 */

/**
 * Dia del mes -> 10
 */
fun diaDe(fecha: String): String = fecha.substring(8, 10)

/**
 * Mes abreviado -> "XAN"
 */
@Composable
fun mesCortoDe(fecha: String): String {
    val numeroMes = fecha.substring(5, 7).toInt()
    return stringArrayResource(Res.array.meses_cortos)[numeroMes - 1]
}

/**
 * Hora -> "17:00"
 */
fun horaDe(fecha: String): String = fecha.substring(11, 16)

/**
 * Mes y año -> Outubro 2026
 */
@Composable
fun mesYAnoDe(fecha: String): String {
    val numerosMes = fecha.substring(5, 7).toInt()
    val mes = stringArrayResource(Res.array.meses_largos)[numerosMes - 1]
    val ano = fecha.substring(0, 4)

    return "$mes $ano"
}

/**
 * Dia, mes y año -> "8 outubro 2026"
 */
@Composable
fun fechaDe(fecha: String): String {
    val dia = diaDe(fecha).toInt()
    val numeroMes = fecha.substring(5, 7).toInt()
    val mes = stringArrayResource(Res.array.meses_largos)[numeroMes - 1].lowercase()
    val ano = fecha.substring(0, 4)
    return "$dia $mes $ano"
}

/**
 * Convierte la fecha que escribe usuario (dd/mm/aaaa) en un LocalDate
 * Para después dar el formato del servidor ("2026-11-12")
 */
fun fechaDesdeTexto(texto: String): LocalDate? {
    val partes = texto.trim().split("/")
    if (partes.size != 3 || partes[2].length != 4) return null
    return try {
        LocalDate(partes[2].toInt(), partes[1].toInt(), partes[0].toInt())
    } catch (e: Exception) {
        null   //Letras, o un día que no existe
    }
}

/**
 * Convierte la fecha en un texto del campo (editar lectura)
 */
fun textoDesdeFecha(fecha: String): String =
    "${fecha.substring(8, 10)}/${fecha.substring(5, 7)}/${fecha.substring(0, 4)}"

/**
 * Fecha de hoy segun el reloj y zona horaria
 */
@OptIn(ExperimentalTime::class)
fun hoy(): LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

/**
 * Con el dia de la semana -> "Xoves, 15 outubro 2026"
 */
@Composable
fun fechaConDiaSemanaDe(fecha: String): String {
    //dayOfWeek: MONDAY, TUESDAY... -> ordinal: 0 (luns), 1 (martes)...
    val numeroDia = LocalDateTime.parse(fecha).dayOfWeek.ordinal
    val diaSemana = stringArrayResource(Res.array.dias_semana)[numeroDia]
    return "$diaSemana, ${fechaDe(fecha)}"
}

/**
 * Compara la fecha de fin con la hora actual del dispositivo.
 */
@OptIn(ExperimentalTime::class)
fun yaTermino(fechaFin: String): Boolean {
    val fin = LocalDateTime.parse(fechaFin)
    val ahora = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    return fin < ahora
}