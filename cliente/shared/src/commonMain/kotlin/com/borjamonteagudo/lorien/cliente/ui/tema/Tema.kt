package com.borjamonteagudo.lorien.cliente.ui.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Papeles de color de Material 3 con los colores de la guía de estilo.
 */
private val coloresLorien = lightColorScheme(
    // Color principal: botones principales, elementos activos
    primary = Primario,
    onPrimary = Fondo,
    primaryContainer = Contenedor,
    onPrimaryContainer = PrimarioOscuro,

    // Color secundario: ocres y dorados
    secondary = Ocre,
    onSecondary = Fondo,
    secondaryContainer = OroClaro,
    onSecondaryContainer = Ocre,

    // Fondos y superficies
    background = Fondo,
    onBackground = Texto,
    surface = Fondo,
    onSurface = Texto,
    surfaceVariant = SuperficieVariante,
    onSurfaceVariant = TextoSecundario,
    surfaceContainerLowest = Fondo,
    surfaceContainerLow = FondoCalido,
    surfaceContainer = FondoCalido,
    surfaceContainerHigh = SuperficieVariante,
    surfaceContainerHighest = SuperficieVariante,

    // Bordes
    outline = Borde,
    outlineVariant = Borde,

    // Errores y acciones destructivas
    error = Error,
    onError = Fondo,
    errorContainer = ErrorFondo,
    onErrorContainer = Error,
)

/**
 * Tema de Hojas de Lórien. Toda la app se dibuja dentro de él,
 * así cada componente usa los colores y la tipografía de la guía.
 */
@Composable
fun LorienTema(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = coloresLorien,
        typography = tipografia(),
        content = contenido
    )
}