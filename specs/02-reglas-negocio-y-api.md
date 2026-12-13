# 02 — Reglas de Negocio, APIs Open-Meteo y Persistencia Local (PoC)

Especificación técnica de la lógica de negocio (`domain/`), integración de red (`data/remote/`) y esquema local con Room (`data/local/`) para la PoC de **El Pibe**, en estricto cumplimiento de [GEMINI.md](../GEMINI.md).

---

## 1. Cálculo Exacto del Semáforo de Peligrosidad (Capa `domain/`)

La evaluación del semáforo es lógica de negocio pura y vive en `domain/` dentro del caso de uso **`CalcularNivelAlertaCasoDeUso`** (código Kotlin puro, sin imports de Android, Room ni Retrofit).

### 1.1 Umbrales Numéricos y Precedencia

Dado que **Flood API (caudales)** queda fuera de la PoC, el cálculo se determina exclusivamente con las métricas meteorológicas del día actual provenientes de Open-Meteo:
- `lluviaAcumulada24hMm: Double` (mm acumulados previstos hoy)
- `intensidadMaximaHorariaMmH: Double` (máximo mm/h previsto en las 24 h del día)
- `rafagasVientoKmH: Double` (máxima ráfaga de viento en km/h)

Se evalúa estrictamente en orden descendente de severidad:

| Orden | Nivel (`NivelAlerta`) | Condición exacta |
| :---: | :--- | :--- |
| 1 | **`ALTO`** | `lluviaAcumulada24hMm > 45.0` **O** `intensidadMaximaHorariaMmH > 30.0` |
| 2 | **`MODERADO`** | No cumple `ALTO`, y (`lluviaAcumulada24hMm in 15.0..45.0` **O** `intensidadMaximaHorariaMmH > 15.0` **O** `rafagasVientoKmH >= 60.0`) |
| 3 | **`BAJO`** | En cualquier otro caso (`lluviaAcumulada24hMm < 15.0`, `intensidadMaximaHorariaMmH <= 15.0` y `rafagasVientoKmH < 60.0`) |

> **Nota sobre "Día típico" (dato histórico):** El promedio histórico de lluvia diaria no modifica los umbrales del semáforo en la PoC; se utiliza para calcular la **anomalía visual** en `"Mi Zona"` (`diferenciaMm = lluviaHoyMm - diaTipicoMm` y relación descriptiva: *por debajo*, *similar* o *muy por encima de un día típico*).

### 1.2 Etiquetas Textuales, Íconos y Mensajes Accesibles

El semáforo nunca depende únicamente del color. Cada valor de `NivelAlerta` define su representación accesible:

| `NivelAlerta` | Etiqueta corta | Etiqueta accesible | Ícono (`Icons.Default` core) | Mensaje orientativo en `"Mi Zona"` | Texto del Banner Superior Global |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `BAJO` | `Bajo` | `Nivel Bajo — Prevención` | `Icons.Default.CheckCircle` | *"Condiciones estables. Momento ideal para aprender y preparar tu casa."* | *(No se muestra banner de alerta en estado Bajo)* |
| `MODERADO` | `Moderado` | `Nivel Moderado — Atención` | `Icons.Default.Warning` | *"Condiciones inestables estimadas. Mantené la atención y consultá alertas oficiales del SMN."* | *"Estado moderado: lluvias o ráfagas estimadas. Consultá alertas oficiales."* |
| `ALTO` | `Alto` | `Nivel Alto — Emergencia` | `Icons.Default.Warning` / `Icons.Default.Notifications` | *"Condiciones severas estimadas. Priorizá tu seguridad y seguí alertas oficiales."* | *"Estado alto: condiciones severas estimadas. Priorizá tu seguridad y seguí alertas oficiales."* |

### 1.3 Comportamiento del Selector Manual Offline

- El estado efectivo mostrado en toda la app se resuelve como:
  `nivelAlertaEfectivo = cacheClima.nivelAlertaManual ?: cacheClima.nivelAlertaCalculado`
- `esEstadoManual = (cacheClima.nivelAlertaManual != null)`
- Al seleccionar manualmente `BAJO`, `MODERADO` o `ALTO` desde `"Mi Zona"`:
  1. Se actualiza `nivelAlertaManual` en Room (funciona **100 % offline** y persiste entre reinicios).
  2. Como tanto `PantallaMiZona` como `PantallaAprender` observan el `Flow` de `CacheClima` desde Room, el arco del semáforo y el **banner superior global** se actualizan de inmediato en toda la app.
  3. El semáforo y el banner indican visualmente que el estado activo fue fijado manualmente (ej. etiqueta `"Modo manual"`).
