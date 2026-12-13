package com.example.elpibe.data.remote.api

import com.example.elpibe.data.remote.dto.RespuestaHistoricoDto
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoHistoricoApi {

    @GET("v1/archive")
    suspend fun obtenerHistoricoDiario(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("start_date") fechaInicio: String,
        @Query("end_date") fechaFin: String,
        @Query("daily") diario: String = "precipitation_sum",
        @Query("timezone") zonaHoraria: String = "auto"
    ): RespuestaHistoricoDto

    companion object {
        const val URL_BASE = "https://archive-api.open-meteo.com/"
    }
}
