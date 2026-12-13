package com.example.elpibe.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.elpibe.data.local.entidad.PerfilHogarEntidad
import kotlinx.coroutines.flow.Flow

@Dao
interface PerfilHogarDao {

    @Query("SELECT * FROM perfil_hogar WHERE id = 1 LIMIT 1")
    fun observarPerfil(): Flow<PerfilHogarEntidad?>

    @Query("SELECT * FROM perfil_hogar WHERE id = 1 LIMIT 1")
    suspend fun obtenerPerfilActual(): PerfilHogarEntidad?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarPerfil(entidad: PerfilHogarEntidad)
}
