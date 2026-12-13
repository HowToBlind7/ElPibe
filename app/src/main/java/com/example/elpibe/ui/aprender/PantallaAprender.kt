package com.example.elpibe.ui.aprender

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.elpibe.domain.modelo.ContextoSimulador
import com.example.elpibe.domain.modelo.EscenarioSimulador
import com.example.elpibe.domain.modelo.InfografiaElNino
import com.example.elpibe.domain.modelo.NivelAlerta
import com.example.elpibe.domain.modelo.OpcionSimulador
import com.example.elpibe.domain.modelo.PreguntaTrivia
import com.example.elpibe.domain.modelo.ProgresoSimulador
import com.example.elpibe.domain.modelo.ProgresoTrivia
import com.example.elpibe.ui.componentes.BannerEstadoGlobal
import com.example.elpibe.ui.componentes.SelectorSegmentadoPildora
import com.example.elpibe.ui.tema.AcentoSuave
import com.example.elpibe.ui.tema.AzulPrimario
import com.example.elpibe.ui.tema.BlancoPuro
import com.example.elpibe.ui.tema.BordeSutil
import com.example.elpibe.ui.tema.FondoPantalla
import com.example.elpibe.ui.tema.FormaPildora
import com.example.elpibe.ui.tema.SemaforoAlto
import com.example.elpibe.ui.tema.SemaforoAltoPastel
import com.example.elpibe.ui.tema.SemaforoBajo
import com.example.elpibe.ui.tema.SemaforoBajoPastel
import com.example.elpibe.ui.tema.SuperficieTarjeta
import com.example.elpibe.ui.tema.TemaElPibe
import com.example.elpibe.ui.tema.TextoPeligroOscuro
import com.example.elpibe.ui.tema.TextoPrincipal
import com.example.elpibe.ui.tema.TextoSecundario
import com.example.elpibe.ui.tema.TextoSeguroOscuro
import kotlinx.coroutines.launch

/**
 * Pantalla Aprender con 3 subpestanas a pantalla completa 100 % offline
 * (HU-POC-10 Infografias, HU-POC-11 Simulador y HU-POC-12 Trivias).
 */
@Composable
fun PantallaAprender(
    viewModel: AprenderViewModel
) {
    val estado by viewModel.estado.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.alIngresarAPantalla()
    }

    ContenidoPantallaAprender(
        estado = estado,
        alSeleccionarSubpestana = viewModel::alSeleccionarSubpestana,
        alResponderEscenario = viewModel::alResponderEscenario,
        alCambiarEscenario = viewModel::alCambiarEscenario,
        alReiniciarSimulador = viewModel::alReiniciarSimulador,
        alResponderTrivia = viewModel::alResponderTrivia,
        alCambiarPregunta = viewModel::alCambiarPregunta,
        alReiniciarTrivias = viewModel::alReiniciarTrivias
    )
}

