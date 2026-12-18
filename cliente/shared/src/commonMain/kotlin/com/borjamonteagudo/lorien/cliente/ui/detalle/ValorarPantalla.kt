package com.borjamonteagudo.lorien.cliente.ui.detalle

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.ui.CampoTexto
import com.borjamonteagudo.lorien.cliente.ui.Estrellas
import com.borjamonteagudo.lorien.cliente.ui.FormularioEstado
import com.borjamonteagudo.lorien.cliente.ui.login.CajaError
import com.borjamonteagudo.lorien.cliente.ui.tema.Ocre
import org.jetbrains.compose.resources.stringResource

/**
 * Pantalla de Valorar Evento
 */
@Composable
fun ValorarPantalla(
    viewModel: ValorarViewModel,
    titulo: String,
    categoria: String,
    alVolver: () -> Unit,
    alTerminar: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    //Lo que elige y escribe la persona (estado de la pantalla)
    var puntuacion by rememberSaveable { mutableStateOf(0) } //0 = todavía no ha elegido
    var comentario by rememberSaveable { mutableStateOf("") }

    //Al enviarse bien, vuelve al detalle
    LaunchedEffect(estado) {
        if (estado is FormularioEstado.Correcto) alTerminar()
    }

    val enviando = estado is FormularioEstado.Enviando
    val actual = estado

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        CabeceraVolver(titulo = stringResource(Res.string.valorar_titulo), alVolver = alVolver)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 28.dp)
        ) {
            //Categoría, título y pregunta
            Text(
                text = categoria.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Ocre
            )
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                text = stringResource(Res.string.valorar_pregunta),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )

            //Las 5 estrellas, al pulsar una, valora
            Spacer(modifier = Modifier.height(22.dp))
            Estrellas(
                puntuacion = puntuacion,
                tamano = 40.sp,
                espacio = 8.dp,
                alPulsar = { puntuacion = it }
            )
            Spacer(modifier = Modifier.height(26.dp))

            if (actual is FormularioEstado.Error) {
                CajaError(mensaje = actual.mensaje)
                Spacer(modifier = Modifier.height(14.dp))
            }

            //Comentario opcional
            CampoTexto(
                etiqueta = stringResource(Res.string.valorar_comentario),
                valor = comentario,
                alCambiar = { comentario = it },
                ejemplo = stringResource(Res.string.valorar_comentario_exemplo),
                lineas = 4,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.valorar_aviso),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            //Enviar
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = { viewModel.enviar(puntuacion, comentario) },
                enabled = !enviando,
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (enviando) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(stringResource(Res.string.valorar_enviar))
                }
            }
        }
    }
}