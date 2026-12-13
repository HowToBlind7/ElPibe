package com.example.elpibe.data.local

import com.example.elpibe.domain.modelo.ContextoSimulador
import com.example.elpibe.domain.modelo.EscenarioSimulador
import com.example.elpibe.domain.modelo.InfografiaElNino
import com.example.elpibe.domain.modelo.OpcionSimulador
import com.example.elpibe.domain.modelo.PreguntaTrivia

/**
 * Proveedor estatico offline de contenidos educativos y ludicos de la pestana Aprender.
 */
class ProveedorContenidoAprender {

    fun obtenerInfografias(): List<InfografiaElNino> = listOf(
        InfografiaElNino(
            id = "info_01",
            orden = 1,
            titulo = "¿Qué es El Niño?",
            subtitulo = "El origen en el océano Pacífico",
            descripcion = "El Niño es la fase cálida de un ciclo natural llamado ENOS. Ocurre cuando las aguas del océano Pacífico ecuatorial se calientan más de lo habitual durante varios meses, alterando los vientos y las lluvias en gran parte del planeta.",
            datoClave = "No es una tormenta aislada: es un patrón climático que puede durar entre 9 y 12 meses."
        ),
        InfografiaElNino(
            id = "info_02",
            orden = 2,
            titulo = "¿Por qué impacta en Buenos Aires?",
            subtitulo = "Más humedad sobre la región pampeana",
            descripcion = "Durante un episodio intenso de El Niño, los vientos en altura empujan más humedad desde el norte hacia el centro-este argentino. Eso vuelve más frecuentes y abundantes las lluvias en la Provincia de Buenos Aires.",
            datoClave = "Las precipitaciones acumuladas en primavera y verano suelen superar ampliamente el promedio histórico."
        ),
        InfografiaElNino(
            id = "info_03",
            orden = 3,
            titulo = "Suelo saturado y arroyos urbanos",
            subtitulo = "Por qué el agua tarda en escurrir",
            descripcion = "En zonas llanas como el Gran La Plata, cuando llueve varios días seguidos el suelo pierde capacidad de absorción. Si llega una nueva lluvia fuerte, el agua corre rápido por calles y arroyos urbanos generando anegamientos.",
            datoClave = "Una lluvia moderada sobre suelo saturado puede provocar anegamientos más rápidos de lo esperado."
        ),
        InfografiaElNino(
            id = "info_04",
            orden = 4,
            titulo = "¿Qué significan los milímetros (mm)?",
            subtitulo = "Traducir el pronóstico a la vida diaria",
            descripcion = "Cada milímetro de lluvia equivale a 1 litro de agua caída por cada metro cuadrado. Cuando el pronóstico supera los 15 mm en 24 horas conviene prestar atención, y por encima de 45 mm o 30 mm en una sola hora el riesgo de anegamiento crece mucho.",
            datoClave = "45 mm significan 45 litros de agua sobre cada metro cuadrado de techo, patio o vereda."
        ),
        InfografiaElNino(
            id = "info_05",
            orden = 5,
            titulo = "Estimaciones vs. Alertas oficiales",
            subtitulo = "Cómo informarse de forma responsable",
            descripcion = "Las aplicaciones con datos abiertos como Open-Meteo ayudan a dimensionar el riesgo local y prepararse con tiempo, pero no reemplazan los avisos oficiales. Ante condiciones severas, seguí siempre al SMN y a Defensa Civil.",
            datoClave = "Revisar las alertas del SMN con anticipación evita decisiones apresuradas durante una tormenta."
        )
    )

