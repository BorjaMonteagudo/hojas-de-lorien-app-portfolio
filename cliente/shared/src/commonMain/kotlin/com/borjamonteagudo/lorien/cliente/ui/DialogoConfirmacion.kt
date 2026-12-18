package com.borjamonteagudo.lorien.cliente.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cliente.shared.generated.resources.Res
import cliente.shared.generated.resources.cancelar
import com.borjamonteagudo.lorien.cliente.ui.tema.Error
import com.borjamonteagudo.lorien.cliente.ui.tema.ErrorFondo
import com.borjamonteagudo.lorien.cliente.ui.tema.Fondo
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Diálogo de confirmacion
 */
@Composable
fun DialogoConfirmacion(
    icono: DrawableResource,
    titulo: String,
    pregunta: String,
    aviso: String,
    textoConfirmar: String,
    alConfirmar: () -> Unit,
    alVolver: () -> Unit,
    textoVolver: String = stringResource(Res.string.cancelar)
) {
    AlertDialog(
        onDismissRequest = alVolver,
        modifier = Modifier.width(400.dp),
        containerColor = Fondo,
        icon = {
            //Icoono
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(50.dp).clip(CircleShape).background(ErrorFondo)
            ) {
                Icon(
                    painter = painterResource(icono),
                    contentDescription = null,
                    tint = Error,
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        //Titlulo "Cancelar evento"
        title = {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = pregunta,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                //Caja con el aviso
                Text(
                    text = "ⓘ  $aviso",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = Error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ErrorFondo)
                        .padding(12.dp)
                )
            }
        },
        //Botones
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = alVolver,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text(textoVolver, color = MaterialTheme.colorScheme.primary)
                }
                Button(
                    onClick = alConfirmar,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Error),
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                ) {
                    Text(textoConfirmar)
                }
            }
        }
    )
}