- El usuario dispone de la acción **"Volver a automático"** (fija `nivelAlertaManual = null` en Room) para retomar el nivel calculado con los datos de Open-Meteo.
- **Límite PoC:** en la PoC el estado `ALTO` (automático o manual) actualiza el arco del semáforo y el banner rojo en toda la app, pero **no** activa redirección forzada, tema oscuro de emergencia ni ocultamiento de `"Aprender"`.

---

## 2. Integración con Open-Meteo (Capa `data/`)

Se consumen **3 APIs públicas REST** de Open-Meteo mediante **Retrofit + Gson** (sin API key ni autenticación de tokens). La **Flood API** queda fuera de esta PoC.

### 2.1 Weather Forecast API (Datos actuales y del día)
- **Base URL:** `https://api.open-meteo.com/`
- **Endpoint:** `GET v1/forecast`
- **Parámetros obligatorios:**
  - `latitude`: `Double`
  - `longitude`: `Double`
  - `current`: `"precipitation,wind_gusts_10m,temperature_2m,weather_code"`
  - `hourly`: `"precipitation,wind_gusts_10m"`
  - `daily`: `"precipitation_sum,wind_gusts_10m_max"`
  - `forecast_days`: `1`
  - `timezone`: `"auto"`
- **Extracción en mapper (`data/mapper/`):**
  - `lluviaHoyMm` = `daily.precipitation_sum?.firstOrNull() ?: 0.0`
  - `intensidadMaximaHorariaMmH` = `hourly.precipitation?.filterNotNull()?.maxOrNull() ?: current?.precipitation ?: 0.0`
  - `rafagasVientoKmH` = `maxOf(daily.wind_gusts_10m_max?.firstOrNull() ?: 0.0, current?.wind_gusts_10m ?: 0.0)`
  - `temperaturaActualC` = `current?.temperature_2m ?: 0.0`

### 2.2 Historical Weather API (Promedio histórico de `"Día típico"`)
- **Base URL:** `https://archive-api.open-meteo.com/`
- **Endpoint:** `GET v1/archive`
- **Parámetros obligatorios:**
  - `latitude`: `Double`
  - `longitude`: `Double`
  - `start_date`: `"${anioActual - 10}-01-01"` (ventana de 10 años completos)
  - `end_date`: `"${anioActual - 1}-12-31"`
  - `daily`: `"precipitation_sum"`
  - `timezone`: `"auto"`
- **Cálculo de `"Día típico (mm)"`:**
  1. Con una única llamada HTTP se obtienen `daily.time` (`YYYY-MM-DD`) y `daily.precipitation_sum`.
  2. Se filtran los registros correspondientes al **mes calendario actual** (coincidencia de `-MM-` en `daily.time`) descartando valores nulos.
  3. `diaTipicoMm` = promedio aritmético de los valores filtrados, redondeado a 1 decimal (fallback `0.0` si la lista resulta vacía).
  4. Este enfoque evita múltiples llamadas en paralelo, elimina problemas con años bisiestos y captura la estacionalidad real de lluvias del mes en curso.
  5. **Optimización de consultas:** dado que el promedio de `"Día típico"` no varía durante un mismo mes calendario para una misma localidad, solo se consulta `archive-api.open-meteo.com` cuando cambia la localidad, cambia el mes actual (`mesHistoricoCalculado`) o todavía no existe valor histórico guardado; en refrescos manuales dentro del mismo mes y localidad se reutiliza el `diaTipicoMm` cacheado en Room.

### 2.3 Geocoding API (Buscador manual de localidades)
- **Base URL:** `https://geocoding-api.open-meteo.com/`
- **Endpoint:** `GET v1/search`
- **Parámetros obligatorios:**
  - `name`: `String` (consultar con al menos 2 caracteres)
  - `count`: `10`
  - `language`: `"es"`
  - `format`: `"json"`
