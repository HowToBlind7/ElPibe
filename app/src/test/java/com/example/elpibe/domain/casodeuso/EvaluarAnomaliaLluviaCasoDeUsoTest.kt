package com.example.elpibe.domain.casodeuso

import com.example.elpibe.domain.modelo.CategoriaAnomaliaLluvia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EvaluarAnomaliaLluviaCasoDeUsoTest {

    private val casoDeUso = EvaluarAnomaliaLluviaCasoDeUso()

    @Test
    fun sinLluviasSignificativasDevuelveSimilar() {
        val resultado = casoDeUso(lluviaHoyMm = 0.0, diaTipicoMm = 0.2)
        assertEquals(CategoriaAnomaliaLluvia.SIMILAR, resultado.categoria)
        assertEquals(-0.2, resultado.diferenciaMm, 0.001)
    }

    @Test
    fun lluviaMenorAlPromedioDevuelvePorDebajo() {
        val resultado = casoDeUso(lluviaHoyMm = 0.5, diaTipicoMm = 4.0)
        assertEquals(CategoriaAnomaliaLluvia.POR_DEBAJO, resultado.categoria)
        assertEquals(-3.5, resultado.diferenciaMm, 0.001)
        assertTrue(resultado.descripcion.contains("3.5 mm"))
    }

    @Test
    fun lluviaCercanaAlPromedioDevuelveSimilar() {
        val resultado = casoDeUso(lluviaHoyMm = 3.0, diaTipicoMm = 3.5)
        assertEquals(CategoriaAnomaliaLluvia.SIMILAR, resultado.categoria)
        assertEquals(-0.5, resultado.diferenciaMm, 0.001)
    }

    @Test
    fun lluviaModeradamenteSuperiorDevuelvePorEncima() {
        val resultado = casoDeUso(lluviaHoyMm = 5.5, diaTipicoMm = 3.5)
        assertEquals(CategoriaAnomaliaLluvia.POR_ENCIMA, resultado.categoria)
        assertEquals(2.0, resultado.diferenciaMm, 0.001)
        assertTrue(resultado.descripcion.contains("+2.0 mm"))
    }

    @Test
    fun lluviaMuySuperiorAlDiaTipicoDevuelveMuyPorEncima() {
        val resultado = casoDeUso(lluviaHoyMm = 22.4, diaTipicoMm = 3.1)
        assertEquals(CategoriaAnomaliaLluvia.MUY_POR_ENCIMA, resultado.categoria)
        assertEquals(19.3, resultado.diferenciaMm, 0.001)
        assertTrue(resultado.descripcion.contains("El Niño"))
    }

    @Test
    fun lluviaQueDuplicaUnDiaTipicoDevuelveMuyPorEncima() {
        val resultado = casoDeUso(lluviaHoyMm = 7.0, diaTipicoMm = 3.0)
        assertEquals(CategoriaAnomaliaLluvia.MUY_POR_ENCIMA, resultado.categoria)
        assertEquals(4.0, resultado.diferenciaMm, 0.001)
    }
}
