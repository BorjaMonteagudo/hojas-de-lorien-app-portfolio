package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.runtime.Composable
import com.borjamonteagudo.lorien.cliente.modelo.Evento

/**
 * Escritorio devuelve una funcion que no hace nada.
 */
@Composable
actual fun rememberAbrirCalendario(): (Evento) -> Unit = { }