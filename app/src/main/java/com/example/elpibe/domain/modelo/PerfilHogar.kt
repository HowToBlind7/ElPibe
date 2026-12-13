package com.example.elpibe.domain.modelo

/**
 * Caracteristica edilicia principal de la vivienda del hogar.
 */
enum class TipoVivienda {
    PLANTA_BAJA,
    PISO_ALTO
}

/**
 * Configuracion local del hogar y vulnerabilidades opcionales.
 */
data class PerfilHogar(
    val onboardingCompletado: Boolean = false,
    val nombreLocalidad: String = "",
    val provincia: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val usaUbicacionGps: Boolean = false,
    val tipoVivienda: TipoVivienda = TipoVivienda.PLANTA_BAJA,
    val cercaDeArroyo: Boolean = false,
    val cantidadAdultos: Int = 0,
    val cantidadNinos: Int = 0,
    val cantidadMovilidadReducida: Int = 0,
    val cantidadMascotas: Int = 0,
    val hayElectrodependientes: Boolean = false,
    val medicamentosCriticos: List<String> = emptyList()
)

/**
 * Localidad devuelta por el buscador manual de ubicaciones.
 */
data class LocalidadSugerida(
    val id: Long,
    val nombre: String,
    val provincia: String,
    val pais: String,
    val codigoPais: String,
    val latitud: Double,
    val longitud: Double
) {
    val etiquetaCompleta: String
        get() = listOf(nombre, provincia, pais)
            .filter { it.isNotBlank() }
            .joinToString(", ")
}

/**
 * Coordenadas aproximadas detectadas por el dispositivo y nombre resuelto.
 */
data class UbicacionDetectada(
    val nombreLocalidad: String,
    val provincia: String,
    val latitud: Double,
    val longitud: Double
)
