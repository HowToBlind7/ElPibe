package com.example.elpibe.data.local

import com.example.elpibe.data.local.dao.PerfilHogarDao
import com.example.elpibe.data.local.entidad.PerfilHogarEntidad
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Fuente de datos local para la configuracion del hogar en Room.
 */
class PerfilLocalDataSource(
    private val perfilHogarDao: PerfilHogarDao
) {
    fun observarPerfil(): Flow<PerfilHogarEntidad?> =
        perfilHogarDao.observarPerfil()

    suspend fun obtenerPerfilActual(): PerfilHogarEntidad? =
        withContext(Dispatchers.IO) {
            perfilHogarDao.obtenerPerfilActual()
        }

    suspend fun guardarPerfil(entidad: PerfilHogarEntidad) =
        withContext(Dispatchers.IO) {
            perfilHogarDao.guardarPerfil(entidad)
        }
}
