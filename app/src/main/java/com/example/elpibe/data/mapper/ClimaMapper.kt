package com.example.elpibe.data.mapper

import com.example.elpibe.data.local.entidad.CacheClimaEntidad
import com.example.elpibe.data.remote.dto.RespuestaForecastDto
import com.example.elpibe.domain.modelo.DatosClima
import com.example.elpibe.domain.modelo.NivelAlerta

/**
 * Metricas diarias extraidas del DTO de Open-Meteo Forecast API.
 */
data class MetricasPronosticoExtraidas(
    val lluviaHoyMm: Double,
    val intensidadMaximaHorariaMmH: Double,
    val rafagasVientoKmH: Double,
    val temperaturaActualC: Double
)

fun RespuestaForecastDto.aMetricasPronostico(): MetricasPronosticoExtraidas {
    val lluviaHoy = daily?.precipitation_sum?.firstOrNull() ?: 0.0
    val intensidadMaxima = hourly?.precipitation
        ?.filterNotNull()
        ?.maxOrNull()
        ?: current?.precipitation
        ?: 0.0
    val rafagasDiarias = daily?.wind_gusts_10m_max?.firstOrNull() ?: 0.0
    val rafagasActuales = current?.wind_gusts_10m ?: 0.0
    val rafagasMaximas = maxOf(rafagasDiarias, rafagasActuales)
    val temperaturaActual = current?.temperature_2m ?: 0.0

    return MetricasPronosticoExtraidas(
        lluviaHoyMm = lluviaHoy,
        intensidadMaximaHorariaMmH = intensidadMaxima,
        rafagasVientoKmH = rafagasMaximas,
        temperaturaActualC = temperaturaActual
    )
}

fun CacheClimaEntidad.aDominio(): DatosClima = DatosClima(
    nombreLocalidad = nombreLocalidad,
    lluviaHoyMm = lluviaHoyMm,
    diaTipicoMm = diaTipicoMm,
    mesHistoricoCalculado = mesHistoricoCalculado,
    intensidadMaximaHorariaMmH = intensidadMaximaHorariaMmH,
    rafagasVientoKmH = rafagasVientoKmH,
    temperaturaActualC = temperaturaActualC,
    nivelAlertaCalculado = parsearNivelAlerta(nivelAlertaCalculado),
    nivelAlertaManual = nivelAlertaManual?.let(::parsearNivelAlertaOpcional),
    fechaActualizacionEpochMs = fechaActualizacionEpochMs
)

private fun parsearNivelAlerta(valor: String): NivelAlerta =
    parsearNivelAlertaOpcional(valor) ?: NivelAlerta.BAJO

private fun parsearNivelAlertaOpcional(valor: String): NivelAlerta? =
    NivelAlerta.entries.firstOrNull { it.name == valor }
