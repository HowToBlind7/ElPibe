package com.example.elpibe.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.elpibe.ui.tema.AcentoSuave
import com.example.elpibe.ui.tema.AzulPrimario
import com.example.elpibe.ui.tema.BlancoPuro
import com.example.elpibe.ui.tema.FormaPildora
import com.example.elpibe.ui.tema.TemaElPibe
import com.example.elpibe.ui.tema.TextoPrincipal

/**
 * Control segmentado tipo pildora reutilizable en toda la app.
 * Soporta seleccion nula (null) para formularios donde se exige eleccion explicita.
 */
@Composable
fun <T> SelectorSegmentadoPildora(
    opciones: List<T>,
    seleccionado: T?,
    alSeleccionar: (T) -> Unit,
    etiqueta: (T) -> String,
    modifier: Modifier = Modifier,
    colorContenedor: Color = AcentoSuave,
    colorFondoActivo: (T) -> Color = { AzulPrimario },
    colorTextoActivo: (T) -> Color = { BlancoPuro },
    colorTextoInactivo: Color = TextoPrincipal
) {
    Surface(
        modifier = modifier,
        shape = FormaPildora,
        color = colorContenedor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            opciones.forEach { opcion ->
                val estaActiva = opcion == seleccionado
                val fondo = if (estaActiva) colorFondoActivo(opcion) else Color.Transparent
                val colorTexto = if (estaActiva) colorTextoActivo(opcion) else colorTextoInactivo

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(FormaPildora)
                        .background(fondo)
                        .semantics { selected = estaActiva }
                        .clickable(
                            role = Role.RadioButton,
                            onClick = { alSeleccionar(opcion) }
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = etiqueta(opcion),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (estaActiva) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = colorTexto,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectorSegmentadoPildoraPreview() {
    TemaElPibe {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SelectorSegmentadoPildora(
                opciones = listOf("Planta baja", "Piso alto / Depto."),
                seleccionado = "Planta baja",
                alSeleccionar = {},
                etiqueta = { it }
            )
            SelectorSegmentadoPildora(
                opciones = listOf("Sí", "No"),
                seleccionado = null,
                alSeleccionar = {},
                etiqueta = { it }
            )
        }
    }
}
