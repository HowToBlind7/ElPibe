package com.example.elpibe.ui.navegacion

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.elpibe.AppContainer
import com.example.elpibe.ui.aprender.AprenderViewModel
import com.example.elpibe.ui.aprender.PantallaAprender
import com.example.elpibe.ui.componentes.BarraNavegacionInferior
import com.example.elpibe.ui.mizona.MiZonaViewModel
import com.example.elpibe.ui.mizona.PantallaMiZona
import com.example.elpibe.ui.onboarding.OnboardingViewModel
import com.example.elpibe.ui.onboarding.PantallaOnboarding
import com.example.elpibe.ui.tema.AzulPrimario
import com.example.elpibe.ui.tema.FondoPantalla

/**
 * Grafo principal de navegacion Compose de El Pibe (Scaffold + NavHost).
 */
@Composable
fun NavegacionElPibe(
    contenedorApp: AppContainer
) {
    val navegacionViewModel: NavegacionViewModel = viewModel(
        factory = NavegacionViewModel.factory(
            perfilHogarRepositorio = contenedorApp.perfilHogarRepositorio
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
                        navController.navigate(RutasElPibe.RUTA_MI_ZONA) {
                            popUpTo(RutasElPibe.RUTA_ONBOARDING) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    alVolver = null
                )
            }

            composable(route = RutasElPibe.RUTA_MI_ZONA) {
                val miZonaViewModel: MiZonaViewModel = viewModel(
                    factory = MiZonaViewModel.factory(
                        perfilHogarRepositorio = contenedorApp.perfilHogarRepositorio,
                        climaRepositorio = contenedorApp.climaRepositorio,
                        evaluarAnomaliaLluvia = contenedorApp.evaluarAnomaliaLluviaCasoDeUso,
                        generarRecomendacionContextual = contenedorApp.generarRecomendacionContextualCasoDeUso
                    )
                )
                PantallaMiZona(
                    viewModel = miZonaViewModel,
                    alEditarContexto = {
                        navController.navigate(RutasElPibe.RUTA_EDITAR_CONTEXTO)
                    }
                )
            }

            composable(route = RutasElPibe.RUTA_APRENDER) {
                val aprenderViewModel: AprenderViewModel = viewModel(
                    factory = AprenderViewModel.factory(
                        gamificacionRepositorio = contenedorApp.gamificacionRepositorio,
                        climaRepositorio = contenedorApp.climaRepositorio
                    )
                )
                PantallaAprender(viewModel = aprenderViewModel)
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
                    alFinalizarGuardado = {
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
