package com.example.elpibe.data.remote.api

import com.example.elpibe.data.remote.dto.RespuestaGeocodingDto
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoGeocodingApi {

    @GET("v1/search")
    suspend fun buscarLocalidades(
        @Query("name") nombre: String,
        @Query("count") cantidad: Int = 10,
        @Query("language") idioma: String = "es",
        @Query("format") formato: String = "json"
    ): RespuestaGeocodingDto

    companion object {
        const val URL_BASE = "https://geocoding-api.open-meteo.com/"
    }
}
