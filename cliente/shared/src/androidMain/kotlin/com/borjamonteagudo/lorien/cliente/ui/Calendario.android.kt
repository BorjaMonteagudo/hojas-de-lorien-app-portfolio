package com.borjamonteagudo.lorien.cliente.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.detalle_direccion
import cliente.shared.generated.resources.marca_nombre
import com.borjamonteagudo.lorien.cliente.modelo.Evento
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.jetbrains.compose.resources.stringResource

/**
 * Abre el app del calendario en el movil del usuario
 */
@Composable
actual fun rememberAbrirCalendario(): (Evento) -> Unit {
    //Context de android para abrir otra app
    val contexto = LocalContext.current
    //Los textos se leen aqui (en la parte @Composable), no dentro de la funcion que se devuelve =======================================
    val lugar = "${stringResource(Res.string.marca_nombre)}, ${stringResource(Res.string.detalle_direccion)}"

    return remember(contexto, lugar) {
        { evento ->
            //Las fechas del servidor son "2026-11-14T19:00:00" en milisegundos, que es lo que pide Android
            val zona = TimeZone.currentSystemDefault()
            val inicio = LocalDateTime.parse(evento.fechaHoraInicio).toInstant(zona).toEpochMilliseconds()
            val fin = LocalDateTime.parse(evento.fechaHoraFin).toInstant(zona).toEpochMilliseconds()

            val intent = Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
                putExtra(CalendarContract.Events.TITLE, evento.titulo)
                putExtra(CalendarContract.Events.EVENT_LOCATION, lugar)
                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, inicio)
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, fin)
            }

            try {
                contexto.startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                //Si el movil no tiene ninguna app de calendario, no se hace nada
                println("Non hai app de calendario: $e")
            }
        }
    }
}