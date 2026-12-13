package com.example.elpibe.domain.casodeuso

import com.example.elpibe.domain.modelo.NivelAlerta

/**
 * Calcula el nivel del semaforo de peligrosidad a partir de las metricas diarias
 * de Open-Meteo respetando estrictamente la precedencia ALTO -> MODERADO -> BAJO.
 */
class CalcularNivelAlertaCasoDeUso {

    operator fun invoke(
        lluviaAcumulada24hMm: Double,
        intensidadMaximaHorariaMmH: Double,
        rafagasVientoKmH: Double
    ): NivelAlerta {
        if (lluviaAcumulada24hMm > UMBRAL_LLUVIA_ALTO_MM ||
            intensidadMaximaHorariaMmH > UMBRAL_INTENSIDAD_ALTO_MM_H
        ) {
            return NivelAlerta.ALTO
        }

        if (lluviaAcumulada24hMm >= UMBRAL_LLUVIA_MODERADO_MM ||
            intensidadMaximaHorariaMmH > UMBRAL_INTENSIDAD_MODERADO_MM_H ||
            rafagasVientoKmH >= UMBRAL_RAFAGAS_MODERADO_KM_H
        ) {
            return NivelAlerta.MODERADO
        }

        return NivelAlerta.BAJO
    }

    companion object {
        const val UMBRAL_LLUVIA_MODERADO_MM = 15.0
        const val UMBRAL_LLUVIA_ALTO_MM = 45.0
        const val UMBRAL_INTENSIDAD_MODERADO_MM_H = 15.0
        const val UMBRAL_INTENSIDAD_ALTO_MM_H = 30.0
        const val UMBRAL_RAFAGAS_MODERADO_KM_H = 60.0
    }
}