@Composable
private fun ContenidoPantallaAprender(
    estado: AprenderUiState,
    alSeleccionarSubpestana: (SubpestanaAprender) -> Unit,
    alResponderEscenario: (String, OpcionSimulador) -> Unit,
    alCambiarEscenario: (Int) -> Unit,
    alReiniciarSimulador: () -> Unit,
    alResponderTrivia: (PreguntaTrivia, Int) -> Unit,
    alCambiarPregunta: (Int) -> Unit,
    alReiniciarTrivias: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (estado.tieneDatosClima) {
            BannerEstadoGlobal(
                nivelAlerta = estado.nivelAlertaEfectivo,
                esEstadoManual = estado.esEstadoManual
            )
        }

        Text(
            text = "Aprender",
            style = MaterialTheme.typography.headlineSmall,
            color = TextoPrincipal
        )

        SelectorSegmentadoPildora(
            opciones = listOf(
                SubpestanaAprender.EL_NINO,
                SubpestanaAprender.SIMULADOR,
                SubpestanaAprender.TRIVIAS
            ),
            seleccionado = estado.subpestanaActiva,
            alSeleccionar = alSeleccionarSubpestana,
            etiqueta = { subpestana ->
                when (subpestana) {
                    SubpestanaAprender.EL_NINO -> "El Niño"
                    SubpestanaAprender.SIMULADOR -> "Simulador"
                    SubpestanaAprender.TRIVIAS -> "Trivias"
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (estado.subpestanaActiva) {
                SubpestanaAprender.EL_NINO -> {
                    SeccionInfografiasElNino(infografias = estado.infografias)
                }

                SubpestanaAprender.SIMULADOR -> {
                    SeccionSimuladorDecisiones(
                        escenarioActual = estado.escenarioActual,
                        indiceActual = estado.indiceEscenarioActual,
                        totalEscenarios = estado.escenariosSimulador.size,
                        progresoActual = estado.progresoEscenarioActual,
                        completados = estado.cantidadEscenariosCompletados,
                        decisionesSeguras = estado.cantidadDecisionesSeguras,
                        alResponder = alResponderEscenario,
                        alCambiarEscenario = alCambiarEscenario,
                        alReiniciar = alReiniciarSimulador
                    )
                }

                SubpestanaAprender.TRIVIAS -> {
                    SeccionTriviasCazadoresMitos(
                        preguntaActual = estado.preguntaActual,
                        indiceActual = estado.indicePreguntaActual,
                        totalPreguntas = estado.preguntasTrivia.size,
                        progresoActual = estado.progresoPreguntaActual,
                        respondidas = estado.cantidadPreguntasRespondidas,
                        aciertos = estado.cantidadAciertosTrivia,
                        alResponder = alResponderTrivia,
                        alCambiarPregunta = alCambiarPregunta,
                        alReiniciar = alReiniciarTrivias
                    )
                }
            }
        }
    }
}

@Composable
private fun SeccionInfografiasElNino(
    infografias: List<InfografiaElNino>
) {
    if (infografias.isEmpty()) return

    val estadoPaginador = rememberPagerState(pageCount = { infografias.size })
    val alcanceCorrutina = rememberCoroutineScope()

    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieTarjeta),
        border = BorderStroke(1.dp, BordeSutil),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HorizontalPager(
                state = estadoPaginador,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { pagina ->
                ContenidoTarjetaInfografia(
                    infografia = infografias[pagina],
                    totalInfografias = infografias.size
                )
            }

            IndicadorPaginasCarrusel(
                cantidad = infografias.size,
                paginaActual = estadoPaginador.currentPage
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        alcanceCorrutina.launch {
                            estadoPaginador.animateScrollToPage(
                                (estadoPaginador.currentPage - 1).coerceAtLeast(0)
                            )
                        }
                    },
                    enabled = estadoPaginador.currentPage > 0,
                    shape = FormaPildora,
                    border = BorderStroke(1.dp, BordeSutil),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SuperficieTarjeta,
                        contentColor = TextoPrincipal
                    ),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Anterior",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = {
                        alcanceCorrutina.launch {
                            estadoPaginador.animateScrollToPage(
                                (estadoPaginador.currentPage + 1).coerceAtMost(infografias.lastIndex)
                            )
                        }
                    },
                    enabled = estadoPaginador.currentPage < infografias.lastIndex,
                    shape = FormaPildora,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulPrimario,
                        contentColor = BlancoPuro,
                        disabledContainerColor = BordeSutil,
                        disabledContentColor = TextoSecundario
                    ),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Siguiente",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ContenidoTarjetaInfografia(
    infografia: InfografiaElNino,
    totalInfografias: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AcentoSuave
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(AzulPrimario),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = obtenerIconoInfografia(infografia.orden),
                        contentDescription = infografia.titulo,
                        tint = BlancoPuro,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Infografía ${infografia.orden} de $totalInfografias",
                        style = MaterialTheme.typography.labelMedium,
                        color = AzulPrimario
                    )
                    Text(
                        text = infografia.subtitulo,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextoPrincipal
                    )
                }
            }
        }

        Text(
            text = infografia.titulo,
            style = MaterialTheme.typography.titleLarge,
            color = TextoPrincipal
        )

        Text(
            text = infografia.descripcion,
            style = MaterialTheme.typography.bodyLarge,
            color = TextoSecundario
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = AcentoSuave
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextoPrincipal)) {
                        append("Dato clave: ")
                    }
                    append(infografia.datoClave)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextoPrincipal,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@Composable
