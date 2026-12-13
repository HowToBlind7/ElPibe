package com.example.elpibe.data.local

import com.example.elpibe.data.local.dao.CacheClimaDao
import com.example.elpibe.data.local.entidad.CacheClimaEntidad
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Fuente de datos local para la cache climatica y estado manual del semaforo en Room.
 */
class ClimaLocalDataSource(
    private val cacheClimaDao: CacheClimaDao
) {
    fun observarCacheClima(): Flow<CacheClimaEntidad?> =
        cacheClimaDao.observarCacheClima()

    suspend fun obtenerCacheActual(): CacheClimaEntidad? =
        withContext(Dispatchers.IO) {
            cacheClimaDao.obtenerCacheActual()
        }

    suspend fun guardarCacheClima(entidad: CacheClimaEntidad) =
        withContext(Dispatchers.IO) {
            cacheClimaDao.guardarCacheClima(entidad)
        }

    suspend fun actualizarNivelManual(nivelManual: String?) =
        withContext(Dispatchers.IO) {
            cacheClimaDao.actualizarNivelManual(nivelManual)
        }
}
