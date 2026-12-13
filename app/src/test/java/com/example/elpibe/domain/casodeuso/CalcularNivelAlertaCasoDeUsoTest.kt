package com.example.elpibe.domain.casodeuso

import com.example.elpibe.domain.modelo.NivelAlerta
import org.junit.Assert.assertEquals
import org.junit.Test

class CalcularNivelAlertaCasoDeUsoTest {

    private val casoDeUso = CalcularNivelAlertaCasoDeUso()

    @Test
    fun lluviaMenorA15ConCondicionesCalmasDevuelveBajo() {
        val resultado = casoDeUso(
            lluviaAcumulada24hMm = 14.9,
            intensidadMaximaHorariaMmH = 5.0,
            rafagasVientoKmH = 30.0
        )
        assertEquals(NivelAlerta.BAJO, resultado)
    }

    @Test
    fun lluviaEnLimiteInferior15DevuelveModerado() {
        val resultado = casoDeUso(
            lluviaAcumulada24hMm = 15.0,
            intensidadMaximaHorariaMmH = 4.0,
            rafagasVientoKmH = 20.0
        )
        assertEquals(NivelAlerta.MODERADO, resultado)
    }

    @Test
    fun lluviaEnLimiteSuperior45DevuelveModerado() {
        val resultado = casoDeUso(
            lluviaAcumulada24hMm = 45.0,
            intensidadMaximaHorariaMmH = 10.0,
            rafagasVientoKmH = 25.0
        )
        assertEquals(NivelAlerta.MODERADO, resultado)
    }

    @Test
    fun lluviaSuperiorA45DevuelveAlto() {
        val resultado = casoDeUso(
            lluviaAcumulada24hMm = 45.1,
            intensidadMaximaHorariaMmH = 10.0,
            rafagasVientoKmH = 20.0
        )
        assertEquals(NivelAlerta.ALTO, resultado)
    }

    @Test
    fun intensidadEn15NoActivaModeradoPero15Punto1Si() {
        val enLimiteBajo = casoDeUso(
            lluviaAcumulada24hMm = 5.0,
            intensidadMaximaHorariaMmH = 15.0,
            rafagasVientoKmH = 10.0
        )
        val sobreLimiteModerado = casoDeUso(
            lluviaAcumulada24hMm = 5.0,
            intensidadMaximaHorariaMmH = 15.1,
            rafagasVientoKmH = 10.0
        )
        assertEquals(NivelAlerta.BAJO, enLimiteBajo)
        assertEquals(NivelAlerta.MODERADO, sobreLimiteModerado)
    }

    @Test
    fun intensidadEn30EsModeradoYSuperiorA30EsAlto() {
        val enLimiteModerado = casoDeUso(
            lluviaAcumulada24hMm = 10.0,
            intensidadMaximaHorariaMmH = 30.0,
            rafagasVientoKmH = 15.0
        )
        val sobreLimiteAlto = casoDeUso(
            lluviaAcumulada24hMm = 10.0,
            intensidadMaximaHorariaMmH = 30.1,
            rafagasVientoKmH = 15.0
        )
        assertEquals(NivelAlerta.MODERADO, enLimiteModerado)
        assertEquals(NivelAlerta.ALTO, sobreLimiteAlto)
    }

    @Test
    fun rafagas59Punto9EsBajoY60EsModerado() {
        val debajoDeUmbral = casoDeUso(
            lluviaAcumulada24hMm = 0.0,
            intensidadMaximaHorariaMmH = 0.0,
            rafagasVientoKmH = 59.9
        )
        val enUmbral = casoDeUso(
            lluviaAcumulada24hMm = 0.0,
            intensidadMaximaHorariaMmH = 0.0,
            rafagasVientoKmH = 60.0
        )
        assertEquals(NivelAlerta.BAJO, debajoDeUmbral)
        assertEquals(NivelAlerta.MODERADO, enUmbral)
    }

    @Test
    fun nivelAltoTienePrecedenciaSobreCondicionesDeModerado() {
        val altoPorIntensidadConRafagas = casoDeUso(
            lluviaAcumulada24hMm = 20.0,
            intensidadMaximaHorariaMmH = 35.0,
            rafagasVientoKmH = 75.0
        )
        val altoPorLluviaConRafagas = casoDeUso(
            lluviaAcumulada24hMm = 52.0,
            intensidadMaximaHorariaMmH = 18.0,
            rafagasVientoKmH = 65.0
        )
        assertEquals(NivelAlerta.ALTO, altoPorIntensidadConRafagas)
        assertEquals(NivelAlerta.ALTO, altoPorLluviaConRafagas)
    }
}
