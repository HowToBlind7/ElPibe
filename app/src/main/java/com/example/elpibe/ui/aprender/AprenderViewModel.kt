package com.example.elpibe.ui.aprender

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.elpibe.domain.modelo.EscenarioSimulador
import com.example.elpibe.domain.modelo.InfografiaElNino
import com.example.elpibe.domain.modelo.NivelAlerta
import com.example.elpibe.domain.modelo.OpcionSimulador
import com.example.elpibe.domain.modelo.PreguntaTrivia
import com.example.elpibe.domain.modelo.ProgresoSimulador
import com.example.elpibe.domain.modelo.ProgresoTrivia
import com.example.elpibe.domain.repositorio.ClimaRepositorio
import com.example.elpibe.domain.repositorio.GamificacionRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Subpestanas exclusivas de la pantalla Aprender (una activa a pantalla completa por vez).
 */
enum class SubpestanaAprender {
    EL_NINO,
    SIMULADOR,
    TRIVIAS
}

/**
 * Estado inmutable de la pantalla Aprender (HU-POC-10, HU-POC-11 y HU-POC-12).
 */
data class AprenderUiState(
    val tieneDatosClima: Boolean = false,
    val nivelAlertaEfectivo: NivelAlerta = NivelAlerta.BAJO,
    val esEstadoManual: Boolean = false,
    val subpestanaActiva: SubpestanaAprender = SubpestanaAprender.EL_NINO,
    val infografias: List<InfografiaElNino> = emptyList(),
    val escenariosSimulador: List<EscenarioSimulador> = emptyList(),
    val indiceEscenarioActual: Int = 0,
    val progresoSimuladorPorId: Map<String, ProgresoSimulador> = emptyMap(),
    val preguntasTrivia: List<PreguntaTrivia> = emptyList(),
    val indicePreguntaActual: Int = 0,
    val progresoTriviaPorId: Map<String, ProgresoTrivia> = emptyMap()
) {
    val escenarioActual: EscenarioSimulador?
        get() = escenariosSimulador.getOrNull(indiceEscenarioActual)

    val progresoEscenarioActual: ProgresoSimulador?
        get() = escenarioActual?.let { progresoSimuladorPorId[it.id] }

    val cantidadEscenariosCompletados: Int
        get() = progresoSimuladorPorId.size

    val cantidadDecisionesSeguras: Int
        get() = progresoSimuladorPorId.values.count { it.fueDecisionSegura }

    val preguntaActual: PreguntaTrivia?
        get() = preguntasTrivia.getOrNull(indicePreguntaActual)

    val progresoPreguntaActual: ProgresoTrivia?
        get() = preguntaActual?.let { progresoTriviaPorId[it.id] }

    val cantidadPreguntasRespondidas: Int
        get() = progresoTriviaPorId.size

    val cantidadAciertosTrivia: Int
        get() = progresoTriviaPorId.values.count { it.esCorrecta }
}

private data class EstadoNavegacionInternaAprender(
    val subpestanaActiva: SubpestanaAprender = SubpestanaAprender.EL_NINO,
    val indiceEscenarioActual: Int = 0,
    val indicePreguntaActual: Int = 0
)

/**
 * ViewModel de la pestana Aprender (100 % offline con progreso persistido en Room).
 */
