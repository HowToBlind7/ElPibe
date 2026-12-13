package com.example.elpibe.data.mapper

import com.example.elpibe.data.local.entidad.ProgresoSimuladorEntidad
import com.example.elpibe.data.local.entidad.ProgresoTriviaEntidad
import com.example.elpibe.domain.modelo.ProgresoSimulador
import com.example.elpibe.domain.modelo.ProgresoTrivia

fun ProgresoSimuladorEntidad.aDominio(): ProgresoSimulador = ProgresoSimulador(
    escenarioId = escenarioId,
    opcionSeleccionadaId = opcionSeleccionadaId,
    fueDecisionSegura = fueDecisionSegura,
    fechaCompletadoEpochMs = fechaCompletadoEpochMs
)

fun ProgresoTriviaEntidad.aDominio(): ProgresoTrivia = ProgresoTrivia(
    preguntaId = preguntaId,
    opcionSeleccionadaIndice = opcionSeleccionadaIndice,
    esCorrecta = esCorrecta,
    fechaRespondidaEpochMs = fechaRespondidaEpochMs
)
