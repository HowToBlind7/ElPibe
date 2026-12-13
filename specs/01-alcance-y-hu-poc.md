# 01 — Alcance y Historias de Usuario de la PoC (El Pibe)

Especificación funcional del **2do entregable (PoC)** del TFI *"El Niño llega a casa"* (Laboratorio de Software — UNLP), recortada del diseño general ([entrega-1.md](../entrega-1.md)) para cumplir estrictamente el alcance obligatorio de un **grupo de 2 integrantes** definido por la cátedra.

---

## 1. Alcance Incluido en la PoC (Grupo de 2 Integrantes)

La PoC demuestra la viabilidad técnica completa con arquitectura de 3 capas (`ui -> domain -> data`), persistencia local con **Room** como única fuente de verdad (SSOT), consumo real de **Open-Meteo** con Retrofit/Gson y UI en **Jetpack Compose + Material 3**, cubriendo los tres módulos exigidos:

### 1.1 Módulo Configuración (`PantallaOnboarding` + edición desde `"Mi Zona"`)
- **Acceso a la ubicación (obligatorio y bloqueante):**
  - Solicitud de ubicación aproximada (`ACCESS_COARSE_LOCATION`) con explicación previa de privacidad, o búsqueda y selección manual de localidad mediante la API de Geocoding de Open-Meteo.
- **Características estructurales de la vivienda (obligatorio y bloqueante):**
  - Altura de la vivienda (*Planta baja* / *Piso alto*) y cercanía a arroyos o zonas anegables (*Sí / No*).
- **Salud y vulnerabilidades del hogar (opcional):**
  - Composición del hogar (adultos, niños, personas mayores o con movilidad reducida y mascotas), indicador de **electrodependencia** en el hogar y lista de medicamentos críticos/crónicos.
- **Cuidado de la privacidad:**
  - Aviso explícito y visible aclarando que no se requiere cuenta ni datos filiatorios y que toda la información se guarda **100 % localmente en el dispositivo (Room)** sin envío a servidores propios.
- **Edición posterior:**
  - Acceso desde el botón **"Editar contexto"** en el encabezado de `"Mi Zona"` para modificar la localidad, la vivienda o completar/actualizar los datos opcionales en cualquier momento.

### 1.2 Módulo Información (`PantallaMiZona`)
- **Datos reales de Open-Meteo (actuales e históricos):**
  - Consulta de condiciones vigentes y pronóstico del día (Weather Forecast API) junto con la serie histórica (Historical Weather API) para exhibir la comparativa **"Lluvia hoy (mm)" vs. "Día típico (mm)"** y evidenciar la anomalía vinculada a *"El Niño"*.
- **Semáforo de peligrosidad accesible y contexto del hogar:**
  - Arco visual preventivo (**Bajo**, **Moderado**, **Alto**) acompañado siempre de **etiqueta textual, ícono semántico y mensaje orientativo claro** (sin depender únicamente del color).
  - Tarjeta compacta **"Contexto del hogar"** que resume las características y vulnerabilidades configuradas (ej. *Planta baja · Cerca de arroyo · Electrodependencia*) junto con **1 recomendación breve** adaptada al nivel actual del semáforo y al perfil guardado (sin implementar listas de tareas ni `"Mi plan"`).
- **Selector manual offline de estado:**
  - Control en `"Mi Zona"` que permite conmutar manualmente entre *Bajo*, *Moderado* y *Alto* (y volver a *Automático*) ante cortes de conectividad, actualizando el semáforo y el banner superior en toda la app.
- **Resiliencia y caché local (Room):**
  - Persistencia de la última estimación climática con fecha y hora de actualización para operar sin conexión o ante fallos de red sin cierres inesperados.
- **Fuentes oficiales, atribución y descargo:**
  - Botón directo **"Alertas SMN"** (`Intent.ACTION_VIEW` a `https://www.smn.gob.ar/pronostico`).
  - Atribución obligatoria visible: `"Weather data by Open-Meteo.com (Licensed under CC BY 4.0)"`.
  - Descargo explícito aclarando que los datos y el semáforo son estimaciones orientativas y no constituyen un sistema oficial de alerta ni reemplazan al SMN ni a Defensa Civil.

