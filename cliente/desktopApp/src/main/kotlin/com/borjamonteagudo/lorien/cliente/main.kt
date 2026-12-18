package com.borjamonteagudo.lorien.cliente


import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.logo_icono
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Hojas de Lórien",
        icon = painterResource(Res.drawable.logo_icono),
        state = rememberWindowState(placement = WindowPlacement.Maximized)
    ) {
        App()
    }
}