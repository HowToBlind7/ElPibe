package com.example.elpibe.data.remote.dto

/**
 * DTOs de Open-Meteo Geocoding API.
 * Usan los nombres exactos en ingles del JSON sin @SerializedName.
 */
data class RespuestaGeocodingDto(
    val results: List<ResultadoGeocodingDto>? = null
)

data class ResultadoGeocodingDto(
    val id: Long? = null,
    val name: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val country: String? = null,
    val country_code: String? = null,
    val admin1: String? = null
)
