package com.example.elpibe.ui.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.elpibe.domain.modelo.NivelAlerta
import com.example.elpibe.ui.tema.BordeSutil
import com.example.elpibe.ui.tema.FormaPildora
import com.example.elpibe.ui.tema.SemaforoAlto
import com.example.elpibe.ui.tema.SemaforoAltoPastel
import com.example.elpibe.ui.tema.SemaforoBajo
import com.example.elpibe.ui.tema.SemaforoBajoPastel
import com.example.elpibe.ui.tema.SemaforoModerado
import com.example.elpibe.ui.tema.SemaforoModeradoPastel
import com.example.elpibe.ui.tema.TemaElPibe
import com.example.elpibe.ui.tema.TextoPeligroOscuro
import com.example.elpibe.ui.tema.TextoPrincipal
import com.example.elpibe.ui.tema.TextoSecundario
import com.example.elpibe.ui.tema.TextoSeguroOscuro

private data class EstiloNivelSemaforo(
    val etiquetaCorta: String,
    val etiquetaAccesible: String,
    val mensajeOrientativo: String,
    val icono: ImageVector,
    val colorPrincipal: Color,
    val colorPastel: Color,
    val colorTextoChip: Color
)

/**
 * Arco semicircular del semaforo preventivo con etiqueta textual, icono semantico
 * y mensaje orientativo para garantizar accesibilidad sin depender solo del color.
 */
@Composable
fun ArcoSemaforoPreventivo(
    nivelAlerta: NivelAlerta,
    esEstadoManual: Boolean = false,
    modifier: Modifier = Modifier
) {
    val estilo = obtenerEstiloNivel(nivelAlerta)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(248.dp)
                .height(142.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .align(Alignment.TopCenter)
            ) {
                val grosorBase = 14.dp.toPx()
                val grosorActivo = 20.dp.toPx()
                val margen = grosorActivo / 2f + 4.dp.toPx()
                val diametro = minOf(size.width - margen * 2f, (size.height - margen) * 2f)
                val izquierda = (size.width - diametro) / 2f
                val superior = margen
                val tamanoArco = Size(diametro, diametro)
                val origenArco = Offset(izquierda, superior)

                val tramos = listOf(
                    Triple(NivelAlerta.BAJO, 180f, SemaforoBajo),
                    Triple(NivelAlerta.MODERADO, 242f, SemaforoModerado),
                    Triple(NivelAlerta.ALTO, 304f, SemaforoAlto)
                )

                tramos.forEach { (nivelTramo, anguloInicio, colorTramo) ->
                    val activo = nivelTramo == nivelAlerta
                    drawArc(
                        color = if (activo) colorTramo else BordeSutil,
                        startAngle = anguloInicio,
                        sweepAngle = 56f,
                        useCenter = false,
                        topLeft = origenArco,
                        size = tamanoArco,
                        style = Stroke(
                            width = if (activo) grosorActivo else grosorBase,
                            cap = StrokeCap.Butt
                        )
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = estilo.icono,
                    contentDescription = estilo.etiquetaAccesible,
                    tint = estilo.colorPrincipal,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Nivel de exposición",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextoSecundario
                )
                Text(
                    text = estilo.etiquetaCorta,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextoPrincipal
                )
            }
        }

        Row(
            modifier = Modifier.width(248.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Bajo",
                style = MaterialTheme.typography.labelSmall,
                color = TextoSecundario
            )
            Text(
                text = "Alto",
                style = MaterialTheme.typography.labelSmall,
                color = TextoSecundario
            )
        }

        Surface(
            shape = FormaPildora,
            color = estilo.colorPastel
        ) {
            Text(
                text = if (esEstadoManual) {
                    "${estilo.etiquetaAccesible} · Modo manual"
                } else {
                    estilo.etiquetaAccesible
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = estilo.colorTextoChip,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Text(
            text = estilo.mensajeOrientativo,
            style = MaterialTheme.typography.bodyMedium,
            color = TextoPrincipal,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

private fun obtenerEstiloNivel(nivelAlerta: NivelAlerta): EstiloNivelSemaforo =
    when (nivelAlerta) {
        NivelAlerta.BAJO -> EstiloNivelSemaforo(
            etiquetaCorta = "Bajo",
            etiquetaAccesible = "Nivel Bajo — Prevención",
            mensajeOrientativo = "Condiciones estables. Momento ideal para aprender y preparar tu casa.",
            icono = Icons.Default.CheckCircle,
            colorPrincipal = SemaforoBajo,
            colorPastel = SemaforoBajoPastel,
            colorTextoChip = TextoSeguroOscuro
        )

        NivelAlerta.MODERADO -> EstiloNivelSemaforo(
            etiquetaCorta = "Moderado",
            etiquetaAccesible = "Nivel Moderado — Atención",
            mensajeOrientativo = "Condiciones inestables estimadas. Mantené la atención y consultá alertas oficiales del SMN.",
            icono = Icons.Default.Warning,
            colorPrincipal = SemaforoModerado,
            colorPastel = SemaforoModeradoPastel,
            colorTextoChip = TextoPrincipal
        )

        NivelAlerta.ALTO -> EstiloNivelSemaforo(
            etiquetaCorta = "Alto",
            etiquetaAccesible = "Nivel Alto — Emergencia",
            mensajeOrientativo = "Condiciones severas estimadas. Priorizá tu seguridad y seguí alertas oficiales.",
            icono = Icons.Default.Notifications,
            colorPrincipal = SemaforoAlto,
            colorPastel = SemaforoAltoPastel,
            colorTextoChip = TextoPeligroOscuro
        )
    }

@Preview(showBackground = true)
@Composable
private fun ArcoSemaforoPreventivoPreview() {
    TemaElPibe {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ArcoSemaforoPreventivo(nivelAlerta = NivelAlerta.BAJO)
            ArcoSemaforoPreventivo(nivelAlerta = NivelAlerta.MODERADO, esEstadoManual = true)
            ArcoSemaforoPreventivo(nivelAlerta = NivelAlerta.ALTO)
        }
    }
}
