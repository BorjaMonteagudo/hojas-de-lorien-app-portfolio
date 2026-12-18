package com.borjamonteagudo.lorien.cliente.ui.perfil

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.borjamonteagudo.lorien.cliente.ui.detalle.CabeceraVolver
import org.jetbrains.compose.resources.stringResource

/**
 * Pantalla de un texto legal (aviso legal, privacidad o cookies)
 */
@Composable
fun TextoLegalPantalla(texto: TextoLegal, alVolver: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        CabeceraVolver(stringResource(texto.titulo), alVolver)
        Text(
            text = stringResource(texto.texto),
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp)
        )
    }
}