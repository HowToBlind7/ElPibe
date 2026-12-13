package com.example.elpibe.domain.modelo

/**
 * Tarjeta educativa del carrusel de infografias sobre El Nino.
 */
data class InfografiaElNino(
    val id: String,
    val orden: Int,
    val titulo: String,
    val subtitulo: String,
    val descripcion: String,
    val datoClave: String
)

/**
 * Entorno fisico en el que transcurre un escenario del simulador.
 */
enum class ContextoSimulador {
    HOGAR,
    VIA_PUBLICA,
    VEHICULO
}

/**
 * Opcion elegible dentro de una carta del simulador de decisiones.
 */
data class OpcionSimulador(
    val id: String,
    val texto: String,
    val esSegura: Boolean,
    val devolucion: String
)

/**
 * Carta interactiva del simulador "¿Que harias si...?".
 */
data class EscenarioSimulador(
    val id: String,
    val contexto: ContextoSimulador,
    val situacion: String,
    val opciones: List<OpcionSimulador>
)

/**
 * Pregunta corta de la subseccion Trivias "Cazadores de Mitos".
 */
data class PreguntaTrivia(
    val id: String,
    val enunciado: String,
    val opciones: List<String>,
    val indiceRespuestaCorrecta: Int,
    val explicacionInmediata: String
)

/**
 * Progreso persistido de un escenario resuelto en el simulador.
 */
data class ProgresoSimulador(
    val escenarioId: String,
    val opcionSeleccionadaId: String,
    val fueDecisionSegura: Boolean,
    val fechaCompletadoEpochMs: Long
)

/**
 * Progreso persistido de una pregunta respondida en las trivias.
 */
data class ProgresoTrivia(
    val preguntaId: String,
    val opcionSeleccionadaIndice: Int,
    val esCorrecta: Boolean,
    val fechaRespondidaEpochMs: Long
)