- **Mapeo y prioridad:**
  - Campos de `results`: `id`, `name`, `latitude`, `longitude`, `country`, `country_code`, `admin1` (provincia).
  - Ordenar los resultados priorizando `country_code == "AR"` (y dentro de Argentina, `"Buenos Aires"` primero) para agilizar la selección del usuario bonaerense.

### 2.4 Convención Estricta de DTOs y Manejo de Errores (Regla `GEMINI.md`)
- **Prohibido `@SerializedName`:** todas las clases `*Dto` en `data/remote/dto/` declaran propiedades con los **nombres exactos en inglés** que devuelve Open-Meteo (ej. `precipitation_sum`, `wind_gusts_10m`, `wind_gusts_10m_max`, `temperature_2m`, `country_code`, `admin1`).
- **Traducción inmediata en `data/mapper/`:** ningún DTO sale de la capa `data/`; los mappers convierten los DTOs a modelos de `domain/` y entidades Room **100 % en español sin tildes ni `ñ`**.
- **Concurrencia y resiliencia:**
  - Toda llamada de red corre dentro de `withContext(Dispatchers.IO)` con `try/catch`, retornando `Result<T>` al `ViewModel`.
  - Si falla Forecast API o Historical API (sin conexión, timeout o error HTTP), **no se borra ni pisa** la caché existente en Room. Si solo falla Historical API pero Forecast API responde, se actualiza la lluvia actual conservando el último `diaTipicoMm` guardado (si corresponde a la misma localidad) o `0.0` informando la falta del histórico.

### 2.5 Ubicación Aproximada Nativa (Sin Google Play Services)
- Para obtener la ubicación aproximada (`ACCESS_COARSE_LOCATION`) se utiliza exclusivamente **`LocationManager` nativo de Android** (no agregar `play-services-location` al proyecto).
- El permiso se solicita desde Compose al pulsar el botón **"Usar ubicación aproximada (GPS)"**. Al obtener coordenadas (`latitude`, `longitude`) desde los proveedores disponibles (`NETWORK_PROVIDER` / `PASSIVE_PROVIDER` / `GPS_PROVIDER` según disponibilidad y última ubicación conocida o solicitud puntual en `Dispatchers.IO`), se utiliza **`android.location.Geocoder`** para resolver el nombre legible de la localidad y provincia.
- **Fallback obligatorio:** si `Geocoder` falla, no está presente o no hay conexión a internet, se conservan las coordenadas obtenidas y se asigna `"Mi ubicación"` como `nombreLocalidad` (y `""` en `provincia`) para que el usuario pueda continuar sin bloqueo. Si `LocationManager` no devuelve ninguna coordenada, se informa al usuario y se mantiene habilitado el buscador manual (Geocoding API).

---

## 3. Modelo de Persistencia Local (Room — SSOT)

Base de datos singleton `BaseDeDatosElPibe` construida con `Room.databaseBuilder` dentro de `AppContainer`. Room es la **única fuente de verdad (SSOT)**: los `ViewModel`s observan `Flow`s provenientes de Room y las operaciones de red o formularios actualizan Room.

### 3.1 Entidades Room (Tablas y columnas en español, sin tildes ni `ñ`)

#### 1. `PerfilHogarEntidad` — tabla `perfil_hogar` (registro único `id = 1`)
| Campo Kotlin | Columna / Tipo | Descripción |
| :--- | :--- | :--- |
| `id` | `Int` (PK, valor fijo `1`) | Fila única de configuración local |
| `onboardingCompletado` | `Boolean` | Indica si ya completó los datos obligatorios |
| `nombreLocalidad` | `String` | Nombre de la localidad seleccionada (ej. `"La Plata"`) |
| `provincia` | `String` | Provincia o región (ej. `"Buenos Aires"`) |
| `latitud` | `Double` | Coordenada aproximada para Open-Meteo |
| `longitud` | `Double` | Coordenada aproximada para Open-Meteo |
| `usaUbicacionGps` | `Boolean` | `true` si se obtuvo por GPS aproximado, `false` si manual |
| `tipoVivienda` | `String` | `"PLANTA_BAJA"` o `"PISO_ALTO"` |
| `cercaDeArroyo` | `Boolean` | `true` si vive cerca de arroyo o zona anegable |
| `cantidadAdultos` | `Int` | Opcional (default `0`) |
| `cantidadNinos` | `Int` | Opcional (default `0`) |
| `cantidadMovilidadReducida` | `Int` | Personas mayores o con movilidad reducida (default `0`) |
| `cantidadMascotas` | `Int` | Opcional (default `0`) |
| `hayElectrodependientes` | `Boolean` | Indica si hay personas electrodependientes en el hogar (default `false`) |
| `medicamentosCriticos` | `String` | Lista separada por `"\n"` o `","` (default `""`) |

