package com.example.elpibe.data.repositorio

import com.example.elpibe.data.local.ClimaLocalDataSource
import com.example.elpibe.data.local.entidad.CacheClimaEntidad
import com.example.elpibe.data.mapper.aDominio
import com.example.elpibe.data.mapper.aMetricasPronostico
import com.example.elpibe.data.remote.ClimaRemoteDataSource
import com.example.elpibe.domain.casodeuso.CalcularNivelAlertaCasoDeUso
import com.example.elpibe.domain.modelo.DatosClima
import com.example.elpibe.domain.modelo.NivelAlerta
import com.example.elpibe.domain.repositorio.ClimaRepositorio
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Implementacion de ClimaRepositorio con Room como SSOT y optimizacion de consulta historica.
 */
class ClimaRepositorioImpl(
    private val localDataSource: ClimaLocalDataSource,
    private val remoteDataSource: ClimaRemoteDataSource,
    private val calcularNivelAlerta: CalcularNivelAlertaCasoDeUso
) : ClimaRepositorio {

    override fun observarDatosClima(): Flow<DatosClima?> =
        localDataSource.observarCacheClima().map { entidad -> entidad?.aDominio() }

    override suspend fun actualizarClima(
        nombreLocalidad: String,
        latitud: Double,
        longitud: Double
    ): Result<DatosClima> = try {
        val fechaActual = LocalDate.now()
        val anioActual = fechaActual.year
        val mesActual = fechaActual.monthValue
        val cachePrevia = localDataSource.obtenerCacheActual()

        // 1. Consultar pronostico del dia (si falla, no se borra ni pisa la cache en Room)
        val respuestaPronostico = remoteDataSource.obtenerPronosticoHoy(
            latitud = latitud,
            longitud = longitud
        )
        val metricas = respuestaPronostico.aMetricasPronostico()

        // 2. Reutilizar promedio historico si no cambio la localidad ni el mes calendario
        val mismaLocalidad = cachePrevia != null &&
            cachePrevia.nombreLocalidad.equals(nombreLocalidad, ignoreCase = true)
        val tieneHistoricoVigente = mismaLocalidad &&
            cachePrevia.mesHistoricoCalculado == mesActual &&
            cachePrevia.mesHistoricoCalculado in 1..12

        val (diaTipicoMm, mesHistoricoGuardado) = if (tieneHistoricoVigente) {
            cachePrevia.diaTipicoMm to cachePrevia.mesHistoricoCalculado
        } else {
            obtenerHistoricoConRespaldo(
                latitud = latitud,
                longitud = longitud,
                anioActual = anioActual,
                mesActual = mesActual,
                mismaLocalidad = mismaLocalidad,
                cachePrevia = cachePrevia
            )
        }

        // 3. Calcular semaforo en dominio y conservar estado manual solo para la misma localidad
        val nivelCalculado = calcularNivelAlerta(
            lluviaAcumulada24hMm = metricas.lluviaHoyMm,
            intensidadMaximaHorariaMmH = metricas.intensidadMaximaHorariaMmH,
            rafagasVientoKmH = metricas.rafagasVientoKmH
        )
        val nivelManualConservado = if (mismaLocalidad) cachePrevia?.nivelAlertaManual else null

        val nuevaEntidad = CacheClimaEntidad(
            id = CacheClimaEntidad.ID_UNICO,
            nombreLocalidad = nombreLocalidad,
            lluviaHoyMm = metricas.lluviaHoyMm,
            diaTipicoMm = diaTipicoMm,
            mesHistoricoCalculado = mesHistoricoGuardado,
            intensidadMaximaHorariaMmH = metricas.intensidadMaximaHorariaMmH,
            rafagasVientoKmH = metricas.rafagasVientoKmH,
            temperaturaActualC = metricas.temperaturaActualC,
            nivelAlertaCalculado = nivelCalculado.name,
            nivelAlertaManual = nivelManualConservado,
            fechaActualizacionEpochMs = System.currentTimeMillis()
        )

        localDataSource.guardarCacheClima(nuevaEntidad)
        Result.success(nuevaEntidad.aDominio())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }

    override suspend fun establecerNivelAlertaManual(nivelManual: NivelAlerta?): Result<Unit> =
        try {
            localDataSource.actualizarNivelManual(nivelManual?.name)
            Result.success(Unit)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Result.failure(error)
        }

    private suspend fun obtenerHistoricoConRespaldo(
        latitud: Double,
        longitud: Double,
        anioActual: Int,
        mesActual: Int,
        mismaLocalidad: Boolean,
        cachePrevia: CacheClimaEntidad?
    ): Pair<Double, Int> = try {
        val promedio = remoteDataSource.obtenerPromedioDiaTipico(
            latitud = latitud,
            longitud = longitud,
            anioActual = anioActual,
            mesActual = mesActual
        )
        promedio to mesActual
    } catch (error: CancellationException) {
        throw error
    } catch (_: Exception) {
        // Si solo falla Historical API, se actualiza el pronostico conservando el historico previo si corresponde
        if (mismaLocalidad && cachePrevia != null) {
            cachePrevia.diaTipicoMm to cachePrevia.mesHistoricoCalculado
        } else {
            0.0 to 0
        }
    }
}