    fun obtenerEscenariosSimulador(): List<EscenarioSimulador> = listOf(
        EscenarioSimulador(
            id = "sim_01",
            contexto = ContextoSimulador.HOGAR,
            situacion = "Vivís en planta baja, llueve con mucha intensidad y empieza a entrar agua por la puerta cerca de una zapatilla eléctrica enchufada.",
            opciones = listOf(
                OpcionSimulador(
                    id = "sim_01_a",
                    texto = "Cortar la llave térmica general desde un lugar seco y con calzado de goma antes de acercarse.",
                    esSegura = true,
                    devolucion = "Decisión segura: interrumpir la energía desde el tablero principal en seco evita descargas eléctricas mortales."
                ),
                OpcionSimulador(
                    id = "sim_01_b",
                    texto = "Desenchufar rápido los electrodomésticos pisando el agua para salvarlos.",
                    esSegura = false,
                    devolucion = "Decisión peligrosa: el agua conduce la electricidad. Nunca toques enchufes ni aparatos eléctricos estando mojado o pisando agua."
                )
            )
        ),
        EscenarioSimulador(
            id = "sim_02",
            contexto = ContextoSimulador.VEHICULO,
            situacion = "Volvés en auto durante una tormenta intensa y llegás a un paso bajo nivel con agua acumulada que tapa el cordón.",
            opciones = listOf(
                OpcionSimulador(
                    id = "sim_02_a",
                    texto = "Cruzar despacio en primera antes de que siga subiendo el nivel del agua.",
                    esSegura = false,
                    devolucion = "Decisión peligrosa: 30 cm de agua en movimiento ya pueden arrastrar un auto o detener el motor dejándote atrapado."
                ),
                OpcionSimulador(
                    id = "sim_02_b",
                    texto = "No cruzar, dar la vuelta o esperar en una zona alta y segura hasta que baje el agua.",
                    esSegura = true,
                    devolucion = "Decisión segura: evitar cruces inundados y pasos bajo nivel es la regla principal de supervivencia vial ante crecidas."
                )
            )
        ),
        EscenarioSimulador(
            id = "sim_03",
            contexto = ContextoSimulador.VIA_PUBLICA,
            situacion = "Te sorprende un chaparrón fuerte caminando cerca de un arroyo urbano y las veredas comienzan a cubrirse con agua corriente.",
            opciones = listOf(
                OpcionSimulador(
                    id = "sim_03_a",
                    texto = "Alejarte de la ribera y buscar resguardo en un edificio o zona elevada sin cruzar corrientes de agua.",
                    esSegura = true,
                    devolucion = "Decisión segura: buscar altura y alejarte de arroyos, postes y cables reduce el riesgo de arrastre y electrocución."
                ),
                OpcionSimulador(
                    id = "sim_03_b",
                    texto = "Cruzar caminando la calle anegada para llegar más rápido a tu casa.",
                    esSegura = false,
                    devolucion = "Decisión peligrosa: bajo el agua turbia puede haber bocas de tormenta abiertas, cables caídos o corrientes capaces de derribarte."
                )
            )
        ),
        EscenarioSimulador(
            id = "sim_04",
            contexto = ContextoSimulador.HOGAR,
            situacion = "Vivís en un cuarto piso, se desata una tormenta severa y recordás que dejaste el auto en la cochera subterránea del edificio.",
            opciones = listOf(
                OpcionSimulador(
                    id = "sim_04_a",
                    texto = "Bajar rápido en ascensor al subsuelo para sacar el vehículo antes de que se inunde.",
                    esSegura = false,
                    devolucion = "Decisión peligrosa: los subsuelos se inundan en minutos y un corte de luz puede dejarte atrapado en el ascensor."
                ),
                OpcionSimulador(
                    id = "sim_04_b",
                    texto = "Permanecer en tu departamento, evitar el ascensor y no bajar a cocheras subterráneas.",
                    esSegura = true,
                    devolucion = "Decisión segura: ninguna pertenencia material vale el riesgo de quedar atrapado en un ascensor o en un subsuelo anegado."
                )
            )
        ),
        EscenarioSimulador(
            id = "sim_05",
            contexto = ContextoSimulador.HOGAR,
            situacion = "Pasó la tormenta y bajó el agua dentro de tu vivienda, pero las paredes y el piso siguen húmedos.",
            opciones = listOf(
                OpcionSimulador(
                    id = "sim_05_a",
                    texto = "Subir la llave de luz enseguida para prender ventiladores y secar más rápido.",
                    esSegura = false,
                    devolucion = "Decisión peligrosa: reconectar la energía con tomas o instalaciones húmedas puede causar cortocircuitos, incendios o descargas."
                ),
                OpcionSimulador(
                    id = "sim_05_b",
                    texto = "Ventilar de forma natural, usar guantes para limpiar y hacer revisar la instalación antes de reconectar la electricidad.",
                    esSegura = true,
                    devolucion = "Decisión segura: esperar a que se sequen las instalaciones y verificar la seguridad eléctrica protege a toda la familia."
                )
            )
        )
    )

