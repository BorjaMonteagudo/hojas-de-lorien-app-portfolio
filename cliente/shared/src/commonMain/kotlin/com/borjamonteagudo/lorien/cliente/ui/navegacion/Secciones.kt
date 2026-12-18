package com.borjamonteagudo.lorien.cliente.ui.navegacion

import cliente.shared.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

/**
 * Sección de navegación: a que ruta lleva, su icono y su nombre
 */
data class SeccionNav(
    val ruta: Any,
    val icono: DrawableResource,
    val nombre: StringResource
)

/**
 * Secciones de la barra inferior
 */
val seccionesLectores = listOf(
    SeccionNav(RutaEventos, Res.drawable.icono_eventos, Res.string.nav_eventos),
    SeccionNav(RutaReservas, Res.drawable.icono_reservas, Res.string.nav_reservas),
    SeccionNav(RutaNovedades, Res.drawable.icono_novidades, Res.string.nav_novidades),
    SeccionNav(RutaPerfil, Res.drawable.icono_perfil, Res.string.nav_perfil)
)

/**
 * Secciones del menu lateral de escritorio
 */
val seccionesLibrera = listOf(
    SeccionNav(RutaEventos, Res.drawable.icono_eventos, Res.string.nav_eventos),
    SeccionNav(RutaCategorias, Res.drawable.icono_categorias, Res.string.nav_categorias),
    SeccionNav(RutaNovedades, Res.drawable.icono_novidades, Res.string.nav_novidades),
    SeccionNav(RutaEstatisticas, Res.drawable.icono_estatisticas, Res.string.nav_estatisticas)
)