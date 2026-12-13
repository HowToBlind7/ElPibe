package com.example.elpibe.domain.casodeuso

import com.example.elpibe.domain.modelo.NivelAlerta
import com.example.elpibe.domain.modelo.PerfilHogar
import com.example.elpibe.domain.modelo.RecomendacionContextual
import com.example.elpibe.domain.modelo.TipoVivienda

/**
 * Combina el nivel de alerta efectivo con el perfil del hogar configurado
 * para producir el resumen de contexto y una recomendacion breve priorizada por riesgo.
 */
class GenerarRecomendacionContextualCasoDeUso {

    operator fun invoke(
        perfil: PerfilHogar,
        nivelAlerta: NivelAlerta
    ): RecomendacionContextual {
        val etiquetas = construirEtiquetas(perfil)
        val recomendacion = seleccionarRecomendacion(perfil, nivelAlerta)
        return RecomendacionContextual(
            etiquetasContexto = etiquetas,
            recomendacion = recomendacion
        )
    }

    private fun construirEtiquetas(perfil: PerfilHogar): List<String> = buildList {
        add(
            when (perfil.tipoVivienda) {
                TipoVivienda.PLANTA_BAJA -> "Planta baja"
                TipoVivienda.PISO_ALTO -> "Piso alto"
            }
        )
        if (perfil.cercaDeArroyo) add("Cerca de arroyo")
        if (perfil.hayElectrodependientes) add("Electrodependencia")
        if (perfil.cantidadMovilidadReducida > 0) add("Movilidad reducida")
        if (perfil.medicamentosCriticos.isNotEmpty()) add("Medicación crítica")
        if (perfil.cantidadNinos > 0) add("Niños")
        if (perfil.cantidadMascotas > 0) add("Mascotas")
    }

    private fun seleccionarRecomendacion(
        perfil: PerfilHogar,
        nivelAlerta: NivelAlerta
    ): String = when {
        perfil.hayElectrodependientes -> when (nivelAlerta) {
            NivelAlerta.BAJO ->
                "Verificá con tiempo las baterías de respaldo y los teléfonos de asistencia por electrodependencia."
            NivelAlerta.MODERADO ->
                "Cargá al 100 % los respaldos de energía y tené a mano el contacto de la distribuidora eléctrica."
            NivelAlerta.ALTO ->
                "Priorizá el respaldo eléctrico para equipos médicos y pedí asistencia inmediata ante cualquier corte de luz."
        }

        perfil.cantidadMovilidadReducida > 0 -> when (nivelAlerta) {
            NivelAlerta.BAJO ->
                "Acordá con familiares o vecinos un plan de traslado asistido para días de lluvias intensas."
            NivelAlerta.MODERADO ->
                "Avisá a tu red de apoyo y dejá despejados los accesos por si es necesario un traslado temprano."
            NivelAlerta.ALTO ->
                "No esperes al ingreso de agua: coordiná asistencia inmediata para el traslado seguro de personas con movilidad reducida."
        }

        perfil.cercaDeArroyo -> when (nivelAlerta) {
            NivelAlerta.BAJO ->
                "Mantené documentación y elementos esenciales en altura y seguí el estado del arroyo cercano."
            NivelAlerta.MODERADO ->
                "Vigilá el nivel del arroyo cercano, evitá cruces bajos o puentes y tené lista una mochila básica."
            NivelAlerta.ALTO ->
                "Alejate de la ribera del arroyo, evitá calles anegadas y seguí las indicaciones de Defensa Civil."
        }

        perfil.tipoVivienda == TipoVivienda.PLANTA_BAJA -> when (nivelAlerta) {
            NivelAlerta.BAJO ->
                "Aprovechá el buen tiempo para revisar desagües, rejillas y la ubicación de las llaves de corte de luz y gas."
            NivelAlerta.MODERADO ->
                "Elevá electrodomésticos y bienes sensibles del suelo y verificá que los desagües internos estén despejados."
            NivelAlerta.ALTO ->
                "Si ingresa agua a tu planta baja, cortá la electricidad de inmediato y resguardate en un sector elevado."
        }

        perfil.medicamentosCriticos.isNotEmpty() -> when (nivelAlerta) {
            NivelAlerta.BAJO ->
                "Revisá el stock de tu medicación crítica y guardá copia de las recetas en una bolsa hermética."
            NivelAlerta.MODERADO ->
                "Reuní tu medicación crítica en un envase impermeable y a mano ante posibles cortes o traslados."
            NivelAlerta.ALTO ->
                "Mantené tu medicación crítica protegida y siempre con vos ante cualquier corte prolongado o evacuación."
        }

        else -> when (nivelAlerta) {
            NivelAlerta.BAJO ->
                "En piso alto, mantené una reserva de agua potable por si un corte eléctrico detiene las bombas del edificio."
            NivelAlerta.MODERADO ->
                "Juntá agua potable de reserva y evitá dejar vehículos o pertenencias en cocheras subterráneas."
            NivelAlerta.ALTO ->
                "Permanecé en tu departamento, no uses ascensores y evitá bajar a subsuelos o cocheras inundables."
        }
    }
}