> **Modelo de dominio correspondiente (`domain/modelo/PerfilHogar.kt`):** replica los mismos campos en español sin anotaciones de Room, incluyendo `hayElectrodependientes: Boolean = false`, `tipoVivienda: TipoVivienda` (`PLANTA_BAJA`, `PISO_ALTO`) y `medicamentosCriticos: List<String>`.

#### 2. `CacheClimaEntidad` — tabla `cache_clima` (registro único `id = 1`)
| Campo Kotlin | Columna / Tipo | Descripción |
| :--- | :--- | :--- |
| `id` | `Int` (PK, valor fijo `1`) | Última estimación climática persistida |
| `nombreLocalidad` | `String` | Localidad asociada a la caché |
| `lluviaHoyMm` | `Double` | Precipitación acumulada hoy (mm) |
| `diaTipicoMm` | `Double` | Promedio histórico diario del mes (mm) |
| `mesHistoricoCalculado` | `Int` | Mes calendario (`1..12`, o `0` si aún no se calculó) del histórico cacheado |
| `intensidadMaximaHorariaMmH` | `Double` | Intensidad máxima horaria prevista (mm/h) |
| `rafagasVientoKmH` | `Double` | Ráfagas máximas estimadas (km/h) |
| `temperaturaActualC` | `Double` | Temperatura actual (°C) |
| `nivelAlertaCalculado` | `String` | `"BAJO"`, `"MODERADO"` o `"ALTO"` |
| `nivelAlertaManual` | `String?` | `null` (automático) o `"BAJO"`/`"MODERADO"`/`"ALTO"` |
| `fechaActualizacionEpochMs` | `Long` | Timestamp en milisegundos de la última actualización exitosa |

#### 3. `ProgresoSimuladorEntidad` — tabla `progreso_simulador`
| Campo Kotlin | Columna / Tipo | Descripción |
| :--- | :--- | :--- |
| `escenarioId` | `String` (PK) | Identificador estable del escenario (ej. `"sim_01"`) |
| `opcionSeleccionadaId` | `String` | Opción elegida por el usuario |
| `fueDecisionSegura` | `Boolean` | `true` si la última elección fue la conducta segura |
| `fechaCompletadoEpochMs` | `Long` | Momento del registro |

#### 4. `ProgresoTriviaEntidad` — tabla `progreso_trivia`
| Campo Kotlin | Columna / Tipo | Descripción |
| :--- | :--- | :--- |
| `preguntaId` | `String` (PK) | Identificador estable de la pregunta (ej. `"triv_01"`) |
| `opcionSeleccionadaIndice` | `Int` | Índice de la opción respondida |
| `esCorrecta` | `Boolean` | `true` si acertó la respuesta |
| `fechaRespondidaEpochMs` | `Long` | Momento de la respuesta |

### 3.2 Contratos de DAOs
- `PerfilHogarDao`: `observarPerfil(): Flow<PerfilHogarEntidad?>`, `obtenerPerfilActual(): PerfilHogarEntidad?`, `guardarPerfil(entidad: PerfilHogarEntidad)`.
- `CacheClimaDao`: `observarCacheClima(): Flow<CacheClimaEntidad?>`, `obtenerCacheActual(): CacheClimaEntidad?`, `guardarCacheClima(entidad: CacheClimaEntidad)`, `actualizarNivelManual(nivelManual: String?)`.
- `GamificacionDao`: `observarProgresoSimulador(): Flow<List<ProgresoSimuladorEntidad>>`, `guardarProgresoSimulador(entidad: ProgresoSimuladorEntidad)`, `reiniciarProgresoSimulador()`, `observarProgresoTrivias(): Flow<List<ProgresoTriviaEntidad>>`, `guardarProgresoTrivia(entidad: ProgresoTriviaEntidad)`, `reiniciarProgresoTrivias()`.

---

## 4. Reglas de Gamificación (`"Aprender"`) y Criterio de Casos de Uso

