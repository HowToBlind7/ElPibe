package com.example.elpibe.data.dispositivo

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.elpibe.domain.modelo.UbicacionDetectada
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Obtiene la ubicacion aproximada del dispositivo usando LocationManager nativo
 * (sin Google Play Services) y resuelve la localidad con android.location.Geocoder.
 */
class UbicacionDataSource(
    private val contexto: Context
) {
    suspend fun obtenerUbicacionAproximada(): Result<UbicacionDetectada> =
        withContext(Dispatchers.IO) {
            if (!tienePermisoUbicacionAproximada()) {
                return@withContext Result.failure(
                    SecurityException("Permiso de ubicación aproximada no concedido.")
                )
            }

            val locationManager =
                contexto.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                    ?: return@withContext Result.failure(
                        IllegalStateException("Servicio de ubicación no disponible en este dispositivo.")
                    )

            val ubicacion = obtenerMejorUbicacion(locationManager)
                ?: return@withContext Result.failure(
                    IllegalStateException(
                        "No se pudieron obtener coordenadas aproximadas. Usá el buscador manual de localidades."
                    )
                )

            val (nombreLocalidad, provincia) = resolverNombreLocalidad(
                latitud = ubicacion.latitude,
                longitud = ubicacion.longitude
            )

            Result.success(
                UbicacionDetectada(
                    nombreLocalidad = nombreLocalidad,
                    provincia = provincia,
                    latitud = ubicacion.latitude,
                    longitud = ubicacion.longitude
                )
            )
        }

    private fun tienePermisoUbicacionAproximada(): Boolean =
        ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    private suspend fun obtenerMejorUbicacion(locationManager: LocationManager): Location? {
        val proveedoresPriorizados = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )

        val ultimaConocida = proveedoresPriorizados
            .mapNotNull { proveedor ->
                runCatching { locationManager.getLastKnownLocation(proveedor) }.getOrNull()
            }
            .maxByOrNull { it.time }

        if (ultimaConocida != null) {
            return ultimaConocida
        }

        val proveedorActivo = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER
        ).firstOrNull { proveedor ->
            runCatching { locationManager.isProviderEnabled(proveedor) }.getOrDefault(false)
        } ?: return null

        return solicitarUbicacionActual(locationManager, proveedorActivo)
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private suspend fun solicitarUbicacionActual(
        locationManager: LocationManager,
        proveedor: String
    ): Location? = withTimeoutOrNull(TIMEOUT_UBICACION_MS) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            suspendCancellableCoroutine { continuacion ->
                val senalCancelacion = CancellationSignal()
                continuacion.invokeOnCancellation { senalCancelacion.cancel() }
                try {
                    locationManager.getCurrentLocation(
                        proveedor,
                        senalCancelacion,
                        contexto.mainExecutor
                    ) { ubicacion ->
                        if (continuacion.isActive) {
                            continuacion.resume(ubicacion)
                        }
                    }
                } catch (_: Exception) {
                    if (continuacion.isActive) {
                        continuacion.resume(null)
                    }
                }
            }
        } else {
            suspendCancellableCoroutine { continuacion ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (continuacion.isActive) {
                            continuacion.resume(location)
                        }
                    }
                }
                continuacion.invokeOnCancellation {
                    runCatching { locationManager.removeUpdates(listener) }
                }
                try {
                    locationManager.requestSingleUpdate(
                        proveedor,
                        listener,
                        Looper.getMainLooper()
                    )
                } catch (_: Exception) {
                    if (continuacion.isActive) {
                        continuacion.resume(null)
                    }
                }
            }
        }
    }

    private suspend fun resolverNombreLocalidad(
        latitud: Double,
        longitud: Double
    ): Pair<String, String> {
        if (!Geocoder.isPresent()) {
            return NOMBRE_RESPALDO to ""
        }

        val geocoder = Geocoder(contexto, Locale.forLanguageTag("es-AR"))
        val direccion = obtenerPrimeraDireccion(geocoder, latitud, longitud)
        val localidad = direccion?.locality
            ?: direccion?.subAdminArea
            ?: direccion?.adminArea

        return if (localidad.isNullOrBlank()) {
            NOMBRE_RESPALDO to ""
        } else {
            localidad.trim() to direccion?.adminArea.orEmpty().trim()
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun obtenerPrimeraDireccion(
        geocoder: Geocoder,
        latitud: Double,
        longitud: Double
    ): Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        withTimeoutOrNull(TIMEOUT_GEOCODER_MS) {
            suspendCancellableCoroutine { continuacion ->
                try {
                    geocoder.getFromLocation(
                        latitud,
                        longitud,
                        1,
                        object : Geocoder.GeocodeListener {
                            override fun onGeocode(addresses: MutableList<Address>) {
                                if (continuacion.isActive) {
                                    continuacion.resume(addresses.firstOrNull())
                                }
                            }

                            override fun onError(errorMessage: String?) {
                                if (continuacion.isActive) {
                                    continuacion.resume(null)
                                }
                            }
                        }
                    )
                } catch (_: Exception) {
                    if (continuacion.isActive) {
                        continuacion.resume(null)
                    }
                }
            }
        }
    } else {
        runCatching {
            geocoder.getFromLocation(latitud, longitud, 1)?.firstOrNull()
        }.getOrNull()
    }

    companion object {
        const val NOMBRE_RESPALDO = "Mi ubicación"
        private const val TIMEOUT_UBICACION_MS = 8_000L
        private const val TIMEOUT_GEOCODER_MS = 4_000L
    }
}
