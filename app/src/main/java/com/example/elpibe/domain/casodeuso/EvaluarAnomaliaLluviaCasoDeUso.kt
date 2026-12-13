package com.example.elpibe.domain.casodeuso

import com.example.elpibe.domain.modelo.CategoriaAnomaliaLluvia
import com.example.elpibe.domain.modelo.ResumenAnomaliaLluvia
import java.util.Locale
import kotlin.math.abs
import kotlin.math.round

/**
 * Evalua la anomalia entre la lluvia prevista hoy y el promedio historico de un dia tipico.
 */
class EvaluarAnomaliaLluviaCasoDeUso {

    operator fun invoke(
        lluviaHoyMm: Double,
        diaTipicoMm: Double
    ): ResumenAnomaliaLluvia {
        val lluviaSegura = lluviaHoyMm.coerceAtLeast(0.0)
        val historicoSeguro = diaTipicoMm.coerceAtLeast(0.0)
        val diferenciaRedondeada = redondearUnDecimal(lluviaSegura - historicoSeguro)

        if (lluviaSegura < UMBRAL_SIN_LLUVIA_MM && historicoSeguro < UMBRAL_SIN_LLUVIA_MM) {
            return ResumenAnomaliaLluvia(
                diferenciaMm = diferenciaRedondeada,
                categoria = CategoriaAnomaliaLluvia.SIMILAR,
                descripcion = "Sin lluvias significativas hoy, acorde a un día típico de este mes."
            )
        }

        val categoria = when {
            diferenciaRedondeada < -TOLERANCIA_SIMILAR_MM -> CategoriaAnomaliaLluvia.POR_DEBAJO
            abs(diferenciaRedondeada) <= TOLERANCIA_SIMILAR_MM -> CategoriaAnomaliaLluvia.SIMILAR
            diferenciaRedondeada >= UMBRAL_DIFERENCIA_MUY_ALTA_MM ||
                (historicoSeguro > 0.0 && lluviaSegura >= historicoSeguro * FACTOR_MUY_POR_ENCIMA) ->
                CategoriaAnomaliaLluvia.MUY_POR_ENCIMA
            else -> CategoriaAnomaliaLluvia.POR_ENCIMA
        }

        val magnitudTexto = formatearUnDecimal(abs(diferenciaRedondeada))
        val descripcion = when (categoria) {
            CategoriaAnomaliaLluvia.POR_DEBAJO ->
                "$magnitudTexto mm por debajo de un día típico de este mes."
            CategoriaAnomaliaLluvia.SIMILAR ->
                "Lluvia prevista similar a un día típico de este mes."
            CategoriaAnomaliaLluvia.POR_ENCIMA ->
                "+$magnitudTexto mm por encima de un día típico de este mes."
            CategoriaAnomaliaLluvia.MUY_POR_ENCIMA ->
                "+$magnitudTexto mm: muy por encima de un día típico (posible influencia de El Niño)."
        }

        return ResumenAnomaliaLluvia(
            diferenciaMm = diferenciaRedondeada,
            categoria = categoria,
            descripcion = descripcion
        )
    }

    private fun redondearUnDecimal(valor: Double): Double {
        val redondeado = round(valor * 10.0) / 10.0
        return if (redondeado == -0.0) 0.0 else redondeado
    }

    private fun formatearUnDecimal(valor: Double): String =
        String.format(Locale.US, "%.1f", valor)

    companion object {
        private const val UMBRAL_SIN_LLUVIA_MM = 0.5
        private const val TOLERANCIA_SIMILAR_MM = 1.0
        private const val UMBRAL_DIFERENCIA_MUY_ALTA_MM = 10.0
        private const val FACTOR_MUY_POR_ENCIMA = 2.0
    }
}