### 1.3 Módulo Gamificación y Sensibilización (`PantallaAprender`)
Navegación interna superior (control segmentado) que alterna **3 subpestañas a pantalla completa**, **100 % offline** y con progreso persistido en **Room**:
1. **Infografías `"El Niño"` (vista activa por defecto):** carrusel deslizable que explica sin tecnicismos qué es el fenómeno de *"El Niño"* y cómo impacta en las lluvias y anegamientos de la Provincia de Buenos Aires.
2. **Simulador `"¿Qué harías si...?"` (Mecánica 1):** cartas interactivas de decisión rápida frente a escenarios cotidianos de inundación (hogar, vía pública y vehículo) con devolución inmediata (*Segura / Peligrosa*).
3. **Trivias `"Cazadores de Mitos"` (Mecánica 2):** preguntas cortas de autoevaluación con explicación inmediata para desarmar creencias erróneas sobre *"El Niño"* y seguridad eléctrica/sanitaria.

> **Cumplimiento de reglas de cátedra:** se superan los mínimos de la sección 4.4 para grupos de 2 integrantes (se implementan todas las configuraciones + 2 mecánicas de gamificación) y se cumple la regla de la sección 2.3 de **no implementar únicamente trivias**, respetando además la gamificación responsable (nunca incentiva conductas riesgosas).

---

## 2. FUERA DE ALCANCE EN ESTA PoC

Los siguientes elementos del diseño ideal ([entrega-1.md](../entrega-1.md)) quedan **explícitamente excluidos** de la PoC y se reservan para el **3er entregable (Entrega Final)**:

- **Pestaña `"Mi plan"` completa:** subpestañas *Antes / Durante / Después*, checklist contextualizada de misiones preventivas, priorización/ocultamiento de tareas exteriores y el widget **"Escudo del Hogar"** ($0\%$ a $100\%$) en `"Mi Zona"`.
- **Mapas e hidrología fluvial:** librería `osmdroid`, Mapa Hídrico Embebido de La Plata (capas de zonas y puntos críticos viales), botón **"Mapas ADA"**, lógica jurisdiccional de 3 niveles y consumo de Open-Meteo **Flood API** (caudal de arroyos).
- **Inteligencia Artificial (IA):** Generador de Plan Familiar de Contingencia con LLM y Asistente Conversacional RAG (texto y voz).
- **Pestaña `"Ayuda"` y Modo Emergencia con bloqueo:** botones de llamada directa (`103` / `911`), redirección automática al pasar a Estado Alto, tema oscuro de emergencia con bloqueo en `"Durante"`, ocultamiento de la pestaña `"Aprender"` y diálogo `"Salir de la emergencia"`.

---

## 3. Historias de Usuario de la PoC

Re-numeradas desde `HU-POC-01` a partir de las HUs aplicables de [entrega-1.md](../entrega-1.md), ajustadas a este recorte y alineadas con las secciones 4.2 y 4.4 de la cátedra.

### `HU-POC-01`: Configuración inicial de localidad mediante ubicación aproximada (GPS)
- **Módulo:** Configuración | **Prioridad:** Alta | **Origen:** `HU-01`
- **Como** usuario que abre la aplicación por primera vez,
- **Quiero** configurar mi localidad mediante la ubicación aproximada del dispositivo luego de conocer para qué se utiliza el dato,
- **Para** obtener estimaciones climáticas de mi zona de forma rápida sin exponer mi dirección exacta.
- **Criterios de Aceptación:**
  1. Antes de solicitar el permiso de ubicación aproximada (`ACCESS_COARSE_LOCATION`), la pantalla muestra un aviso visible explicando que la ubicación se usa solo a nivel regional para consultar datos climáticos y se almacena localmente en el dispositivo.
  2. El permiso se solicita en tiempo de ejecución desde Compose (`rememberLauncherForActivityResult`) al pulsar el botón **"Usar ubicación aproximada (GPS)"**. Si el usuario acepta y `LocationManager` devuelve coordenadas aproximadas, la app intenta resolver el nombre de la localidad con `Geocoder`; si `Geocoder` falla o no hay red, asigna automáticamente el nombre de respaldo `"Mi ubicación"` conservando las coordenadas válidas para permitir continuar.
  3. Si el usuario rechaza el permiso o el dispositivo no devuelve coordenadas disponibles, se informa de forma clara y se permite usar inmediatamente el buscador manual sin bloquear la app.

