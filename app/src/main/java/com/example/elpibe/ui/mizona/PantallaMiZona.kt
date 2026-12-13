package com.example.elpibe.ui.mizona

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.elpibe.domain.modelo.CategoriaAnomaliaLluvia
import com.example.elpibe.domain.modelo.DatosClima
import com.example.elpibe.domain.modelo.NivelAlerta
import com.example.elpibe.domain.modelo.PerfilHogar
import com.example.elpibe.domain.modelo.RecomendacionContextual
import com.example.elpibe.domain.modelo.ResumenAnomaliaLluvia
import com.example.elpibe.domain.modelo.TipoVivienda
import com.example.elpibe.ui.componentes.ArcoSemaforoPreventivo
import com.example.elpibe.ui.componentes.BannerEstadoGlobal
import com.example.elpibe.ui.componentes.SelectorSegmentadoPildora
import com.example.elpibe.ui.tema.AcentoSuave
import com.example.elpibe.ui.tema.AzulPrimario
import com.example.elpibe.ui.tema.BlancoPuro
import com.example.elpibe.ui.tema.BordeSutil
import com.example.elpibe.ui.tema.FondoPantalla
import com.example.elpibe.ui.tema.FormaPildora
import com.example.elpibe.ui.tema.SemaforoAlto
import com.example.elpibe.ui.tema.SemaforoBajo
import com.example.elpibe.ui.tema.SemaforoModerado
import com.example.elpibe.ui.tema.SemaforoModeradoPastel
import com.example.elpibe.ui.tema.SuperficieTarjeta
import com.example.elpibe.ui.tema.TemaElPibe
import com.example.elpibe.ui.tema.TextoPrincipal
import com.example.elpibe.ui.tema.TextoSecundario
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val URL_ALERTAS_SMN = "https://www.smn.gob.ar/pronostico"
private val FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM HH:mm", Locale.getDefault())

/**
 * Pantalla principal Mi Zona (HU-POC-06 a HU-POC-09).
 */
@Composable
fun PantallaMiZona(
    viewModel: MiZonaViewModel,
    alEditarContexto: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val contexto = LocalContext.current

    ContenidoPantallaMiZona(
        estado = estado,
        alActualizar = viewModel::alActualizarClima,
        alEditarContexto = alEditarContexto,
        alSeleccionarNivelManual = viewModel::alSeleccionarNivelManual,
        alVolverAAutomatico = viewModel::alVolverAAutomatico,
        alAbrirAlertasSmn = {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(URL_ALERTAS_SMN))
            runCatching { contexto.startActivity(intent) }
        }
    )
}