private fun IndicadorPaginasCarrusel(
    cantidad: Int,
    paginaActual: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(cantidad) { indice ->
            val activa = indice == paginaActual
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .height(7.dp)
                    .width(if (activa) 22.dp else 7.dp)
                    .clip(FormaPildora)
                    .background(if (activa) AzulPrimario else BordeSutil)
            )
        }
    }
}

@Composable
private fun SeccionSimuladorDecisiones(
    escenarioActual: EscenarioSimulador?,
    indiceActual: Int,
    totalEscenarios: Int,
    progresoActual: ProgresoSimulador?,
    completados: Int,
    decisionesSeguras: Int,
    alResponder: (String, OpcionSimulador) -> Unit,
    alCambiarEscenario: (Int) -> Unit,
    alReiniciar: () -> Unit
) {
    if (escenarioActual == null) return

    val opcionElegida = progresoActual?.let { registro ->
        escenarioActual.opciones.firstOrNull { it.id == registro.opcionSeleccionadaId }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EncabezadoProgresoActividad(
            resumen = "$completados de $totalEscenarios escenarios · $decisionesSeguras decisiones seguras",
            mostrarReiniciar = completados > 0,
            alReiniciar = alReiniciar
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieTarjeta),
            border = BorderStroke(1.dp, BordeSutil),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ChipContextoSimulador(contexto = escenarioActual.contexto)
                        Text(
                            text = "Escenario ${indiceActual + 1} de $totalEscenarios",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextoSecundario
                        )
                    }

                    Text(
                        text = "¿Qué harías si...?",
                        style = MaterialTheme.typography.labelLarge,
                        color = AzulPrimario
                    )

                    Text(
                        text = escenarioActual.situacion,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextoPrincipal
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        escenarioActual.opciones.forEach { opcion ->
                            val seleccionada = opcionElegida?.id == opcion.id
                            OpcionTarjetaDecision(
                                texto = opcion.texto,
                                seleccionada = seleccionada,
                                estadoVisual = when {
                                    !seleccionada -> EstadoOpcionVisual.NEUTRO
                                    opcion.esSegura -> EstadoOpcionVisual.CORRECTA
                                    else -> EstadoOpcionVisual.INCORRECTA
                                },
                                alPulsar = { alResponder(escenarioActual.id, opcion) }
                            )
                        }
                    }

                    if (opcionElegida != null) {
                        CajaDevolucionInmediata(
                            esPositiva = opcionElegida.esSegura,
                            titulo = if (opcionElegida.esSegura) "Decisión segura" else "Decisión peligrosa",
                            explicacion = opcionElegida.devolucion
                        )
                    }
                }

                FilaControlesNavegacionActividad(
                    puedeRetroceder = indiceActual > 0,
                    puedeAvanzar = indiceActual < totalEscenarios - 1,
                    etiquetaSiguiente = "Siguiente escenario",
                    alRetroceder = { alCambiarEscenario(-1) },
                    alAvanzar = { alCambiarEscenario(1) }
                )
            }
        }
    }
}

