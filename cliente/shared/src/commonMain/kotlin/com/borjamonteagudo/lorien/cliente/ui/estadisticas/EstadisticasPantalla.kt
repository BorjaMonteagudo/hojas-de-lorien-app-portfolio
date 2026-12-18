package com.borjamonteagudo.lorien.cliente.ui.estadisticas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cliente.shared.generated.resources.*
import com.borjamonteagudo.lorien.cliente.modelo.*
import com.borjamonteagudo.lorien.cliente.ui.CabeceraEscritorio
import com.borjamonteagudo.lorien.cliente.ui.mesCortoDe
import com.borjamonteagudo.lorien.cliente.ui.tema.Contenedor
import com.borjamonteagudo.lorien.cliente.ui.tema.Ocre
import com.borjamonteagudo.lorien.cliente.ui.tema.PrimarioOscuro
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/**
 * Estadísticas de la librería (escritorio)
 */
@Composable
fun EstadisticasPantalla(viewModel: EstadisticasViewModel) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.cargar() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState())
    ) {
        CabeceraEscritorio(
            etiqueta = stringResource(Res.string.estatisticas_etiqueta),
            titulo = stringResource(Res.string.nav_estatisticas),
            subtitulo = stringResource(Res.string.estatisticas_subtitulo)
        )

        Box(modifier = Modifier.padding(start = 42.dp, end = 42.dp, top = 28.dp, bottom = 50.dp)) {
            when (val actual = estado) {
                is EstadisticasEstado.Cargando -> Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().padding(40.dp)
                ) {
                    CircularProgressIndicator()
                }

                is EstadisticasEstado.Error -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(40.dp)
                ) {
                    Text(text = actual.mensaje, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.cargar() }) {
                        Text(stringResource(Res.string.tentar_de_novo))
                    }
                }

                is EstadisticasEstado.Datos -> PanelEstadisticas(actual.estadisticas)
            }
        }
    }
}

/**
 * Cinco zonas de dos filas de dos y la de ocupación
 */
@Composable
private fun PanelEstadisticas(estadisticas: Estadisticas) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        //Fila 1: las dos tarjetas con la misma altura
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.height(IntrinsicSize.Min)
        ) {
            TarjetaEstadistica(
                titulo = stringResource(Res.string.estatisticas_populares),
                subtitulo = stringResource(Res.string.estatisticas_populares_sub),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                ListaPopulares(estadisticas.librosPopulares)
            }
            TarjetaEstadistica(
                titulo = stringResource(Res.string.estatisticas_valorados),
                subtitulo = stringResource(Res.string.estatisticas_valorados_sub),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                ListaValorados(estadisticas.librosValorados)
            }
        }

        //Fila 2
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.height(IntrinsicSize.Min)
        ) {
            TarjetaEstadistica(
                titulo = stringResource(Res.string.estatisticas_asistencia),
                subtitulo = stringResource(Res.string.estatisticas_asistencia_sub),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                GraficoAsistencia(estadisticas.asistenciaPorMes)
            }
            TarjetaEstadistica(
                titulo = stringResource(Res.string.estatisticas_fieis),
                subtitulo = stringResource(Res.string.estatisticas_fieis_sub),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                ListaFieles(estadisticas.sociosFieles)
            }
        }

        //Fila 3 ocupación a todo el ancho
        TarjetaEstadistica(
            titulo = stringResource(Res.string.estatisticas_ocupacion),
            subtitulo = stringResource(Res.string.estatisticas_ocupacion_sub),
            modifier = Modifier.fillMaxWidth()
        ) {
            Ocupacion(estadisticas.ocupacionMedia)
        }

        //Pie
        Text(
            text = stringResource(Res.string.estatisticas_pe),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.End)
        )
    }
}

//==================================== PIEZAS COMUNES ==========================================================
/**
 * Tarjeta blanca con borde, título, subtítulo y el contenido debajo
 */
@Composable
private fun TarjetaEstadistica(
    titulo: String,
    subtitulo: String,
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    val forma = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(forma)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma)
            .background(MaterialTheme.colorScheme.surface)
            .padding(20.dp)
    ) {
        Text(text = titulo, style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp))
        Text(
            text = subtitulo,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp, bottom = 14.dp)
        )
        contenido()
    }
}

/**
 * Tarjeta sin datos todavía
 */
