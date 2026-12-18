package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.icono_ocultar
import cliente.shared.generated.resources.icono_ver
import cliente.shared.generated.resources.mostrar_contrasinal
import com.borjamonteagudo.lorien.cliente.ui.tema.TextoPlaceholder
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Campo de formulario, es una etiqueta de texto encima de una caja de texto
 */
@Composable
fun CampoTexto(
    etiqueta: String,
    valor: String,
    alCambiar: (String) -> Unit,
    modifier: Modifier = Modifier,
    ejemplo: String = "",
    esContrasena: Boolean = false,
    conError: Boolean = false,
    teclado: KeyboardType = KeyboardType.Text,
    lineas: Int = 1
) {

    var verContrasena by remember { mutableStateOf(false) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.sp, lineHeight = 16.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        OutlinedTextField(
            value = valor,
            onValueChange = alCambiar,
            modifier = Modifier.fillMaxWidth(),
            singleLine = lineas == 1,
            minLines = lineas,
            isError = conError,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            placeholder = {
                Text(text = ejemplo, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                errorBorderColor = MaterialTheme.colorScheme.error,
                unfocusedPlaceholderColor = TextoPlaceholder,
                focusedPlaceholderColor = TextoPlaceholder
            ),
            // Contraseña oculta con puntos, salvo que se pulse el ojo
            visualTransformation = if (esContrasena && !verContrasena) PasswordVisualTransformation()
            else VisualTransformation.None,
            // Teclado del móvil adecuado (con @ para el correo, etc.)
            keyboardOptions = KeyboardOptions(
                keyboardType = if (esContrasena) KeyboardType.Password else teclado
            ),
            // El ojo solo en los campos de contraseña
            trailingIcon = if (esContrasena) {
                {
                    Icon(
                        painter = painterResource(
                            if (verContrasena) Res.drawable.icono_ocultar else Res.drawable.icono_ver
                        ),
                        contentDescription = stringResource(Res.string.mostrar_contrasinal),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp).clickable { verContrasena = !verContrasena }
                    )
                }
            } else null
        )
    }
}