### `HU-POC-02`: Selección inicial de localidad mediante buscador manual
- **Módulo:** Configuración | **Prioridad:** Alta | **Origen:** `HU-02`
- **Como** usuario que inicia la aplicación y prefiere no compartir su GPS o no cuenta con señal de ubicación,
- **Quiero** buscar y seleccionar manualmente mi localidad mediante un buscador,
- **Para** completar la configuración inicial y consultar el clima de mi ciudad sin depender de permisos de geolocalización.
- **Criterios de Aceptación:**
  1. El buscador manual permanece siempre accesible en `PantallaOnboarding`, incluso si el usuario rechaza el permiso de ubicación.
  2. Al escribir el nombre de una localidad, la app consulta la Geocoding API de Open-Meteo, muestra coincidencias legibles (*Localidad, Provincia, País*) y guarda las coordenadas elegidas en Room.
  3. Definir una localidad (por GPS o buscador manual) es condición obligatoria bloqueante para habilitar el botón `"Guardar y continuar"`.

### `HU-POC-03`: Configuración obligatoria de características de la vivienda
- **Módulo:** Configuración | **Prioridad:** Alta | **Origen:** `HU-04`
- **Como** usuario que realiza la configuración inicial,
- **Quiero** indicar las características estructurales de mi vivienda (*Planta baja* o *Piso alto*, y si estoy cerca de un arroyo o zona anegable),
- **Para** registrar localmente el contexto edilicio de mi hogar.
- **Criterios de Aceptación:**
  1. El formulario exige seleccionar el tipo de vivienda (`Planta baja` o `Piso alto`) e indicar la cercanía a arroyos o zonas anegables (`Sí` o `No`) como requisito obligatorio bloqueante junto con la localidad.
  2. Al confirmar, los datos se persisten localmente en Room sin requerir registro de cuenta ni envío a servidores externos, y permanecen guardados al reiniciar la app.

### `HU-POC-04`: Registro opcional de salud y vulnerabilidades del hogar con aviso de privacidad
- **Módulo:** Configuración | **Prioridad:** Media | **Origen:** `HU-05`
- **Como** usuario de la aplicación,
- **Quiero** registrar opcionalmente los integrantes del hogar (adultos, niños, personas mayores o con movilidad reducida y mascotas), si hay personas electrodependientes y medicamentos críticos, sabiendo que los datos no salen de mi teléfono,
- **Para** dejar documentadas las vulnerabilidades de mi familia de forma privada y sin demorar el inicio de la app.
- **Criterios de Aceptación:**
  1. La pantalla exhibe un aviso explícito de privacidad indicando que los datos son opcionales y se almacenan únicamente en el dispositivo local (Room).
  2. Si el usuario completa solo los datos obligatorios (localidad y vivienda), puede finalizar la configuración aunque los contadores de integrantes, el interruptor de electrodependencia y los medicamentos críticos queden en sus valores por defecto o vacíos.
  3. Si el usuario carga integrantes, activa electrodependencia o registra medicamentos críticos, estos se persisten en Room, se recuperan intactos al volver a abrir la edición de contexto y se reflejan en la tarjeta compacta **"Contexto del hogar"** de `"Mi Zona"`.

### `HU-POC-05`: Edición posterior de la localidad y contexto del hogar desde `"Mi Zona"`
- **Módulo:** Configuración | **Prioridad:** Media | **Origen:** `HU-03`, `HU-06`
- **Como** usuario que ya completó la configuración inicial,
- **Quiero** editar mi localidad, características de la vivienda o datos opcionales de vulnerabilidad (integrantes, electrodependencia y medicamentos críticos) desde el encabezado de `"Mi Zona"`,
- **Para** mantener actualizado el perfil de mi hogar o consultar el clima de otra ciudad cuando lo necesite.
- **Criterios de Aceptación:**
  1. El encabezado de `PantallaMiZona` incluye un botón visible **"Editar contexto"** que abre el formulario precargado con los datos almacenados en Room (incluyendo vivienda, integrantes, electrodependencia y medicamentos críticos).
  2. Al guardar cambios en los datos del hogar, Room se actualiza inmediatamente, la tarjeta **"Contexto del hogar"** de `"Mi Zona"` refleja el nuevo perfil y recomendación breve, y la UI vuelve a `"Mi Zona"`.
  3. Si se modificó la localidad, la app dispara automáticamente una nueva consulta a Open-Meteo para actualizar las métricas climáticas y el semáforo de la nueva ubicación.

