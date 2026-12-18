package com.borjamonteagudo.lorien.cliente.ui.perfil

import cliente.shared.generated.resources.*
import org.jetbrains.compose.resources.StringResource

/**
 * Los tres textos legales de "Sobre a librería"
 */
enum class TextoLegal(val titulo: StringResource, val texto: StringResource) {
    AVISO_LEGAL(Res.string.legal_aviso_titulo, Res.string.legal_aviso_texto),
    PRIVACIDADE(Res.string.legal_privacidade_titulo, Res.string.legal_privacidade_texto),
    COOKIES(Res.string.legal_cookies_titulo, Res.string.legal_cookies_texto)
}