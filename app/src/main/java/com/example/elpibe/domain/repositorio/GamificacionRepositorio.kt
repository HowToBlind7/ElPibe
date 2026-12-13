package com.example.elpibe.domain.repositorio

import com.example.elpibe.domain.modelo.EscenarioSimulador
import com.example.elpibe.domain.modelo.InfografiaElNino
import com.example.elpibe.domain.modelo.PreguntaTrivia
import com.example.elpibe.domain.modelo.ProgresoSimulador
import com.example.elpibe.domain.modelo.ProgresoTrivia
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de contenido educativo offline y persistencia de progreso de gamificacion.
 */
interface GamificacionRepositorio {
    fun obtenerInfografias(): List<InfografiaElNino>
    fun obtenerEscenariosSimulador(): List<EscenarioSimulador>
    fun obtenerPreguntasTrivia(): List<PreguntaTrivia>

    fun observarProgresoSimulador(): Flow<List<ProgresoSimulador>>
    suspend fun guardarProgresoSimulador(
        escenarioId: String,
        opcionSeleccionadaId: String,
        fueDecisionSegura: Boolean
    ): Result<Unit>
    suspend fun reiniciarProgresoSimulador(): Result<Unit>

    fun observarProgresoTrivias(): Flow<List<ProgresoTrivia>>
    suspend fun guardarProgresoTrivia(
        preguntaId: String,
        opcionSeleccionadaIndice: Int,
        esCorrecta: Boolean
    ): Result<Unit>
    suspend fun reiniciarProgresoTrivias(): Result<Unit>
}