El contenido base de las 3 subsecciones vive precargado localmente en un proveedor estático en `data/local/` (100 % offline) y se combina con el progreso persistido en Room.

### 4.1 Estructura de Datos en `domain/`

1. **Infografías `"El Niño"` (`InfografiaElNino`):**
   - `id: String`, `orden: Int`, `titulo: String`, `subtitulo: String`, `descripcion: String`, `datoClave: String`.
   - **Contenido mínimo (5 tarjetas):**
     1. *¿Qué es "El Niño"?* (calentamiento del Pacífico ecuatorial y ciclo ENOS).
     2. *¿Por qué llueve más en Buenos Aires?* (desplazamiento de humedad hacia la región pampeana).
     3. *Suelo saturado y cuencas llanas* (drenaje lento y desborde de arroyos urbanos).
     4. *¿Qué significan los milímetros (mm)?* (traducción práctica de 15 mm vs. 45 mm en 24 h).
     5. *Estimaciones vs. Alertas oficiales* (cómo complementar Open-Meteo con SMN y Defensa Civil).

2. **Simulador `"¿Qué harías si...?"` (`EscenarioSimulador` y `OpcionSimulador`):**
   - `EscenarioSimulador(id: String, contexto: ContextoSimulador, situacion: String, opciones: List<OpcionSimulador>)`
     donde `ContextoSimulador` = `HOGAR`, `VIA_PUBLICA`, `VEHICULO`.
   - `OpcionSimulador(id: String, texto: String, esSegura: Boolean, devolucion: String)`.
   - **Contenido mínimo (5 escenarios):** ingreso de agua cerca de enchufes en planta baja; calle anegada al conducir; tormenta intensa caminando cerca de un arroyo/cruce bajo nivel; corte de luz en edificio (uso de ascensor vs. escalera); descenso del agua y revisión de instalaciones.
   - **Reglas:** al seleccionar una opción se muestra de inmediato el veredicto (`Decisión segura` / `Decisión peligrosa`) con su explicación y se persiste en `progreso_simulador`. El usuario puede avanzar, navegar entre escenarios o reiniciar el simulador.

3. **Trivias `"Cazadores de Mitos"` (`PreguntaTrivia`):**
   - `PreguntaTrivia(id: String, enunciado: String, opciones: List<String>, indiceRespuestaCorrecta: Int, explicacionInmediata: String)`.
   - **Contenido mínimo (6 preguntas):** mitos frecuentes sobre *"El Niño"* (ej. *"Solo dura un fin de semana"*), circulación vehicular en calles inundadas (*"Si el auto es alto puede cruzar"*), seguridad eléctrica con pies mojados, agua de red vs. agua de lluvia/inundación, uso de ascensores y carácter orientativo de las apps climáticas.
   - **Reglas:** devolución inmediata al responder (correcta/incorrecta + explicación), guardado inmediato en `progreso_trivia`, resumen de avance (`X/N respondidas · Y aciertos`) y opción para reiniciar.

### 4.2 Criterio Pragmático de Casos de Uso (Regla `GEMINI.md`)

Para evitar clases triviales (*pass-through*):
- **SÍ se crean Casos de Uso en `domain/`:**
  - `CalcularNivelAlertaCasoDeUso`: encapsula los umbrales numéricos y precedencia del semáforo de peligrosidad (lógica de negocio pura y reutilizable).
  - `EvaluarAnomaliaLluviaCasoDeUso` *(o función pura dentro del dominio climático)*: calcula la diferencia y mensaje explicativo entre `"Lluvia hoy"` y `"Día típico"`.
  - `GenerarRecomendacionContextualCasoDeUso`: combina el `NivelAlerta` efectivo con el `PerfilHogar` (vivienda, cercanía a arroyos, movilidad reducida, electrodependencia y medicamentos críticos) para producir el resumen de contexto y **1 recomendación breve** priorizada por riesgo para la tarjeta `"Contexto del hogar"` en `"Mi Zona"`.
- **NO se crean Casos de Uso (el `ViewModel` invoca directamente la interfaz del `Repositorio`):**
  - Leer/guardar `PerfilHogar`, buscar localidades en Geocoding API, disparar actualización de clima en `ClimaRepositorio`, fijar `nivelAlertaManual`, leer contenido estático de `"Aprender"` y guardar/reiniciar respuestas en `GamificacionRepositorio`.
