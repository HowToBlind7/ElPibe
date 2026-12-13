package com.example.elpibe.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.elpibe.data.local.entidad.CacheClimaEntidad
import kotlinx.coroutines.flow.Flow

@Dao
interface CacheClimaDao {

    @Query("SELECT * FROM cache_clima WHERE id = 1 LIMIT 1")
    fun observarCacheClima(): Flow<CacheClimaEntidad?>

    @Query("SELECT * FROM cache_clima WHERE id = 1 LIMIT 1")
    suspend fun obtenerCacheActual(): CacheClimaEntidad?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarCacheClima(entidad: CacheClimaEntidad)

    @Query("UPDATE cache_clima SET nivelAlertaManual = :nivelManual WHERE id = 1")
    suspend fun actualizarNivelManual(nivelManual: String?)
}