    fun obtenerPreguntasTrivia(): List<PreguntaTrivia> = listOf(
        PreguntaTrivia(
            id = "triv_01",
            enunciado = "\"El Niño\" es una tormenta puntual que dura apenas un fin de semana.",
            opciones = listOf("Verdadero", "Falso"),
            indiceRespuestaCorrecta = 1,
            explicacionInmediata = "Falso. El Niño es un fenómeno climático de gran escala que persiste varios meses y aumenta la probabilidad de lluvias intensas repetidas."
        ),
        PreguntaTrivia(
            id = "triv_02",
            enunciado = "Si una camioneta o auto es alto, puede cruzar sin peligro una calle inundada con corriente.",
            opciones = listOf("Verdadero", "Falso"),
            indiceRespuestaCorrecta = 1,
            explicacionInmediata = "Falso. Incluso vehículos altos pierden adherencia y pueden ser arrastrados por el agua en movimiento, además de no verse pozos ni tapas faltantes."
        ),
        PreguntaTrivia(
            id = "triv_03",
            enunciado = "Si el agua entra a tu casa, ¿qué conviene hacer primero respecto a la electricidad?",
            opciones = listOf(
                "Cortar la llave térmica general estando en un lugar seco",
                "Desenchufar aparato por aparato mientras caminás por el agua",
                "Dejar todo encendido para ver mejor"
            ),
            indiceRespuestaCorrecta = 0,
            explicacionInmediata = "Cortar la llave general desde un sitio seco elimina el riesgo de electrocución en toda la vivienda."
        ),
        PreguntaTrivia(
            id = "triv_04",
            enunciado = "Los alimentos o medicamentos que estuvieron en contacto con agua de inundación pueden consumirse si se lavan con agua fría.",
            opciones = listOf("Verdadero", "Falso"),
            indiceRespuestaCorrecta = 1,
            explicacionInmediata = "Falso. El agua de inundación suele estar contaminada con desechos cloacales y químicos; los alimentos y medicamentos expuestos deben descartarse de forma segura."
        ),
        PreguntaTrivia(
            id = "triv_05",
            enunciado = "En edificios con tormenta intensa y posible corte eléctrico, ¿es seguro usar el ascensor?",
            opciones = listOf("Sí, es más rápido", "No, siempre hay que evitarlo"),
            indiceRespuestaCorrecta = 1,
            explicacionInmediata = "Durante tormentas severas pueden producirse cortes repentinos de energía o ingreso de agua al hueco del ascensor, dejando personas atrapadas."
        ),
        PreguntaTrivia(
            id = "triv_06",
            enunciado = "El semáforo preventivo de esta app reemplaza las alertas del Servicio Meteorológico Nacional (SMN).",
            opciones = listOf("Verdadero", "Falso"),
            indiceRespuestaCorrecta = 1,
            explicacionInmediata = "Falso. El semáforo es una estimación orientativa basada en datos abiertos de Open-Meteo y siempre debe complementarse con el SMN y Defensa Civil."
        )
    )
}