@Composable
private fun SeccionTriviasCazadoresMitos(
    preguntaActual: PreguntaTrivia?,
    indiceActual: Int,
    totalPreguntas: Int,
    progresoActual: ProgresoTrivia?,
    respondidas: Int,
    aciertos: Int,
    alResponder: (PreguntaTrivia, Int) -> Unit,
    alCambiarPregunta: (Int) -> Unit,
    alReiniciar: () -> Unit
) {
    if (preguntaActual == null) return

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EncabezadoProgresoActividad(
            resumen = "Pregunta ${indiceActual + 1} de $totalPreguntas · $aciertos aciertos",
            mostrarReiniciar = respondidas > 0,
            alReiniciar = alReiniciar
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieTarjeta),
            border = BorderStroke(1.dp, BordeSutil),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = FormaPildora,
                            color = AcentoSuave
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = AzulPrimario,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Cazadores de Mitos",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = AzulPrimario
                                )
                            }
                        }

                        Text(
                            text = "$respondidas/$totalPreguntas respondidas",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextoSecundario
                        )
                    }

                    Text(
                        text = preguntaActual.enunciado,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextoPrincipal
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        preguntaActual.opciones.forEachIndexed { indiceOpcion, textoOpcion ->
                            val fueRespondida = progresoActual != null
                            val esElegida = progresoActual?.opcionSeleccionadaIndice == indiceOpcion
                            val esLaCorrecta = indiceOpcion == preguntaActual.indiceRespuestaCorrecta
                            val estadoVisual = when {
                                !fueRespondida -> EstadoOpcionVisual.NEUTRO
                                esLaCorrecta -> EstadoOpcionVisual.CORRECTA
                                esElegida -> EstadoOpcionVisual.INCORRECTA
                                else -> EstadoOpcionVisual.NEUTRO
                            }

                            OpcionTarjetaDecision(
                                texto = textoOpcion,
                                seleccionada = esElegida,
                                estadoVisual = estadoVisual,
                                alPulsar = { alResponder(preguntaActual, indiceOpcion) }
                            )
                        }
                    }

                    if (progresoActual != null) {
                        CajaDevolucionInmediata(
                            esPositiva = progresoActual.esCorrecta,
                            titulo = if (progresoActual.esCorrecta) "¡Respuesta correcta!" else "Respuesta incorrecta",
                            explicacion = preguntaActual.explicacionInmediata
                        )
                    }
                }

                FilaControlesNavegacionActividad(
                    puedeRetroceder = indiceActual > 0,
                    puedeAvanzar = indiceActual < totalPreguntas - 1,
                    etiquetaSiguiente = "Siguiente pregunta",
                    alRetroceder = { alCambiarPregunta(-1) },
                    alAvanzar = { alCambiarPregunta(1) }
                )
            }
        }
    }
}

@Composable
private fun EncabezadoProgresoActividad(
    resumen: String,
    mostrarReiniciar: Boolean,
    alReiniciar: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = resumen,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextoSecundario,
            modifier = Modifier.weight(1f)
        )
        if (mostrarReiniciar) {
            TextButton(
                onClick = alReiniciar,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = AzulPrimario,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Reiniciar",
                    style = MaterialTheme.typography.labelLarge,
                    color = AzulPrimario
                )
            }
        }
    }
}

@Composable
private fun ChipContextoSimulador(
    contexto: ContextoSimulador
) {
    val (icono, etiqueta) = when (contexto) {
        ContextoSimulador.HOGAR -> Icons.Default.Home to "Hogar"
        ContextoSimulador.VIA_PUBLICA -> Icons.Default.Place to "Vía pública"
        ContextoSimulador.VEHICULO -> Icons.Default.LocationOn to "Vehículo"
    }

    Surface(
        shape = FormaPildora,
        color = AcentoSuave
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = etiqueta,
                tint = AzulPrimario,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = AzulPrimario
            )
        }
    }
}

private enum class EstadoOpcionVisual {
    NEUTRO,
    CORRECTA,
    INCORRECTA
}

