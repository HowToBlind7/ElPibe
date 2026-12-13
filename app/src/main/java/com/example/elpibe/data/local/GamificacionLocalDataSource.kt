package com.example.elpibe.data.local

import com.example.elpibe.data.local.dao.GamificacionDao
import com.example.elpibe.data.local.entidad.ProgresoSimuladorEntidad
import com.example.elpibe.data.local.entidad.ProgresoTriviaEntidad
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Fuente de datos local para el progreso del Simulador y las Trivias en Room.
 */
class GamificacionLocalDataSource(
    private val gamificacionDao: GamificacionDao
) {
    fun observarProgresoSimulador(): Flow<List<ProgresoSimuladorEntidad>> =
        gamificacionDao.observarProgresoSimulador()

    suspend fun guardarProgresoSimulador(entidad: ProgresoSimuladorEntidad) =
        withContext(Dispatchers.IO) {
            gamificacionDao.guardarProgresoSimulador(entidad)
        }

    suspend fun reiniciarProgresoSimulador() =
        withContext(Dispatchers.IO) {
            gamificacionDao.reiniciarProgresoSimulador()
        }

    fun observarProgresoTrivias(): Flow<List<ProgresoTriviaEntidad>> =
        gamificacionDao.observarProgresoTrivias()

    suspend fun guardarProgresoTrivia(entidad: ProgresoTriviaEntidad) =
        withContext(Dispatchers.IO) {
            gamificacionDao.guardarProgresoTrivia(entidad)
        }

    suspend fun reiniciarProgresoTrivias() =
        withContext(Dispatchers.IO) {
            gamificacionDao.reiniciarProgresoTrivias()
        }
}
