package com.borjamonteagudo.lorien.cliente.ui.novedades

/**
 * De qué red es el enlace ("YOUTUBE", "INSTAGRAM" o null si es otra web) -- A desarrollar
 */
fun redDe(url: String?): String? {
    if (url == null) return null
    return when {
        url.contains("youtube.com") || url.contains("youtu.be") -> "YOUTUBE"
        url.contains("instagram.com") -> "INSTAGRAM"
        else -> null
    }
}

/**
 * Si el enlace es de un vídeo de YouTube, devuelve la dirección de su miniatura; si no, null.
 */
fun miniaturaYoutube(url: String?): String? {
    if (url == null) return null
    val idVideo = when {
        url.contains("watch?v=") -> url.substringAfter("watch?v=").substringBefore("&")
        url.contains("youtu.be/") -> url.substringAfter("youtu.be/").substringBefore("?")
        else -> return null
    }
    return "https://img.youtube.com/vi/$idVideo/hqdefault.jpg"
}