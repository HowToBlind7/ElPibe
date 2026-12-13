package com.example.elpibe.data.repositorio

import com.example.elpibe.data.dispositivo.UbicacionDataSource
import com.example.elpibe.data.local.PerfilLocalDataSource
import com.example.elpibe.data.mapper.aDominio
import com.example.elpibe.data.mapper.aEntidad
import com.example.elpibe.data.remote.ClimaRemoteDataSource
import com.example.elpibe.domain.modelo.LocalidadSugerida
import com.example.elpibe.domain.modelo.PerfilHogar
import com.example.elpibe.domain.modelo.UbicacionDetectada
import com.example.elpibe.domain.repositorio.PerfilHogarRepositorio
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementacion concreta de PerfilHogarRepositorio coordinando Room, Geocoding y GPS nativo.
 */
class PerfilHogarRepositorioImpl(
    private val localDataSource: PerfilLocalDataSource,
    private val climaRemoteDataSource: ClimaRemoteDataSource,
    private val ubicacionDataSource: UbicacionDataSource
) : PerfilHogarRepositorio {

    override fun observarPerfil(): Flow<PerfilHogar?> =
        localDataSource.observarPerfil().map { entidad -> entidad?.aDominio() }

    override suspend fun obtenerPerfilActual(): PerfilHogar? =
        localDataSource.obtenerPerfilActual()?.aDominio()

    override suspend fun guardarPerfil(perfil: PerfilHogar): Result<Unit> =
        try {
            localDataSource.guardarPerfil(perfil.aEntidad())
            Result.success(Unit)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Result.failure(error)
        }

    override suspend fun buscarLocalidades(consulta: String): Result<List<LocalidadSugerida>> =
        try {
            val sugerencias = climaRemoteDataSource
                .buscarLocalidades(consulta)
                .mapNotNull { it.aDominio() }
            Result.success(sugerencias)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Result.failure(error)
        }

    override suspend fun obtenerUbicacionAproximada(): Result<UbicacionDetectada> =
        try {
            ubicacionDataSource.obtenerUbicacionAproximada()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Result.failure(error)
        }
}
