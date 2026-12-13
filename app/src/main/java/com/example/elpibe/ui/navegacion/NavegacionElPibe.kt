package com.example.elpibe.ui.navegacion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.elpibe.AppContainer
import com.example.elpibe.domain.modelo.DatosClima
import com.example.elpibe.domain.modelo.PerfilHogar
import com.example.elpibe.domain.modelo.TipoVivienda
import com.example.elpibe.ui.componentes.BarraNavegacionInferior
import com.example.elpibe.ui.onboarding.OnboardingViewModel
import com.example.elpibe.ui.onboarding.PantallaOnboarding
import com.example.elpibe.ui.tema.AzulPrimario
import com.example.elpibe.ui.tema.BordeSutil
import com.example.elpibe.ui.tema.FondoPantalla
import com.example.elpibe.ui.tema.FormaPildora
import com.example.elpibe.ui.tema.SuperficieTarjeta
import com.example.elpibe.ui.tema.TemaElPibe
import com.example.elpibe.ui.tema.TextoPrincipal
import com.example.elpibe.ui.tema.TextoSecundario

/**
 * Grafo principal de navegacion Compose de El Pibe (Scaffold + NavHost).
 */
@Composable
fun NavegacionElPibe(
    contenedorApp: AppContainer
) {
    val navegacionViewModel: NavegacionViewModel = viewModel(
        factory = NavegacionViewModel.factory(
            perfilHogarRepositorio = contenedorApp.perfilHogarRepositorio,
            climaRepositorio = contenedorApp.climaRepositorio
        )
    )
    val estadoRaiz by navegacionViewModel.estado.collectAsState()

    if (estadoRaiz.cargandoPerfilInicial) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = AzulPrimario)
        }
        return
    }

    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route
    val destinoInicial = remember {
        if (estadoRaiz.onboardingCompletado) {
            RutasElPibe.RUTA_MI_ZONA
        } else {
            RutasElPibe.RUTA_ONBOARDING
        }
    }
    val mostrarBarraInferior = rutaActual == RutasElPibe.RUTA_MI_ZONA ||
        rutaActual == RutasElPibe.RUTA_APRENDER

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = FondoPantalla,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarraInferior) {
                BarraNavegacionInferior(
                    rutaActual = rutaActual,
                    alSeleccionarDestino = { destino ->
                        if (rutaActual != destino.ruta) {
                            navController.navigate(destino.ruta) {
                                popUpTo(RutasElPibe.RUTA_MI_ZONA) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { rellenoInterno ->
        NavHost(
            navController = navController,
            startDestination = destinoInicial,
            modifier = Modifier
                .fillMaxSize()
                .padding(rellenoInterno)
        ) {
            composable(route = RutasElPibe.RUTA_ONBOARDING) {
                val onboardingViewModel: OnboardingViewModel = viewModel(
                    factory = OnboardingViewModel.factory(
                        esEdicion = false,
                        perfilHogarRepositorio = contenedorApp.perfilHogarRepositorio
                    )
                )
                PantallaOnboarding(
                    viewModel = onboardingViewModel,
                    alFinalizarGuardado = {
                        navegacionViewModel.sincronizarClimaParaPerfilActual()
                        navController.navigate(RutasElPibe.RUTA_MI_ZONA) {
                            popUpTo(RutasElPibe.RUTA_ONBOARDING) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    alVolver = null
                )
            }

            composable(route = RutasElPibe.RUTA_MI_ZONA) {
                PantallaMiZonaTemporal(
                    perfil = estadoRaiz.perfilHogar,
                    datosClima = estadoRaiz.datosClima,
                    alEditarContexto = {
                        navController.navigate(RutasElPibe.RUTA_EDITAR_CONTEXTO)
                    }
                )
            }

            composable(route = RutasElPibe.RUTA_APRENDER) {
                PantallaAprenderTemporal()
            }

            composable(route = RutasElPibe.RUTA_EDITAR_CONTEXTO) {
                val edicionViewModel: OnboardingViewModel = viewModel(
                    factory = OnboardingViewModel.factory(
                        esEdicion = true,
                        perfilHogarRepositorio = contenedorApp.perfilHogarRepositorio
                    )
                )
                PantallaOnboarding(
                    viewModel = edicionViewModel,
                    alFinalizarGuardado = { cambioLocalidad ->
                        if (cambioLocalidad) {
                            navegacionViewModel.sincronizarClimaParaPerfilActual()
                        }
                        navController.popBackStack()
                    },
                    alVolver = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@Composable
private fun PantallaMiZonaTemporal(
    perfil: PerfilHogar?,
    datosClima: DatosClima?,
    alEditarContexto: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Localidad",
                    tint = AzulPrimario,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = perfil?.nombreLocalidad?.ifBlank { "Sin localidad" } ?: "Mi Zona",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextoPrincipal
                )
            }

            OutlinedButton(
                onClick = alEditarContexto,
                shape = FormaPildora,
                border = BorderStroke(1.dp, BordeSutil),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = AzulPrimario,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Editar contexto",
                    style = MaterialTheme.typography.labelLarge,
                    color = AzulPrimario
                )
            }
        }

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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Perfil guardado localmente (Room)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextoPrincipal
                )
                if (perfil == null) {
                    Text(
                        text = "Aún no hay un perfil cargado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoSecundario
                    )
                } else {
                    val viviendaTexto = when (perfil.tipoVivienda) {
                        TipoVivienda.PLANTA_BAJA -> "Planta baja"
                        TipoVivienda.PISO_ALTO -> "Piso alto / Depto."
                    }
                    val ubicacionDetalle = listOf(perfil.nombreLocalidad, perfil.provincia)
                        .filter { it.isNotBlank() }
                        .joinToString(", ")

                    Text(
                        text = "Ubicación: $ubicacionDetalle (${if (perfil.usaUbicacionGps) "GPS aproximado" else "Manual"})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Vivienda: $viviendaTexto · Cerca de arroyo: ${if (perfil.cercaDeArroyo) "Sí" else "No"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Integrantes: ${perfil.cantidadAdultos} adultos, ${perfil.cantidadNinos} niños, ${perfil.cantidadMovilidadReducida} mayores/mov. reducida, ${perfil.cantidadMascotas} mascotas",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Electrodependientes: ${if (perfil.hayElectrodependientes) "Sí" else "No"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Medicamentos críticos: ${
                            if (perfil.medicamentosCriticos.isEmpty()) "Ninguno"
                            else perfil.medicamentosCriticos.joinToString(", ")
                        }",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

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
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Monitor climático (Iteración 4)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextoPrincipal
                )
                Text(
                    text = if (datosClima != null) {
                        "Última caché sincronizada para ${datosClima.nombreLocalidad}: ${datosClima.lluviaHoyMm} mm hoy · Día típico: ${datosClima.diaTipicoMm} mm · Nivel: ${datosClima.nivelAlertaEfectivo.name}"
                    } else {
                        "El semáforo preventivo, comparativa Open-Meteo y selector manual offline se completarán en la Iteración 4."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
            }
        }
    }
}

@Composable
private fun PantallaAprenderTemporal() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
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
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Aprender",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextoPrincipal
                )
                Text(
                    text = "Infografías de El Niño, Simulador \"¿Qué harías si...?\" y Trivias \"Cazadores de Mitos\" se implementarán en la Iteración 5.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PantallaMiZonaTemporalPreview() {
    TemaElPibe {
        PantallaMiZonaTemporal(
            perfil = PerfilHogar(
                onboardingCompletado = true,
                nombreLocalidad = "La Plata",
                provincia = "Buenos Aires",
                tipoVivienda = TipoVivienda.PLANTA_BAJA,
                cercaDeArroyo = true,
                cantidadAdultos = 2,
                hayElectrodependientes = true,
                medicamentosCriticos = listOf("Insulina")
            ),
            datosClima = null,
            alEditarContexto = {}
        )
    }
}
