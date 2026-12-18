package com.borjamonteagudo.lorien.cliente.ui.tema

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import cliente.shared.generated.resources.*
import org.jetbrains.compose.resources.Font

/**
 * Familia Manrope:
 * Cada uno con su peso
 */
@Composable
fun manrope(): FontFamily = FontFamily(
    Font(Res.font.manrope_regular, FontWeight.Normal),
    Font(Res.font.manrope_medium, FontWeight.Medium),
    Font(Res.font.manrope_semibold, FontWeight.SemiBold),
    Font(Res.font.manrope_bold, FontWeight.Bold),
    Font(Res.font.manrope_extrabold, FontWeight.ExtraBold),
)

/**
 * Familia Cinzel solo para el nombre de la marca (Nombre librería)
 */
@Composable
fun cinzel(): FontFamily = FontFamily(
    Font(Res.font.cinzel_bold, FontWeight.Bold)
)

/**
 * Lora cursiva para la frase de la pantalla de arranque
 */
@Composable
fun lora(): FontFamily = FontFamily(
    Font(Res.font.Lora_Italic, FontWeight.Normal, FontStyle.Italic)
)

/**
 * Papeles de texto de Material 3 con los tamaños y pesos
 * de la guía de estilo.
 */
@Composable
fun tipografia(): Typography {
    val manrope = manrope()
    return Typography(
        // Título de pantalla (móvil)
        headlineLarge = TextStyle(
            fontFamily = manrope,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 40.sp,
            lineHeight = 39.sp,
            letterSpacing = (-1.6).sp
        ),
        // Título del detalle
        headlineMedium = TextStyle(
            fontFamily = manrope,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            lineHeight = 34.sp
        ),
        // Frase bajo el título de pantalla
        bodyLarge = TextStyle(
            fontFamily = manrope,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.8.sp
        ),
        // Título de sección
        titleLarge = TextStyle(
            fontFamily = manrope,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 21.sp,
            lineHeight = 28.sp
        ),
        // Título de tarjeta
        titleMedium = TextStyle(
            fontFamily = manrope,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            lineHeight = 24.sp
        ),
        // Cabecera de mes en la lista ("Outubro 2026")
        titleSmall = TextStyle(
            fontFamily = manrope,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            lineHeight = 18.sp
        ),
        // Cuerpo
        bodyMedium = TextStyle(
            fontFamily = manrope,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 22.sp
        ),
        // Texto secundario
        bodySmall = TextStyle(
            fontFamily = manrope,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        // Botón
        labelLarge = TextStyle(
            fontFamily = manrope,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        // Etiqueta superior (se escribe en mayúsculas con .uppercase())
        labelSmall = TextStyle(
            fontFamily = manrope,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            letterSpacing = 1.5.sp
        ),
    )
}