@Composable
private fun OpcionTarjetaDecision(
    texto: String,
    seleccionada: Boolean,
    estadoVisual: EstadoOpcionVisual,
    alPulsar: () -> Unit
) {
    val colorFondo = when (estadoVisual) {
        EstadoOpcionVisual.NEUTRO -> if (seleccionada) AcentoSuave else FondoPantalla
        EstadoOpcionVisual.CORRECTA -> SemaforoBajoPastel
        EstadoOpcionVisual.INCORRECTA -> SemaforoAltoPastel
    }
    val colorBorde = when (estadoVisual) {
        EstadoOpcionVisual.NEUTRO -> if (seleccionada) AzulPrimario else BordeSutil
        EstadoOpcionVisual.CORRECTA -> SemaforoBajo
        EstadoOpcionVisual.INCORRECTA -> SemaforoAlto
    }
    val colorTexto = when (estadoVisual) {
        EstadoOpcionVisual.NEUTRO -> TextoPrincipal
        EstadoOpcionVisual.CORRECTA -> TextoSeguroOscuro
        EstadoOpcionVisual.INCORRECTA -> TextoPeligroOscuro
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = alPulsar),
        shape = RoundedCornerShape(16.dp),
        color = colorFondo,
        border = BorderStroke(
            width = if (estadoVisual != EstadoOpcionVisual.NEUTRO || seleccionada) 1.5.dp else 1.dp,
            color = colorBorde
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = colorTexto,
                modifier = Modifier.weight(1f)
            )
            when (estadoVisual) {
                EstadoOpcionVisual.CORRECTA -> {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Opción segura o correcta",
                        tint = SemaforoBajo,
                        modifier = Modifier.size(20.dp)
                    )
                }

                EstadoOpcionVisual.INCORRECTA -> {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Opción peligrosa o incorrecta",
                        tint = SemaforoAlto,
                        modifier = Modifier.size(20.dp)
                    )
                }

                EstadoOpcionVisual.NEUTRO -> Unit
            }
        }
    }
}

@Composable
private fun CajaDevolucionInmediata(
    esPositiva: Boolean,
    titulo: String,
    explicacion: String
) {
    val colorFondo = if (esPositiva) SemaforoBajoPastel else SemaforoAltoPastel
    val colorBorde = if (esPositiva) SemaforoBajo else SemaforoAlto
    val colorTexto = if (esPositiva) TextoSeguroOscuro else TextoPeligroOscuro
    val icono = if (esPositiva) Icons.Default.CheckCircle else Icons.Default.Warning

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colorFondo,
        border = BorderStroke(1.5.dp, colorBorde)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = titulo,
                tint = colorBorde,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleSmall,
                    color = colorTexto
                )
                Text(
                    text = explicacion,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorTexto
                )
            }
        }
    }
}

