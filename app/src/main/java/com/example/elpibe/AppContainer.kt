package com.example.elpibe

import android.content.Context
import com.example.elpibe.data.dispositivo.UbicacionDataSource
import com.example.elpibe.data.local.BaseDeDatosElPibe
import com.example.elpibe.data.local.ClimaLocalDataSource
import com.example.elpibe.data.local.GamificacionLocalDataSource
import com.example.elpibe.data.local.PerfilLocalDataSource
import com.example.elpibe.data.local.ProveedorContenidoAprender
import com.example.elpibe.data.remote.ClimaRemoteDataSource
import com.example.elpibe.data.remote.api.OpenMeteoForecastApi
import com.example.elpibe.data.remote.api.OpenMeteoGeocodingApi
import com.example.elpibe.data.remote.api.OpenMeteoHistoricoApi
import com.example.elpibe.data.repositorio.ClimaRepositorioImpl
import com.example.elpibe.data.repositorio.GamificacionRepositorioImpl
import com.example.elpibe.data.repositorio.PerfilHogarRepositorioImpl
import com.example.elpibe.domain.casodeuso.CalcularNivelAlertaCasoDeUso
import com.example.elpibe.domain.casodeuso.EvaluarAnomaliaLluviaCasoDeUso
import com.example.elpibe.domain.casodeuso.GenerarRecomendacionContextualCasoDeUso
import com.example.elpibe.domain.repositorio.ClimaRepositorio
import com.example.elpibe.domain.repositorio.GamificacionRepositorio
import com.example.elpibe.domain.repositorio.PerfilHogarRepositorio
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Contenedor manual de dependencias de El Pibe.
 *
 * Respeta el orden de construccion obligatorio:
 * Room -> DataSources -> Repository -> Casos de Uso -> ViewModel (via viewModelFactory).
 */
class AppContainer(
    contexto: Context
) {
    val contextoAplicacion: Context = contexto.applicationContext

    // 1. Base de datos local (Room)
    private val baseDeDatos: BaseDeDatosElPibe by lazy {
        BaseDeDatosElPibe.obtenerInstancia(contextoAplicacion)
    }

    // 2. Data Sources (Local, Remoto Retrofit/Gson y Ubicacion nativa)
    private val perfilLocalDataSource: PerfilLocalDataSource by lazy {
        PerfilLocalDataSource(baseDeDatos.perfilHogarDao())
    }

    private val climaLocalDataSource: ClimaLocalDataSource by lazy {
        ClimaLocalDataSource(baseDeDatos.cacheClimaDao())
    }

    private val gamificacionLocalDataSource: GamificacionLocalDataSource by lazy {
        GamificacionLocalDataSource(baseDeDatos.gamificacionDao())
    }

    private val proveedorContenidoAprender: ProveedorContenidoAprender by lazy {
        ProveedorContenidoAprender()
    }

    private val openMeteoForecastApi: OpenMeteoForecastApi by lazy {
        crearRetrofit(OpenMeteoForecastApi.URL_BASE).create(OpenMeteoForecastApi::class.java)
    }

    private val openMeteoHistoricoApi: OpenMeteoHistoricoApi by lazy {
        crearRetrofit(OpenMeteoHistoricoApi.URL_BASE).create(OpenMeteoHistoricoApi::class.java)
    }

    private val openMeteoGeocodingApi: OpenMeteoGeocodingApi by lazy {
        crearRetrofit(OpenMeteoGeocodingApi.URL_BASE).create(OpenMeteoGeocodingApi::class.java)
    }

    private val climaRemoteDataSource: ClimaRemoteDataSource by lazy {
        ClimaRemoteDataSource(
            forecastApi = openMeteoForecastApi,
            historicoApi = openMeteoHistoricoApi,
            geocodingApi = openMeteoGeocodingApi
        )
    }

    private val ubicacionDataSource: UbicacionDataSource by lazy {
        UbicacionDataSource(contextoAplicacion)
    }

    // 3. Repositorios (expuestos por su interfaz de domain/)
    val perfilHogarRepositorio: PerfilHogarRepositorio by lazy {
        PerfilHogarRepositorioImpl(
            localDataSource = perfilLocalDataSource,
            climaRemoteDataSource = climaRemoteDataSource,
            ubicacionDataSource = ubicacionDataSource
        )
    }

    val climaRepositorio: ClimaRepositorio by lazy {
        ClimaRepositorioImpl(
            localDataSource = climaLocalDataSource,
            remoteDataSource = climaRemoteDataSource,
            calcularNivelAlerta = calcularNivelAlertaCasoDeUso
        )
    }

    val gamificacionRepositorio: GamificacionRepositorio by lazy {
        GamificacionRepositorioImpl(
            localDataSource = gamificacionLocalDataSource,
            proveedorContenido = proveedorContenidoAprender
        )
    }

    // 4. Casos de Uso con logica de negocio pura (domain/)
    val calcularNivelAlertaCasoDeUso: CalcularNivelAlertaCasoDeUso by lazy {
        CalcularNivelAlertaCasoDeUso()
    }

    val evaluarAnomaliaLluviaCasoDeUso: EvaluarAnomaliaLluviaCasoDeUso by lazy {
        EvaluarAnomaliaLluviaCasoDeUso()
    }

    val generarRecomendacionContextualCasoDeUso: GenerarRecomendacionContextualCasoDeUso by lazy {
        GenerarRecomendacionContextualCasoDeUso()
    }

    private fun crearRetrofit(urlBase: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(urlBase)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
}
