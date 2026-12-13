package com.example.elpibe.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.elpibe.ui.tema.AzulPrimario
import com.example.elpibe.ui.tema.BlancoPuro
import com.example.elpibe.ui.tema.BordeSutil
import com.example.elpibe.ui.tema.SuperficieTarjeta
import com.example.elpibe.ui.tema.TemaElPibe
import com.example.elpibe.ui.tema.TextoSecundario

/**
 * Destinos principales de la barra inferior en la PoC (exactamente 2 pestanas).
 */
enum class DestinoPrincipal(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector
) {
    MI_ZONA(
        ruta = "mi_zona",
        etiqueta = "Mi Zona",
        icono = Icons.Default.LocationOn
    ),
    APRENDER(
        ruta = "aprender",
        etiqueta = "Aprender",
        icono = Icons.Default.Info
    )
}

/**
 * Barra de navegacion inferior blanca con borde superior sutil e item activo en pildora azul.
 */
@Composable
fun BarraNavegacionInferior(
    rutaActual: String?,
    alSeleccionarDestino: (DestinoPrincipal) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SuperficieTarjeta
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = BordeSutil)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DestinoPrincipal.entries.forEach { destino ->
                    ItemBarraInferior(
                        destino = destino,
                        seleccionado = rutaActual == destino.ruta,
                        alPulsar = { alSeleccionarDestino(destino) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ItemBarraInferior(
    destino: DestinoPrincipal,
    seleccionado: Boolean,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorFondo = if (seleccionado) AzulPrimario else Color.Transparent
    val colorContenido = if (seleccionado) BlancoPuro else TextoSecundario

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colorFondo)
            .semantics { selected = seleccionado }
            .clickable(
                role = Role.Tab,
                onClick = alPulsar
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = destino.icono,
            contentDescription = destino.etiqueta,
            tint = colorContenido,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = destino.etiqueta,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (seleccionado) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = colorContenido
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BarraNavegacionInferiorPreview() {
    TemaElPibe {
        BarraNavegacionInferior(
            rutaActual = DestinoPrincipal.MI_ZONA.ruta,
            alSeleccionarDestino = {}
        )
    }
}
