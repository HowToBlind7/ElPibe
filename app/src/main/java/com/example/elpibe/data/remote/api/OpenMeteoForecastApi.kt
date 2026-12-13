package com.example.elpibe.data.remote.api

import com.example.elpibe.data.remote.dto.RespuestaForecastDto
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoForecastApi {

    @GET("v1/forecast")
    suspend fun obtenerPronosticoHoy(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") actual: String = "precipitation,wind_gusts_10m,temperature_2m,weather_code",
        @Query("hourly") horario: String = "precipitation,wind_gusts_10m",
        @Query("daily") diario: String = "precipitation_sum,wind_gusts_10m_max",
        @Query("forecast_days") diasPronostico: Int = 1,
        @Query("timezone") zonaHoraria: String = "auto"
    ): RespuestaForecastDto

    companion object {
        const val URL_BASE = "https://api.open-meteo.com/"
    }
}
