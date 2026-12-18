package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.runtime.Composable
import com.borjamonteagudo.lorien.cliente.modelo.Evento

/**
 * Devuelve una funcion que abre el calendario del dispositivo (Solo android)
 */
@Composable
expect fun rememberAbrirCalendario(): (Evento) -> Unit