package com.example.elpibe.domain.repositorio

import com.example.elpibe.domain.modelo.LocalidadSugerida
import com.example.elpibe.domain.modelo.PerfilHogar
import com.example.elpibe.domain.modelo.UbicacionDetectada
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acceso a la configuracion local del hogar y busqueda/deteccion de localidad.
 */
interface PerfilHogarRepositorio {
    fun observarPerfil(): Flow<PerfilHogar?>
    suspend fun obtenerPerfilActual(): PerfilHogar?
    suspend fun guardarPerfil(perfil: PerfilHogar): Result<Unit>
    suspend fun buscarLocalidades(consulta: String): Result<List<LocalidadSugerida>>
    suspend fun obtenerUbicacionAproximada(): Result<UbicacionDetectada>
}
