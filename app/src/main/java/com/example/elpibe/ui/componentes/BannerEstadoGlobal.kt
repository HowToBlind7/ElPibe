package com.example.elpibe.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.elpibe.domain.modelo.NivelAlerta
import com.example.elpibe.ui.tema.BlancoPuro
import com.example.elpibe.ui.tema.FormaPildora
import com.example.elpibe.ui.tema.SemaforoAlto
import com.example.elpibe.ui.tema.SemaforoAltoPastel
import com.example.elpibe.ui.tema.SemaforoModerado
import com.example.elpibe.ui.tema.SemaforoModeradoPastel
import com.example.elpibe.ui.tema.TemaElPibe
import com.example.elpibe.ui.tema.TextoPeligroOscuro
import com.example.elpibe.ui.tema.TextoPrincipal

/**
 * Cinta superior de advertencia/peligro visible en Mi Zona y Aprender
 * unicamente cuando el estado efectivo es MODERADO o ALTO.
 */
@Composable
fun BannerEstadoGlobal(
    nivelAlerta: NivelAlerta,
    esEstadoManual: Boolean,
    modifier: Modifier = Modifier
) {
    if (nivelAlerta == NivelAlerta.BAJO) return

    val esAlto = nivelAlerta == NivelAlerta.ALTO
    val colorFondo = if (esAlto) SemaforoAltoPastel else SemaforoModeradoPastel
    val colorBorde = if (esAlto) SemaforoAlto else SemaforoModerado
    val colorTexto = if (esAlto) TextoPeligroOscuro else TextoPrincipal
    val colorIcono = if (esAlto) SemaforoAlto else TextoPrincipal
    val mensaje = if (esAlto) {
        "Estado alto: condiciones severas estimadas. Priorizá tu seguridad y seguí alertas oficiales."
    } else {
        "Estado moderado: lluvias o ráfagas estimadas. Consultá alertas oficiales."
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colorFondo,
        border = BorderStroke(1.5.dp, colorBorde)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = if (esAlto) "Nivel alto" else "Nivel moderado",
                tint = colorIcono,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = mensaje,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = colorTexto,
                modifier = Modifier.weight(1f)
            )
            if (esEstadoManual) {
                Surface(
                    shape = FormaPildora,
                    color = colorBorde
                ) {
                    Text(
                        text = "Manual",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (esAlto) BlancoPuro else TextoPrincipal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BannerEstadoGlobalPreview() {
    TemaElPibe {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BannerEstadoGlobal(
                nivelAlerta = NivelAlerta.MODERADO,
                esEstadoManual = false
            )
            BannerEstadoGlobal(
                nivelAlerta = NivelAlerta.ALTO,
                esEstadoManual = true
            )
        }
    }
}
