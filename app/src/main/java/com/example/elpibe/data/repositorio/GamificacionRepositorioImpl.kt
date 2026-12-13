package com.example.elpibe.data.repositorio

import com.example.elpibe.data.local.GamificacionLocalDataSource
import com.example.elpibe.data.local.ProveedorContenidoAprender
import com.example.elpibe.data.local.entidad.ProgresoSimuladorEntidad
import com.example.elpibe.data.local.entidad.ProgresoTriviaEntidad
import com.example.elpibe.data.mapper.aDominio
import com.example.elpibe.domain.modelo.EscenarioSimulador
import com.example.elpibe.domain.modelo.InfografiaElNino
import com.example.elpibe.domain.modelo.PreguntaTrivia
import com.example.elpibe.domain.modelo.ProgresoSimulador
import com.example.elpibe.domain.modelo.ProgresoTrivia
import com.example.elpibe.domain.repositorio.GamificacionRepositorio
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementacion offline de GamificacionRepositorio combinando contenido estatico y Room.
 */
class GamificacionRepositorioImpl(
    private val localDataSource: GamificacionLocalDataSource,
    private val proveedorContenido: ProveedorContenidoAprender
) : GamificacionRepositorio {

    override fun obtenerInfografias(): List<InfografiaElNino> =
        proveedorContenido.obtenerInfografias()

    override fun obtenerEscenariosSimulador(): List<EscenarioSimulador> =
        proveedorContenido.obtenerEscenariosSimulador()

    override fun obtenerPreguntasTrivia(): List<PreguntaTrivia> =
        proveedorContenido.obtenerPreguntasTrivia()

    override fun observarProgresoSimulador(): Flow<List<ProgresoSimulador>> =
        localDataSource.observarProgresoSimulador().map { lista ->
            lista.map { it.aDominio() }
        }

    override suspend fun guardarProgresoSimulador(
        escenarioId: String,
        opcionSeleccionadaId: String,
        fueDecisionSegura: Boolean
    ): Result<Unit> = try {
        localDataSource.guardarProgresoSimulador(
            ProgresoSimuladorEntidad(
                escenarioId = escenarioId,
                opcionSeleccionadaId = opcionSeleccionadaId,
                fueDecisionSegura = fueDecisionSegura,
                fechaCompletadoEpochMs = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }

    override suspend fun reiniciarProgresoSimulador(): Result<Unit> = try {
        localDataSource.reiniciarProgresoSimulador()
        Result.success(Unit)
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }

    override fun observarProgresoTrivias(): Flow<List<ProgresoTrivia>> =
        localDataSource.observarProgresoTrivias().map { lista ->
            lista.map { it.aDominio() }
        }

    override suspend fun guardarProgresoTrivia(
        preguntaId: String,
        opcionSeleccionadaIndice: Int,
        esCorrecta: Boolean
    ): Result<Unit> = try {
        localDataSource.guardarProgresoTrivia(
            ProgresoTriviaEntidad(
                preguntaId = preguntaId,
                opcionSeleccionadaIndice = opcionSeleccionadaIndice,
                esCorrecta = esCorrecta,
                fechaRespondidaEpochMs = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }

    override suspend fun reiniciarProgresoTrivias(): Result<Unit> = try {
        localDataSource.reiniciarProgresoTrivias()
        Result.success(Unit)
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }
}
