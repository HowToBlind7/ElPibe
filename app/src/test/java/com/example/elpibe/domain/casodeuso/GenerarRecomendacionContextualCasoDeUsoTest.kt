package com.example.elpibe.domain.casodeuso

import com.example.elpibe.domain.modelo.NivelAlerta
import com.example.elpibe.domain.modelo.PerfilHogar
import com.example.elpibe.domain.modelo.TipoVivienda
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerarRecomendacionContextualCasoDeUsoTest {

    private val casoDeUso = GenerarRecomendacionContextualCasoDeUso()

    @Test
    fun electrodependenciaTieneMaximaPrioridadEnTodosLosNiveles() {
        val perfil = PerfilHogar(
            tipoVivienda = TipoVivienda.PLANTA_BAJA,
            cercaDeArroyo = true,
            cantidadMovilidadReducida = 1,
            hayElectrodependientes = true
        )

        val bajo = casoDeUso(perfil, NivelAlerta.BAJO)
        val moderado = casoDeUso(perfil, NivelAlerta.MODERADO)
        val alto = casoDeUso(perfil, NivelAlerta.ALTO)

        assertTrue(bajo.etiquetasContexto.contains("Electrodependencia"))
        assertTrue(bajo.etiquetasContexto.contains("Planta baja"))
        assertTrue(bajo.etiquetasContexto.contains("Cerca de arroyo"))
        assertTrue(bajo.recomendacion.contains("baterías de respaldo", ignoreCase = true))
        assertTrue(moderado.recomendacion.contains("respaldos de energía", ignoreCase = true))
        assertTrue(alto.recomendacion.contains("respaldo eléctrico", ignoreCase = true))
    }

    @Test
    fun cercaniaAArroyoPriorizaSobrePlantaBajaSinVulnerabilidadesMedicas() {
        val perfil = PerfilHogar(
            tipoVivienda = TipoVivienda.PLANTA_BAJA,
            cercaDeArroyo = true,
            hayElectrodependientes = false
        )

        val moderado = casoDeUso(perfil, NivelAlerta.MODERADO)
        val alto = casoDeUso(perfil, NivelAlerta.ALTO)

        assertTrue(moderado.etiquetasContexto.contains("Cerca de arroyo"))
        assertTrue(moderado.recomendacion.contains("arroyo", ignoreCase = true))
        assertTrue(alto.recomendacion.contains("arroyo", ignoreCase = true))
    }

    @Test
    fun plantaBajaSinOtrasVulnerabilidadesBrindaRecomendacionEdilicia() {
        val perfil = PerfilHogar(
            tipoVivienda = TipoVivienda.PLANTA_BAJA,
            cercaDeArroyo = false
        )

        val bajo = casoDeUso(perfil, NivelAlerta.BAJO)
        val moderado = casoDeUso(perfil, NivelAlerta.MODERADO)
        val alto = casoDeUso(perfil, NivelAlerta.ALTO)

        assertTrue(bajo.etiquetasContexto.contains("Planta baja"))
        assertTrue(bajo.recomendacion.contains("desagües", ignoreCase = true))
        assertTrue(moderado.recomendacion.contains("electrodomésticos", ignoreCase = true))
        assertTrue(alto.recomendacion.contains("planta baja", ignoreCase = true))
    }

    @Test
    fun pisoAltoConMedicamentosCriticosPriorizaMedicacion() {
        val perfil = PerfilHogar(
            tipoVivienda = TipoVivienda.PISO_ALTO,
            cercaDeArroyo = false,
            medicamentosCriticos = listOf("Insulina", "Antihipertensivos")
        )

        val resultado = casoDeUso(perfil, NivelAlerta.MODERADO)

        assertTrue(resultado.etiquetasContexto.contains("Piso alto"))
        assertTrue(resultado.etiquetasContexto.contains("Medicación crítica"))
        assertTrue(resultado.recomendacion.contains("medicación crítica", ignoreCase = true))
    }

    @Test
    fun pisoAltoSinVulnerabilidadesBrindaRecomendacionDeEdificio() {
        val perfil = PerfilHogar(
            tipoVivienda = TipoVivienda.PISO_ALTO,
            cercaDeArroyo = false
        )

        val alto = casoDeUso(perfil, NivelAlerta.ALTO)

        assertTrue(alto.etiquetasContexto.contains("Piso alto"))
        assertTrue(alto.recomendacion.contains("ascensores", ignoreCase = true))
    }
}