@Composable
private fun ContenidoPantallaMiZona(
    estado: MiZonaUiState,
    alActualizar: () -> Unit,
    alEditarContexto: () -> Unit,
    alSeleccionarNivelManual: (NivelAlerta) -> Unit,
    alVolverAAutomatico: () -> Unit,
    alAbrirAlertasSmn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Banner global de advertencia/peligro (solo en MODERADO o ALTO)
        if (estado.datosClima != null) {
            BannerEstadoGlobal(
                nivelAlerta = estado.nivelAlertaEfectivo,
                esEstadoManual = estado.esEstadoManual
            )
        }

        // 2. Encabezado con localidad, ultima actualizacion, refresco y Editar contexto
        EncabezadoLocalidad(
            nombreLocalidad = estado.nombreLocalidadVisible,
            provincia = estado.provinciaVisible,
            fechaActualizacionEpochMs = estado.datosClima?.fechaActualizacionEpochMs,
            estaCargando = estado.estaCargando,
            sinConexionConCache = estado.sinConexion && estado.datosClima != null,
            alActualizar = alActualizar,
            alEditarContexto = alEditarContexto
        )

        if (estado.estaCargando && estado.datosClima != null) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = AzulPrimario,
                trackColor = AcentoSuave
            )
        }

        // 3 y 4. Semaforo + Selector Manual Offline + Comparativa Lluvia hoy vs. Dia tipico
        val datosClima = estado.datosClima
        when {
            datosClima == null && estado.estaCargando -> {
                TarjetaCargandoClima()
            }

            datosClima == null -> {
                TarjetaSinDatosClima(
                    mensajeError = estado.mensajeError,
                    alReintentar = alActualizar
                )
            }

            else -> {
                TarjetaSemaforoYSelectorOffline(
                    nivelAlertaEfectivo = datosClima.nivelAlertaEfectivo,
                    esEstadoManual = datosClima.esEstadoManual,
                    alSeleccionarNivelManual = alSeleccionarNivelManual,
                    alVolverAAutomatico = alVolverAAutomatico
                )

                TarjetaComparativaClima(
                    datosClima = datosClima,
                    resumenAnomalia = estado.resumenAnomalia
                )
            }
        }

        // 5. Tarjeta compacta "Contexto del hogar" con 1 recomendacion breve
        estado.recomendacionContextual?.let { recomendacion ->
            TarjetaContextoHogar(recomendacion = recomendacion)
        }

        // 6. Boton externo oficial "Alertas SMN"
        BotonAlertasSmn(alPulsar = alAbrirAlertasSmn)

        // 7. Pie legal obligatorio CC BY 4.0 y descargo de no oficialidad
        PieLegalOpenMeteo()

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun EncabezadoLocalidad(
    nombreLocalidad: String,
    provincia: String,
    fechaActualizacionEpochMs: Long?,
    estaCargando: Boolean,
    sinConexionConCache: Boolean,
    alActualizar: () -> Unit,
    alEditarContexto: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Localidad activa",
                        tint = AzulPrimario,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = nombreLocalidad.ifBlank { "Mi Zona" },
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextoPrincipal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (provincia.isNotBlank()) {
                    Text(
                        text = provincia,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSecundario,
                        modifier = Modifier.padding(start = 28.dp)
                    )
                }
                if (fechaActualizacionEpochMs != null && fechaActualizacionEpochMs > 0L) {
                    Text(
                        text = "Actualizado: ${formatearFechaHora(fechaActualizacionEpochMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextoSecundario,
                        modifier = Modifier.padding(start = 28.dp, top = 2.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = alActualizar,
                    enabled = !estaCargando
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Actualizar datos climáticos",
                        tint = if (estaCargando) TextoSecundario else AzulPrimario
                    )
                }

                OutlinedButton(
                    onClick = alEditarContexto,
                    shape = FormaPildora,
                    border = BorderStroke(1.dp, BordeSutil),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SuperficieTarjeta,
                        contentColor = AzulPrimario
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Editar contexto",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        if (sinConexionConCache) {
            Surface(
                shape = FormaPildora,
                color = SemaforoModeradoPastel,
                border = BorderStroke(1.dp, SemaforoModerado)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Sin conexión",
                        tint = TextoPrincipal,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Sin conexión — datos guardados",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextoPrincipal
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaSemaforoYSelectorOffline(
    nivelAlertaEfectivo: NivelAlerta,
    esEstadoManual: Boolean,
    alSeleccionarNivelManual: (NivelAlerta) -> Unit,
    alVolverAAutomatico: () -> Unit
) {
    TarjetaBlancaMiZona {
        ArcoSemaforoPreventivo(
            nivelAlerta = nivelAlertaEfectivo,
            esEstadoManual = esEstadoManual
        )

        HorizontalDivider(
            thickness = 1.dp,
            color = BordeSutil,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Cambiar estado manualmente (modo sin conexión)",
                style = MaterialTheme.typography.labelMedium,
                color = TextoSecundario,
                textAlign = TextAlign.Center
            )

            SelectorSegmentadoPildora(
                opciones = listOf(NivelAlerta.BAJO, NivelAlerta.MODERADO, NivelAlerta.ALTO),
                seleccionado = nivelAlertaEfectivo,
                alSeleccionar = alSeleccionarNivelManual,
                etiqueta = { nivel ->
                    when (nivel) {
                        NivelAlerta.BAJO -> "Bajo"
                        NivelAlerta.MODERADO -> "Moderado"
                        NivelAlerta.ALTO -> "Alto"
                    }
                },
                colorFondoActivo = { nivel ->
                    when (nivel) {
                        NivelAlerta.BAJO -> SemaforoBajo
                        NivelAlerta.MODERADO -> SemaforoModerado
                        NivelAlerta.ALTO -> SemaforoAlto
                    }
                },
                colorTextoActivo = { nivel ->
                    when (nivel) {
                        NivelAlerta.MODERADO -> TextoPrincipal
                        NivelAlerta.BAJO, NivelAlerta.ALTO -> BlancoPuro
                    }
                }
            )

            if (esEstadoManual) {
                TextButton(
                    onClick = alVolverAAutomatico,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Volver a automático",
                        style = MaterialTheme.typography.labelLarge,
                        color = AzulPrimario
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaComparativaClima(
    datosClima: DatosClima,
    resumenAnomalia: ResumenAnomaliaLluvia?
) {
    TarjetaBlancaMiZona {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SubtarjetaMetricaLluvia(
                titulo = "Lluvia hoy",
                valorPrincipal = "${formatearUnDecimal(datosClima.lluviaHoyMm)} mm",
                subtitulo = "Máx. ${formatearUnDecimal(datosClima.intensidadMaximaHorariaMmH)} mm/h",
                destacada = true,
                modifier = Modifier.weight(1f)
            )
            SubtarjetaMetricaLluvia(
                titulo = "Día típico",
                valorPrincipal = "${formatearUnDecimal(datosClima.diaTipicoMm)} mm",
                subtitulo = "Promedio histórico",
                destacada = false,
                modifier = Modifier.weight(1f)
            )
        }

        if (resumenAnomalia != null) {
            Text(
                text = resumenAnomalia.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = TextoPrincipal
            )
        }

        HorizontalDivider(thickness = 1.dp, color = BordeSutil)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ráfagas máx.: ${formatearUnDecimal(datosClima.rafagasVientoKmH)} km/h",
                style = MaterialTheme.typography.labelMedium,
                color = TextoSecundario
            )
            Text(
                text = "Temp. actual: ${formatearUnDecimal(datosClima.temperaturaActualC)} °C",
                style = MaterialTheme.typography.labelMedium,
                color = TextoSecundario
            )
        }
    }
}

@Composable
private fun SubtarjetaMetricaLluvia(
    titulo: String,
    valorPrincipal: String,
    subtitulo: String,
    destacada: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (destacada) AcentoSuave else FondoPantalla
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelMedium,
                color = TextoSecundario
            )
            Text(
                text = valorPrincipal,
                style = MaterialTheme.typography.headlineMedium,
                color = if (destacada) AzulPrimario else TextoPrincipal
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.labelSmall,
                color = TextoSecundario,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaContextoHogar(
    recomendacion: RecomendacionContextual
) {
    TarjetaBlancaMiZona {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "Contexto del hogar",
                tint = AzulPrimario,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Contexto del hogar",
                style = MaterialTheme.typography.titleMedium,
                color = TextoPrincipal
            )
        }

        if (recomendacion.etiquetasContexto.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                recomendacion.etiquetasContexto.forEach { etiqueta ->
                    Surface(
                        shape = FormaPildora,
                        color = AcentoSuave
                    ) {
                        Text(
                            text = etiqueta,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = AzulPrimario,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        Text(
            text = recomendacion.recomendacion,
            style = MaterialTheme.typography.bodyMedium,
            color = TextoPrincipal
        )
    }
}

@Composable
private fun TarjetaCargandoClima() {
    TarjetaBlancaMiZona {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(color = AzulPrimario)
            Text(
                text = "Consultando datos de Open-Meteo...",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario
            )
        }
    }
}

@Composable
private fun TarjetaSinDatosClima(
    mensajeError: String?,
    alReintentar: () -> Unit
) {
    TarjetaBlancaMiZona {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Sin datos climáticos",
                tint = SemaforoModerado,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = "Sin datos climáticos guardados",
                style = MaterialTheme.typography.titleMedium,
                color = TextoPrincipal,
                textAlign = TextAlign.Center
            )
            Text(
                text = mensajeError
                    ?: "Conectate a internet para descargar el pronóstico actual y el promedio histórico de tu localidad.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = alReintentar,
                shape = FormaPildora,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AzulPrimario,
                    contentColor = BlancoPuro
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Reintentar",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun BotonAlertasSmn(
    alPulsar: () -> Unit
) {
    OutlinedButton(
        onClick = alPulsar,
        shape = FormaPildora,
        border = BorderStroke(1.5.dp, AzulPrimario),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SuperficieTarjeta,
            contentColor = AzulPrimario
        ),
        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Alertas SMN",
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun PieLegalOpenMeteo() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Estimación orientativa, no oficial. No reemplaza alertas del SMN ni de Defensa Civil.",
            style = MaterialTheme.typography.labelSmall,
            color = TextoSecundario,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Weather data by Open-Meteo.com (Licensed under CC BY 4.0)",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = TextoSecundario,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TarjetaBlancaMiZona(
    contenido: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieTarjeta),
        border = BorderStroke(1.dp, BordeSutil),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            contenido()
        }
    }
}

private fun formatearUnDecimal(valor: Double): String =
    String.format(Locale.US, "%.1f", valor)

private fun formatearFechaHora(epochMs: Long): String =
    Instant.ofEpochMilli(epochMs)
        .atZone(ZoneId.systemDefault())
        .format(FORMATO_FECHA_HORA)

@Preview(showBackground = true)
@Composable
private fun PantallaMiZonaModeradoPreview() {
    TemaElPibe {
        ContenidoPantallaMiZona(
            estado = MiZonaUiState(
                perfilHogar = PerfilHogar(
                    onboardingCompletado = true,
                    nombreLocalidad = "La Plata",
                    provincia = "Buenos Aires",
                    tipoVivienda = TipoVivienda.PLANTA_BAJA,
                    cercaDeArroyo = true,
                    hayElectrodependientes = true
                ),
                datosClima = DatosClima(
                    nombreLocalidad = "La Plata",
                    lluviaHoyMm = 28.4,
                    diaTipicoMm = 3.1,
                    mesHistoricoCalculado = 12,
                    intensidadMaximaHorariaMmH = 16.2,
                    rafagasVientoKmH = 48.0,
                    temperaturaActualC = 21.5,
                    nivelAlertaCalculado = NivelAlerta.MODERADO,
                    nivelAlertaManual = null,
                    fechaActualizacionEpochMs = 1_797_120_000_000L
                ),
                resumenAnomalia = ResumenAnomaliaLluvia(
                    diferenciaMm = 25.3,
                    categoria = CategoriaAnomaliaLluvia.MUY_POR_ENCIMA,
                    descripcion = "+25.3 mm: muy por encima de un día típico (posible influencia de El Niño)."
                ),
                recomendacionContextual = RecomendacionContextual(
                    etiquetasContexto = listOf("Planta baja", "Cerca de arroyo", "Electrodependencia"),
                    recomendacion = "Cargá al 100 % los respaldos de energía y tené a mano el contacto de la distribuidora eléctrica."
                )
            ),
            alActualizar = {},
            alEditarContexto = {},
            alSeleccionarNivelManual = {},
            alVolverAAutomatico = {},
            alAbrirAlertasSmn = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PantallaMiZonaSinDatosPreview() {
    TemaElPibe {
        ContenidoPantallaMiZona(
            estado = MiZonaUiState(
                perfilHogar = PerfilHogar(
                    onboardingCompletado = true,
                    nombreLocalidad = "La Plata",
                    provincia = "Buenos Aires"
                ),
                datosClima = null,
                estaCargando = false,
                sinConexion = true,
                mensajeError = "No pudimos conectarnos a Open-Meteo. Verificá tu conexión e intentá nuevamente."
            ),
            alActualizar = {},
            alEditarContexto = {},
            alSeleccionarNivelManual = {},
            alVolverAAutomatico = {},
            alAbrirAlertasSmn = {}
        )
    }
}
