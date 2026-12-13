package com.example.elpibe.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.elpibe.data.local.entidad.ProgresoSimuladorEntidad
import com.example.elpibe.data.local.entidad.ProgresoTriviaEntidad
import kotlinx.coroutines.flow.Flow

@Dao
interface GamificacionDao {

    @Query("SELECT * FROM progreso_simulador")
    fun observarProgresoSimulador(): Flow<List<ProgresoSimuladorEntidad>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarProgresoSimulador(entidad: ProgresoSimuladorEntidad)

    @Query("DELETE FROM progreso_simulador")
    suspend fun reiniciarProgresoSimulador()

    @Query("SELECT * FROM progreso_trivia")
    fun observarProgresoTrivias(): Flow<List<ProgresoTriviaEntidad>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarProgresoTrivia(entidad: ProgresoTriviaEntidad)

    @Query("DELETE FROM progreso_trivia")
    suspend fun reiniciarProgresoTrivias()
}