### `HU-POC-06`: Visualización del Semáforo de Peligrosidad accesible y datos climáticos actuales
- **Módulo:** Información | **Prioridad:** Alta | **Origen:** `HU-07`
- **Como** usuario de la aplicación,
- **Quiero** visualizar en `"Mi Zona"` el semáforo de peligrosidad calculado a partir de Open-Meteo junto con un mensaje claro, atribución y descargo,
- **Para** comprender rápidamente el nivel de riesgo estimado en mi localidad sin depender de tecnicismos ni únicamente de colores.
- **Criterios de Aceptación:**
  1. A partir de los datos de Weather Forecast API de Open-Meteo, el dominio calcula el nivel del semáforo (**Bajo**, **Moderado** o **Alto**) y lo presenta en un arco visual con **color, ícono semántico y etiqueta textual accesible**, acompañado de un mensaje orientativo en lenguaje claro y una tarjeta compacta **"Contexto del hogar"** con 1 recomendación breve acorde al semáforo y a las vulnerabilidades configuradas.
  2. La pantalla exhibe de forma permanente y legible la atribución obligatoria `"Weather data by Open-Meteo.com (Licensed under CC BY 4.0)"` y la aclaración de que las estimaciones son orientativas y no sustituyen alertas oficiales del SMN ni de Defensa Civil.
  3. Cuando el nivel es **Moderado** o **Alto**, se muestra el banner superior de advertencia/peligro en todas las pantallas principales de la PoC (`Mi Zona` y `Aprender`).

### `HU-POC-07`: Comparativa climática histórica (`Lluvia hoy` vs. `Día típico`) y caché offline
- **Módulo:** Información | **Prioridad:** Alta | **Origen:** `HU-07`, `HU-08`
- **Como** usuario de la aplicación,
- **Quiero** comparar la lluvia prevista hoy en milímetros frente al promedio histórico de un día típico de mi localidad y poder consultar el último dato guardado si pierdo conexión,
- **Para** dimensionar la anomalía asociada a *"El Niño"* y no quedar sin información durante cortes de internet.
- **Criterios de Aceptación:**
  1. `PantallaMiZona` muestra dos tarjetas comparativas lado a lado: **"Lluvia hoy (mm)"** (Forecast API) y **"Día típico (mm)"** (promedio calculado con Historical Weather API), junto con un breve resumen textual de la diferencia/anomalía.
  2. Cada consulta exitosa persiste en Room junto con la fecha y hora de actualización, visible en el encabezado de `"Mi Zona"`.
  3. Sin conexión a internet o ante fallo de red, la app no se cierra: muestra la última estimación guardada en Room indicando la fecha/hora de actualización y un aviso discreto de modo sin conexión con opción para reintentar.

### `HU-POC-08`: Selector manual del estado del semáforo en modo sin conexión
- **Módulo:** Información | **Prioridad:** Alta | **Origen:** `HU-12`
- **Como** usuario que atraviesa un corte de internet o quiere probar/ajustar el nivel de alerta manualmente,
- **Quiero** cambiar manualmente el estado del semáforo entre *Bajo*, *Moderado* y *Alto* desde `"Mi Zona"`,
- **Para** adaptar la visualización preventiva y el banner superior de toda la app sin depender de conectividad.
- **Criterios de Aceptación:**
  1. `PantallaMiZona` incluye un selector manual accesible que permite conmutar el estado entre **Bajo**, **Moderado** y **Alto** sin necesidad de conexión a internet.
  2. El cambio manual se persiste en Room, actualiza de inmediato el arco del semáforo y el banner superior global en `PantallaMiZona` y `PantallaAprender`, e indica visiblemente que el estado activo es manual.
  3. El usuario dispone de una acción clara para volver al cálculo automático basado en los datos de Open-Meteo.

