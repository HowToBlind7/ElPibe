package com.example.elpibe.domain.modelo

/**
 * Nivel del semaforo preventivo de peligrosidad.
 */
enum class NivelAlerta {
    BAJO,
    MODERADO,
    ALTO
}

/**
 * Estado climatico actual, historico y semaforo vigente para la localidad activa.
 */
data class DatosClima(
    val nombreLocalidad: String,
    val lluviaHoyMm: Double,
    val diaTipicoMm: Double,
    val mesHistoricoCalculado: Int,
    val intensidadMaximaHorariaMmH: Double,
    val rafagasVientoKmH: Double,
    val temperaturaActualC: Double,
    val nivelAlertaCalculado: NivelAlerta,
    val nivelAlertaManual: NivelAlerta? = null,
    val fechaActualizacionEpochMs: Long
) {
    val nivelAlertaEfectivo: NivelAlerta
        get() = nivelAlertaManual ?: nivelAlertaCalculado

    val esEstadoManual: Boolean
        get() = nivelAlertaManual != null
}

/**
 * Clasificacion de la diferencia entre la lluvia de hoy y el promedio de un dia tipico.
 */
enum class CategoriaAnomaliaLluvia {
    POR_DEBAJO,
    SIMILAR,
    POR_ENCIMA,
    MUY_POR_ENCIMA
}

/**
 * Resultado de comparar la lluvia prevista hoy frente al promedio historico del mes.
 */
data class ResumenAnomaliaLluvia(
    val diferenciaMm: Double,
    val categoria: CategoriaAnomaliaLluvia,
    val descripcion: String
)

/**
 * Resumen del contexto del hogar y recomendacion breve para la tarjeta de Mi Zona.
 */
data class RecomendacionContextual(
    val etiquetasContexto: List<String>,
    val recomendacion: String
)
