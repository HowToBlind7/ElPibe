package com.example.elpibe.ui.mizona

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.elpibe.domain.casodeuso.EvaluarAnomaliaLluviaCasoDeUso
import com.example.elpibe.domain.casodeuso.GenerarRecomendacionContextualCasoDeUso
import com.example.elpibe.domain.modelo.DatosClima
import com.example.elpibe.domain.modelo.NivelAlerta
import com.example.elpibe.domain.modelo.PerfilHogar
import com.example.elpibe.domain.modelo.RecomendacionContextual
import com.example.elpibe.domain.modelo.ResumenAnomaliaLluvia
import com.example.elpibe.domain.repositorio.ClimaRepositorio
import com.example.elpibe.domain.repositorio.PerfilHogarRepositorio
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Estado inmutable de la pantalla Mi Zona (HU-POC-06 a HU-POC-09).
 */
data class MiZonaUiState(
    val perfilHogar: PerfilHogar? = null,
    val datosClima: DatosClima? = null,
    val resumenAnomalia: ResumenAnomaliaLluvia? = null,
    val recomendacionContextual: RecomendacionContextual? = null,
    val estaCargando: Boolean = false,
    val sinConexion: Boolean = false,
    val mensajeError: String? = null
) {
    val nombreLocalidadVisible: String
        get() = perfilHogar?.nombreLocalidad?.takeIf { it.isNotBlank() }
            ?: datosClima?.nombreLocalidad
            ?: ""

    val provinciaVisible: String
        get() = perfilHogar?.provincia.orEmpty()

    val nivelAlertaEfectivo: NivelAlerta
        get() = datosClima?.nivelAlertaEfectivo ?: NivelAlerta.BAJO

    val esEstadoManual: Boolean
        get() = datosClima?.esEstadoManual == true
}

private data class EstadoRedMiZona(
    val estaCargando: Boolean = false,
    val sinConexion: Boolean = false,
    val mensajeError: String? = null
)

/**
 * ViewModel de Mi Zona que observa Room (SSOT) y coordina las consultas a Open-Meteo
 * junto con el selector manual offline del semaforo.
 */
class MiZonaViewModel(
    private val perfilHogarRepositorio: PerfilHogarRepositorio,
    private val climaRepositorio: ClimaRepositorio,
    private val evaluarAnomaliaLluvia: EvaluarAnomaliaLluviaCasoDeUso,
    private val generarRecomendacionContextual: GenerarRecomendacionContextualCasoDeUso
) : ViewModel() {

    private val _estadoRed = MutableStateFlow(EstadoRedMiZona())
    private var trabajoActualizacion: Job? = null

    val estado: StateFlow<MiZonaUiState> = combine(
        perfilHogarRepositorio.observarPerfil(),
        climaRepositorio.observarDatosClima(),
        _estadoRed
    ) { perfil, clima, red ->
        val nivelEfectivo = clima?.nivelAlertaEfectivo ?: NivelAlerta.BAJO
        val anomalia = clima?.let { evaluarAnomaliaLluvia(it.lluviaHoyMm, it.diaTipicoMm) }
        val recomendacion = perfil?.let { generarRecomendacionContextual(it, nivelEfectivo) }

        MiZonaUiState(
            perfilHogar = perfil,
            datosClima = clima,
            resumenAnomalia = anomalia,
            recomendacionContextual = recomendacion,
            estaCargando = red.estaCargando,
            sinConexion = red.sinConexion,
            mensajeError = red.mensajeError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MiZonaUiState()
    )

    init {
        observarCambiosDeLocalidad()
    }

    private fun observarCambiosDeLocalidad() {
        viewModelScope.launch {
            var claveAnterior: String? = null
            perfilHogarRepositorio.observarPerfil()
                .distinctUntilChangedBy { perfil ->
                    perfil?.let { "${it.nombreLocalidad}|${it.latitud}|${it.longitud}" }
                }
                .collect { perfil ->
                    if (perfil == null || perfil.nombreLocalidad.isBlank()) return@collect
                    val claveActual = "${perfil.nombreLocalidad}|${perfil.latitud}|${perfil.longitud}"
                    val esPrimeraEmision = claveAnterior == null
                    claveAnterior = claveActual

                    val debeActualizar = if (esPrimeraEmision) {
                        val cacheActual = climaRepositorio.observarDatosClima().first()
                        cacheActual == null ||
                            !cacheActual.nombreLocalidad.equals(perfil.nombreLocalidad, ignoreCase = true)
                    } else {
                        true
                    }

                    if (debeActualizar) {
                        ejecutarActualizacion(perfil)
                    }
                }
        }
    }

    fun alActualizarClima() {
        viewModelScope.launch {
            val perfil = estado.value.perfilHogar
                ?: perfilHogarRepositorio.obtenerPerfilActual()
                ?: return@launch
            if (perfil.nombreLocalidad.isBlank()) return@launch
            ejecutarActualizacion(perfil)
        }
    }

    fun alSeleccionarNivelManual(nivel: NivelAlerta) {
        viewModelScope.launch {
            climaRepositorio.establecerNivelAlertaManual(nivel)
        }
    }

    fun alVolverAAutomatico() {
        viewModelScope.launch {
            climaRepositorio.establecerNivelAlertaManual(null)
        }
    }

    private fun ejecutarActualizacion(perfil: PerfilHogar) {
        if (trabajoActualizacion?.isActive == true) return
        trabajoActualizacion = viewModelScope.launch {
            _estadoRed.update {
                it.copy(
                    estaCargando = true,
                    mensajeError = null
                )
            }

            climaRepositorio.actualizarClima(
                nombreLocalidad = perfil.nombreLocalidad,
                latitud = perfil.latitud,
                longitud = perfil.longitud
            ).onSuccess {
                _estadoRed.update {
                    it.copy(
                        estaCargando = false,
                        sinConexion = false,
                        mensajeError = null
                    )
                }
            }.onFailure {
                _estadoRed.update {
                    it.copy(
                        estaCargando = false,
                        sinConexion = true,
                        mensajeError = "No pudimos conectarnos a Open-Meteo. Verificá tu conexión e intentá nuevamente."
                    )
                }
            }
        }
    }

    companion object {
        fun factory(
            perfilHogarRepositorio: PerfilHogarRepositorio,
            climaRepositorio: ClimaRepositorio,
            evaluarAnomaliaLluvia: EvaluarAnomaliaLluviaCasoDeUso,
            generarRecomendacionContextual: GenerarRecomendacionContextualCasoDeUso
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                MiZonaViewModel(
                    perfilHogarRepositorio = perfilHogarRepositorio,
                    climaRepositorio = climaRepositorio,
                    evaluarAnomaliaLluvia = evaluarAnomaliaLluvia,
                    generarRecomendacionContextual = generarRecomendacionContextual
                )
            }
        }
    }
}
