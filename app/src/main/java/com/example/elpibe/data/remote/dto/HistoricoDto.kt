package com.example.elpibe.data.remote.dto

/**
 * DTOs de Open-Meteo Historical Weather API (Archive).
 * Usan los nombres exactos en ingles del JSON sin @SerializedName.
 */
data class RespuestaHistoricoDto(
    val daily: HistoricoDiarioDto? = null
)

data class HistoricoDiarioDto(
    val time: List<String>? = null,
    val precipitation_sum: List<Double?>? = null
)
