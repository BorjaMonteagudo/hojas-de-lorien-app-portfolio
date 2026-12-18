package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.cancelar
import cliente.shared.generated.resources.global_confirmar
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

//Milisegundos de un día
private const val MS_DIA = 86_400_000L

/**
 * Campo de fecha que se elige con calendario y reloj en vez de escribirla
 * Con soloFecha abre solo el calendario (diario)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoFechaHora(
    etiqueta: String,
    valor: String,
    alCambiar: (String) -> Unit,
    ejemplo: String,
    modifier: Modifier = Modifier,
    soloFecha: Boolean = false
) {
    //0 nada abierto, 1 calendario, 2 reloj
    var paso by remember { mutableStateOf(0) }
    var diaElegido by remember { mutableStateOf<LocalDate?>(null) }

    Box(modifier = modifier) {
        CampoTexto(
            etiqueta = etiqueta,
            valor = valor,
            alCambiar = {},
            ejemplo = ejemplo,
            modifier = Modifier.fillMaxWidth()
        )
        //Capa encima del campo para abrir el calendario al pulsar
        Box(modifier = Modifier.matchParentSize().clickable { paso = 1 })
    }

    //Calendario
    if (paso == 1) {
        val estadoFecha = rememberDatePickerState(initialSelectedDateMillis = milisDelTexto(valor))
        DatePickerDialog(
            onDismissRequest = { paso = 0 },
            confirmButton = {
                TextButton(onClick = {
                    val ms = estadoFecha.selectedDateMillis
                    if (ms != null) {
                        val dia = LocalDate.fromEpochDays(ms / MS_DIA)
                        if (soloFecha) {
                            alCambiar(textoDesdeFecha(dia.toString()))
                            paso = 0
                        } else {
                            diaElegido = dia
                            paso = 2
                        }
                    }
                }) { Text(stringResource(Res.string.global_confirmar)) }
            },
            dismissButton = {
                TextButton(onClick = { paso = 0 }) { Text(stringResource(Res.string.cancelar)) }
            }
        ) {
            DatePicker(state = estadoFecha)
        }
    }

    //Reloj de 24 horas
    if (paso == 2) {
        val estadoHora = rememberTimePickerState(
            initialHour = horaDelTexto(valor),
            initialMinute = minutoDelTexto(valor),
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { paso = 0 },
            confirmButton = {
                TextButton(onClick = {
                    val dia = diaElegido
                    if (dia != null) {
                        alCambiar("$dia ${dosCifras(estadoHora.hour)}:${dosCifras(estadoHora.minute)}")
                    }
                    paso = 0
                }) { Text(stringResource(Res.string.global_confirmar)) }
            },
            dismissButton = {
                TextButton(onClick = { paso = 0 }) { Text(stringResource(Res.string.cancelar)) }
            },
            text = { TimePicker(state = estadoHora) }
        )
    }
}

/**
 * Pasa el texto del campo a milisegundos para marcar el día en el calendario
 * Sirve para el formato del diario y para el de eventos
 */
private fun milisDelTexto(valor: String): Long? {
    val fecha = fechaDesdeTexto(valor)
        ?: runCatching { LocalDate.parse(valor.substring(0, 10)) }.getOrNull()
    return fecha?.let { it.toEpochDays() * MS_DIA }
}

/** Hora del campo, si está vacío las 18 */
private fun horaDelTexto(valor: String): Int =
    runCatching { valor.substring(11, 13).toInt() }.getOrDefault(18)

/** Minutos del campo, si está vacío 0 */
private fun minutoDelTexto(valor: String): Int =
    runCatching { valor.substring(14, 16).toInt() }.getOrDefault(0)

/** Añade un cero delante si hace falta, 9 pasa a 09 */
private fun dosCifras(n: Int): String = n.toString().padStart(2, '0')