package com.example.elpibe.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.elpibe.data.local.dao.CacheClimaDao
import com.example.elpibe.data.local.dao.GamificacionDao
import com.example.elpibe.data.local.dao.PerfilHogarDao
import com.example.elpibe.data.local.entidad.CacheClimaEntidad
import com.example.elpibe.data.local.entidad.PerfilHogarEntidad
import com.example.elpibe.data.local.entidad.ProgresoSimuladorEntidad
import com.example.elpibe.data.local.entidad.ProgresoTriviaEntidad

/**
 * Base de datos local Room (SSOT) de la aplicacion El Pibe.
 */
@Database(
    entities = [
        PerfilHogarEntidad::class,
        CacheClimaEntidad::class,
        ProgresoSimuladorEntidad::class,
        ProgresoTriviaEntidad::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BaseDeDatosElPibe : RoomDatabase() {

    abstract fun perfilHogarDao(): PerfilHogarDao
    abstract fun cacheClimaDao(): CacheClimaDao
    abstract fun gamificacionDao(): GamificacionDao

    companion object {
        private const val NOMBRE_BASE_DE_DATOS = "el_pibe_db"

        @Volatile
        private var instancia: BaseDeDatosElPibe? = null

        fun obtenerInstancia(contexto: Context): BaseDeDatosElPibe =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    contexto.applicationContext,
                    BaseDeDatosElPibe::class.java,
                    NOMBRE_BASE_DE_DATOS
                ).build().also { baseCreada ->
                    instancia = baseCreada
                }
            }
    }
}
