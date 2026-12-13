package com.example.elpibe.data.remote

import com.example.elpibe.data.remote.api.OpenMeteoForecastApi
import com.example.elpibe.data.remote.api.OpenMeteoGeocodingApi
import com.example.elpibe.data.remote.api.OpenMeteoHistoricoApi
import com.example.elpibe.data.remote.dto.RespuestaForecastDto
import com.example.elpibe.data.remote.dto.ResultadoGeocodingDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.round

/**
 * Fuente de datos remota para las 3 APIs publicas de Open-Meteo.
 */
class ClimaRemoteDataSource(
    private val forecastApi: OpenMeteoForecastApi,
    private val historicoApi: OpenMeteoHistoricoApi,
    private val geocodingApi: OpenMeteoGeocodingApi
) {
    suspend fun obtenerPronosticoHoy(
        latitud: Double,
        longitud: Double
    ): RespuestaForecastDto = withContext(Dispatchers.IO) {
        forecastApi.obtenerPronosticoHoy(
            latitud = latitud,
            longitud = longitud
        )
    }

    /**
     * Consulta la ventana historica de 10 anios completos y calcula el promedio diario
     * de lluvia en mm para el mes calendario indicado, redondeado a 1 decimal.
     */
    suspend fun obtenerPromedioDiaTipico(
        latitud: Double,
        longitud: Double,
        anioActual: Int,
        mesActual: Int
    ): Double = withContext(Dispatchers.IO) {
        val fechaInicio = "${anioActual - ANIOS_VENTANA_HISTORICA}-01-01"
        val fechaFin = "${anioActual - 1}-12-31"
        val respuesta = historicoApi.obtenerHistoricoDiario(
            latitud = latitud,
            longitud = longitud,
            fechaInicio = fechaInicio,
            fechaFin = fechaFin
        )

        val fechas = respuesta.daily?.time.orEmpty()
        val precipitaciones = respuesta.daily?.precipitation_sum.orEmpty()
        val patronMes = String.format(Locale.US, "-%02d-", mesActual)

        val valoresMes = buildList {
            val total = minOf(fechas.size, precipitaciones.size)
            for (indice in 0 until total) {
                val fecha = fechas[indice]
                val lluvia = precipitaciones[indice]
                if (fecha.contains(patronMes) && lluvia != null) {
                    add(lluvia)
                }
            }
        }

        if (valoresMes.isEmpty()) {
            0.0
        } else {
            val promedio = valoresMes.average()
            round(promedio * 10.0) / 10.0
        }
    }

    /**
     * Busca localidades en Open-Meteo Geocoding y prioriza Argentina / Buenos Aires.
     */
    suspend fun buscarLocalidades(consulta: String): List<ResultadoGeocodingDto> =
        withContext(Dispatchers.IO) {
            val textoLimpio = consulta.trim()
            if (textoLimpio.length < LONGITUD_MINIMA_BUSQUEDA) {
                return@withContext emptyList()
            }

            val resultados = geocodingApi.buscarLocalidades(nombre = textoLimpio).results.orEmpty()
            resultados.sortedWith(
                compareBy<ResultadoGeocodingDto>(
                    { !it.country_code.equals(CODIGO_PAIS_ARGENTINA, ignoreCase = true) },
                    { !(it.admin1?.contains(PROVINCIA_BUENOS_AIRES, ignoreCase = true) == true) }
                )
            )
        }

    companion object {
        private const val ANIOS_VENTANA_HISTORICA = 10
        private const val LONGITUD_MINIMA_BUSQUEDA = 2
        private const val CODIGO_PAIS_ARGENTINA = "AR"
        private const val PROVINCIA_BUENOS_AIRES = "Buenos Aires"
    }
}