@Composable
private fun SinDatos() {
    Text(
        text = stringResource(Res.string.estatisticas_sen_datos),
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/**
 * Pastilla verde clara con un número o texto corto muestra datos (cantidad evento por ejemplo)
 */
@Composable
private fun Pastilla(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp
        ),
        color = PrimarioOscuro,
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(Contenedor)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

//==================================== TARJETAS ================================================================
/**
 * Libros más populares
 */
@Composable
private fun ListaPopulares(libros: List<LibroPopular>) {
    if (libros.isEmpty()) {
        SinDatos()
        return
    }
    libros.forEachIndexed { posicion, libro ->
        if (posicion > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Text(
                text = "${posicion + 1}",
                style = MaterialTheme.typography.titleMedium,
                color = Ocre,
                modifier = Modifier.width(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = libro.titulo,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold)
                )
                libro.autor?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Pastilla(libro.inscripciones.toString())
        }
    }
}

/**
 * Libros mejor valorados
 */
@Composable
private fun ListaValorados(libros: List<LibroValorado>) {
    if (libros.isEmpty()) {
        SinDatos()
        return
    }
    libros.forEachIndexed { posicion, libro ->
        if (posicion > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
        ) {
            Text(
                text = libro.titulo,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${conComa(libro.media)} ★",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                color = Ocre
            )
        }
    }
}

/**
 * Socias y socios más fieles
 */
@Composable
private fun ListaFieles(socios: List<SocioFiel>) {
    if (socios.isEmpty()) {
        SinDatos()
        return
    }
    socios.forEachIndexed { posicion, socio ->
        if (posicion > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        val nombreCompleto = listOfNotNull(socio.nombre, socio.apellidos).joinToString(" ")
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(32.dp).clip(CircleShape).background(Contenedor)
            ) {
                Text(
                    text = inicialesDe(socio),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = PrimarioOscuro
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = nombreCompleto,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f)
            )
            Pastilla(
                if (socio.asistencias == 1L) stringResource(Res.string.estatisticas_evento_un)
                else stringResource(Res.string.estatisticas_eventos, socio.asistencias)
            )
        }
    }
}

/**
 * Gráfico de barras de los últimos meses de asistencias y faltas de cada mes
 */
@Composable
private fun GraficoAsistencia(meses: List<MesAsistencia>) {
    //El valor más alto de todas las barras (mínimo 1, para no dividir entre 0)
    val maximo = maxOf(1L, meses.maxOfOrNull { maxOf(it.asistencias, it.faltas) } ?: 0L)

    //Leyenda
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 12.dp)
    ) {
        Leyenda(MaterialTheme.colorScheme.primary, stringResource(Res.string.estatisticas_asistencias))
        Leyenda(Ocre, stringResource(Res.string.estatisticas_faltas))
    }

    //Barras
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.fillMaxWidth()
    ) {
        meses.forEach { mes ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.height(120.dp)
                ) {
                    //La altura de cada barra es la fracción del máximo
                    Barra(
                        valor = mes.asistencias,
                        fraccion = mes.asistencias.toFloat() / maximo,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Barra(
                        valor = mes.faltas,
                        fraccion = mes.faltas.toFloat() / maximo,
                        color = Ocre
                    )
                }
                Text(
                    text = mesCortoDe(mes.mes),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

/**
 * Una barra del gráfico con su número encima
 */
@Composable
private fun Barra(valor: Long, fraccion: Float, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = Modifier.fillMaxHeight()
    ) {
        Text(
            text = valor.toString(),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = color
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .width(14.dp)
                .height(alturaMaximaBarra * fraccion)
                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                .background(color)
        )
    }
}

//Altura de la barra más alta (deja sitio encima para el número)
private val alturaMaximaBarra = 100.dp

/**
 * Cuadradito de color con su texto
 */
@Composable
private fun Leyenda(color: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Ocupación media
 */
@Composable
private fun Ocupacion(ocupacion: Double?) {
    if (ocupacion == null) {
        SinDatos()
        return
    }
    val porcentaje = (ocupacion * 100).roundToInt()
    val deCadaDiez = (ocupacion * 10).roundToInt()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(48.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 24.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$porcentaje%",
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)
            )
            Text(
                text = stringResource(Res.string.estatisticas_ocupacion_palabra),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = stringResource(Res.string.estatisticas_de_cada_dez, deCadaDiez),
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp)
        )
    }
}

//==================================== AYUDAS ==================================================================
/**
 * Número con un decimal y coma
 */
private fun conComa(numero: Double): String {
    val redondeado = (numero * 10).roundToInt() / 10.0
    return redondeado.toString().replace('.', ',')
}

/**
 * Iniciales de nombre y apellido, "?" si borró la cuenta
 */
private fun inicialesDe(socio: SocioFiel): String {
    val primera = socio.nombre?.firstOrNull()?.toString() ?: ""
    val segunda = socio.apellidos?.firstOrNull()?.toString() ?: ""
    val iniciales = (primera + segunda).uppercase()
    return iniciales.ifEmpty { "?" }
}