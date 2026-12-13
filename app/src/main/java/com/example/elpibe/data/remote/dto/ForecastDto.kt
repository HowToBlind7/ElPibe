package com.example.elpibe.data.remote.dto

/**
 * DTOs de Open-Meteo Weather Forecast API.
 * Usan los nombres exactos en ingles del JSON sin @SerializedName.
 */
data class RespuestaForecastDto(
    val current: ClimaActualDto? = null,
    val hourly: ClimaHorarioDto? = null,
    val daily: ClimaDiarioDto? = null
)

data class ClimaActualDto(
    val precipitation: Double? = null,
    val wind_gusts_10m: Double? = null,
    val temperature_2m: Double? = null,
    val weather_code: Int? = null
)

data class ClimaHorarioDto(
    val time: List<String>? = null,
    val precipitation: List<Double?>? = null,
    val wind_gusts_10m: List<Double?>? = null
)

data class ClimaDiarioDto(
    val time: List<String>? = null,
    val precipitation_sum: List<Double?>? = null,
    val wind_gusts_10m_max: List<Double?>? = null
)