### `HU-POC-09`: Acceso directo a alertas oficiales del SMN desde `"Mi Zona"`
- **Módulo:** Información | **Prioridad:** Alta | **Origen:** `HU-09`
- **Como** usuario de la aplicación,
- **Quiero** acceder desde `"Mi Zona"` a las alertas oficiales del Servicio Meteorológico Nacional (SMN),
- **Para** contrastar en cualquier momento las estimaciones orientativas con la fuente oficial nacional.
- **Criterios de Aceptación:**
  1. `PantallaMiZona` muestra de forma permanente y visible el botón **"Alertas SMN"** para cualquier localidad configurada.
  2. Al pulsar el botón, la app lanza un `Intent.ACTION_VIEW` que abre `https://www.smn.gob.ar/pronostico` en el navegador externo del dispositivo.

### `HU-POC-10`: Carrusel de infografías sobre *"El Niño"* por defecto en `"Aprender"`
- **Módulo:** Sensibilización / Gamificación | **Prioridad:** Alta | **Origen:** `HU-16`
- **Como** usuario de la aplicación,
- **Quiero** abrir la pestaña `"Aprender"` y ver por defecto a pantalla completa un carrusel de infografías claras sobre *"El Niño"*,
- **Para** comprender visualmente el fenómeno y su impacto en la Provincia de Buenos Aires incluso sin conexión a internet.
- **Criterios de Aceptación:**
  1. `PantallaAprender` cuenta con un selector interno superior de 3 opciones (**`El Niño`**, **`Simulador`**, **`Trivias`**) que muestra una única subsección a pantalla completa por vez, sin apilarlas.
  2. Cada vez que el usuario ingresa a `"Aprender"`, la subsección **`El Niño`** aparece activa por defecto.
  3. El carrusel presenta al menos 5 tarjetas educativas deslizables en lenguaje accesible y funciona 100 % offline.

### `HU-POC-11`: Entrenamiento en el Simulador `"¿Qué harías si...?"` con progreso persistido
- **Módulo:** Gamificación (Mecánica 1) | **Prioridad:** Alta | **Origen:** `HU-17`
- **Como** usuario de la aplicación,
- **Quiero** resolver escenarios prácticos de decisión en el simulador `"¿Qué harías si...?"` dentro de `"Aprender"` y conservar mi avance en el dispositivo,
- **Para** entrenar respuestas seguras ante inundaciones sin conexión y ver mi progreso acumulado.
- **Criterios de Aceptación:**
  1. Al elegir **`Simulador`** en el selector superior de `"Aprender"`, se muestran a pantalla completa cartas de decisión sobre situaciones reales (hogar, vía pública y vehículo) con opciones claras, operando 100 % offline.
  2. Al seleccionar una opción, se muestra de inmediato una devolución indicando si la decisión es **segura** o **peligrosa** y por qué (sin incentivar jamás conductas riesgosas).
  3. El progreso de escenarios completados y decisiones seguras se persiste en Room y se mantiene intacto tras cerrar y reabrir la aplicación.

### `HU-POC-12`: Resolución de Trivias `"Cazadores de Mitos"` con progreso persistido
- **Módulo:** Gamificación (Mecánica 2) | **Prioridad:** Alta | **Origen:** `HU-18`
- **Como** usuario de la aplicación,
- **Quiero** responder trivias cortas en `"Cazadores de Mitos"` dentro de `"Aprender"` con explicación inmediata y guardado local de mi progreso,
- **Para** desarmar creencias erróneas sobre *"El Niño"* y seguridad eléctrica o sanitaria en cualquier momento sin internet.
- **Criterios de Aceptación:**
  1. Al elegir **`Trivias`** en el selector superior de `"Aprender"`, se muestran preguntas cortas a pantalla completa operando 100 % offline.
  2. Al responder cada pregunta, se indica inmediatamente si la respuesta es correcta o incorrecta junto con una explicación breve del concepto preventivo.
  3. Las respuestas y el puntaje/progreso acumulado se persisten en Room, se recuperan al reiniciar la app y permiten reiniciar las trivias para volver a practicar.