class AprenderViewModel(
    private val gamificacionRepositorio: GamificacionRepositorio,
    climaRepositorio: ClimaRepositorio
) : ViewModel() {

    private val infografiasBase: List<InfografiaElNino> =
        gamificacionRepositorio.obtenerInfografias()
    private val escenariosBase: List<EscenarioSimulador> =
        gamificacionRepositorio.obtenerEscenariosSimulador()
    private val preguntasBase: List<PreguntaTrivia> =
        gamificacionRepositorio.obtenerPreguntasTrivia()

    private val _estadoInterno = MutableStateFlow(EstadoNavegacionInternaAprender())

    val estado: StateFlow<AprenderUiState> = combine(
        climaRepositorio.observarDatosClima(),
        gamificacionRepositorio.observarProgresoSimulador(),
        gamificacionRepositorio.observarProgresoTrivias(),
        _estadoInterno
    ) { clima, listaSimulador, listaTrivias, interno ->
        val indiceEscenarioSeguro = if (escenariosBase.isEmpty()) {
            0
        } else {
            interno.indiceEscenarioActual.coerceIn(0, escenariosBase.lastIndex)
        }
        val indicePreguntaSeguro = if (preguntasBase.isEmpty()) {
            0
        } else {
            interno.indicePreguntaActual.coerceIn(0, preguntasBase.lastIndex)
        }

        AprenderUiState(
            tieneDatosClima = clima != null,
            nivelAlertaEfectivo = clima?.nivelAlertaEfectivo ?: NivelAlerta.BAJO,
            esEstadoManual = clima?.esEstadoManual == true,
            subpestanaActiva = interno.subpestanaActiva,
            infografias = infografiasBase,
            escenariosSimulador = escenariosBase,
            indiceEscenarioActual = indiceEscenarioSeguro,
            progresoSimuladorPorId = listaSimulador.associateBy { it.escenarioId },
            preguntasTrivia = preguntasBase,
            indicePreguntaActual = indicePreguntaSeguro,
            progresoTriviaPorId = listaTrivias.associateBy { it.preguntaId }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AprenderUiState(
            infografias = infografiasBase,
            escenariosSimulador = escenariosBase,
            preguntasTrivia = preguntasBase
        )
    )

    /**
     * Garantiza que El Nino sea siempre la vista activa por defecto al entrar en Aprender (HU-POC-10).
     */
    fun alIngresarAPantalla() {
        _estadoInterno.update {
            it.copy(subpestanaActiva = SubpestanaAprender.EL_NINO)
        }
    }

    fun alSeleccionarSubpestana(subpestana: SubpestanaAprender) {
        _estadoInterno.update { it.copy(subpestanaActiva = subpestana) }
    }

    fun alResponderEscenario(escenarioId: String, opcion: OpcionSimulador) {
        viewModelScope.launch {
            gamificacionRepositorio.guardarProgresoSimulador(
                escenarioId = escenarioId,
                opcionSeleccionadaId = opcion.id,
                fueDecisionSegura = opcion.esSegura
            )
        }
    }

    fun alCambiarEscenario(delta: Int) {
        if (escenariosBase.isEmpty()) return
        _estadoInterno.update { actual ->
            val siguiente = (actual.indiceEscenarioActual + delta)
                .coerceIn(0, escenariosBase.lastIndex)
            actual.copy(indiceEscenarioActual = siguiente)
        }
    }

    fun alReiniciarSimulador() {
        viewModelScope.launch {
            gamificacionRepositorio.reiniciarProgresoSimulador()
            _estadoInterno.update { it.copy(indiceEscenarioActual = 0) }
        }
    }

    fun alResponderTrivia(pregunta: PreguntaTrivia, indiceOpcion: Int) {
        val esCorrecta = indiceOpcion == pregunta.indiceRespuestaCorrecta
        viewModelScope.launch {
            gamificacionRepositorio.guardarProgresoTrivia(
                preguntaId = pregunta.id,
                opcionSeleccionadaIndice = indiceOpcion,
                esCorrecta = esCorrecta
            )
        }
    }

    fun alCambiarPregunta(delta: Int) {
        if (preguntasBase.isEmpty()) return
        _estadoInterno.update { actual ->
            val siguiente = (actual.indicePreguntaActual + delta)
                .coerceIn(0, preguntasBase.lastIndex)
            actual.copy(indicePreguntaActual = siguiente)
        }
    }

    fun alReiniciarTrivias() {
        viewModelScope.launch {
            gamificacionRepositorio.reiniciarProgresoTrivias()
            _estadoInterno.update { it.copy(indicePreguntaActual = 0) }
        }
    }

    companion object {
        fun factory(
            gamificacionRepositorio: GamificacionRepositorio,
            climaRepositorio: ClimaRepositorio
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AprenderViewModel(
                    gamificacionRepositorio = gamificacionRepositorio,
                    climaRepositorio = climaRepositorio
                )
            }
        }
    }
}