@Composable
private fun FilaControlesNavegacionActividad(
    puedeRetroceder: Boolean,
    puedeAvanzar: Boolean,
    etiquetaSiguiente: String,
    alRetroceder: () -> Unit,
    alAvanzar: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = alRetroceder,
            enabled = puedeRetroceder,
            shape = FormaPildora,
            border = BorderStroke(1.dp, BordeSutil),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = SuperficieTarjeta,
                contentColor = TextoPrincipal
            ),
            contentPadding = PaddingValues(vertical = 13.dp),
            modifier = Modifier.weight(0.9f)
        ) {
            Text(
                text = "Anterior",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Button(
            onClick = alAvanzar,
            enabled = puedeAvanzar,
            shape = FormaPildora,
            colors = ButtonDefaults.buttonColors(
                containerColor = AzulPrimario,
                contentColor = BlancoPuro,
                disabledContainerColor = BordeSutil,
                disabledContentColor = TextoSecundario
            ),
            contentPadding = PaddingValues(vertical = 13.dp),
            modifier = Modifier.weight(1.3f)
        ) {
            Text(
                text = etiquetaSiguiente,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

private fun obtenerIconoInfografia(orden: Int): ImageVector = when (orden) {
    1 -> Icons.Default.Info
    2 -> Icons.Default.Place
    3 -> Icons.Default.Warning
    4 -> Icons.Default.Star
    else -> Icons.Default.Notifications
}

@Preview(showBackground = true)
@Composable
private fun PantallaAprenderInfografiasPreview() {
    TemaElPibe {
        ContenidoPantallaAprender(
            estado = AprenderUiState(
                tieneDatosClima = true,
                nivelAlertaEfectivo = NivelAlerta.MODERADO,
                esEstadoManual = false,
                subpestanaActiva = SubpestanaAprender.EL_NINO,
                infografias = listOf(
                    InfografiaElNino(
                        id = "info_01",
                        orden = 1,
                        titulo = "¿Qué es El Niño?",
                        subtitulo = "El origen en el océano Pacífico",
                        descripcion = "El Niño es la fase cálida del ciclo ENOS y puede traer lluvias más intensas a la región bonaerense.",
                        datoClave = "En terreno llano y con el suelo saturado, el agua drena lento y se acumula."
                    )
                )
            ),
            alSeleccionarSubpestana = {},
            alResponderEscenario = { _, _ -> },
            alCambiarEscenario = {},
            alReiniciarSimulador = {},
            alResponderTrivia = { _, _ -> },
            alCambiarPregunta = {},
            alReiniciarTrivias = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PantallaAprenderSimuladorPreview() {
    val escenarioEjemplo = EscenarioSimulador(
        id = "sim_01",
        contexto = ContextoSimulador.HOGAR,
        situacion = "Empieza a entrar agua por la puerta cerca de una zapatilla eléctrica enchufada.",
        opciones = listOf(
            OpcionSimulador(
                id = "sim_01_a",
                texto = "Cortar la llave térmica general desde un lugar seco.",
                esSegura = true,
                devolucion = "Decisión segura: cortar la energía desde el tablero principal evita descargas."
            ),
            OpcionSimulador(
                id = "sim_01_b",
                texto = "Desenchufar los aparatos pisando el agua.",
                esSegura = false,
                devolucion = "Decisión peligrosa: el agua conduce la electricidad."
            )
        )
    )
    TemaElPibe {
        ContenidoPantallaAprender(
            estado = AprenderUiState(
                subpestanaActiva = SubpestanaAprender.SIMULADOR,
                escenariosSimulador = listOf(escenarioEjemplo),
                progresoSimuladorPorId = mapOf(
                    escenarioEjemplo.id to ProgresoSimulador(
                        escenarioId = escenarioEjemplo.id,
                        opcionSeleccionadaId = "sim_01_a",
                        fueDecisionSegura = true,
                        fechaCompletadoEpochMs = 0L
                    )
                )
            ),
            alSeleccionarSubpestana = {},
            alResponderEscenario = { _, _ -> },
            alCambiarEscenario = {},
            alReiniciarSimulador = {},
            alResponderTrivia = { _, _ -> },
            alCambiarPregunta = {},
            alReiniciarTrivias = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PantallaAprenderTriviasPreview() {
    val preguntaEjemplo = PreguntaTrivia(
        id = "triv_01",
        enunciado = "\"El Niño\" es una tormenta puntual que dura apenas un fin de semana.",
        opciones = listOf("Verdadero", "Falso"),
        indiceRespuestaCorrecta = 1,
        explicacionInmediata = "Falso. Es un fenómeno climático que persiste varios meses."
    )
    TemaElPibe {
        ContenidoPantallaAprender(
            estado = AprenderUiState(
                subpestanaActiva = SubpestanaAprender.TRIVIAS,
                preguntasTrivia = listOf(preguntaEjemplo),
                progresoTriviaPorId = mapOf(
                    preguntaEjemplo.id to ProgresoTrivia(
                        preguntaId = preguntaEjemplo.id,
                        opcionSeleccionadaIndice = 1,
                        esCorrecta = true,
                        fechaRespondidaEpochMs = 0L
                    )
                )
            ),
            alSeleccionarSubpestana = {},
            alResponderEscenario = { _, _ -> },
            alCambiarEscenario = {},
            alReiniciarSimulador = {},
            alResponderTrivia = { _, _ -> },
            alCambiarPregunta = {},
            alReiniciarTrivias = {}
        )
    }
}
