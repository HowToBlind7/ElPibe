# 03 — Guía de Interfaz y Sistema de Diseño Material 3 (PoC)

Especificación visual y de navegación para implementar la PoC de **El Pibe** en **Jetpack Compose + Material 3**, manteniendo total coherencia con [01-alcance-y-hu-poc.md](01-alcance-y-hu-poc.md), [02-reglas-negocio-y-api.md](02-reglas-negocio-y-api.md) y [GEMINI.md](../GEMINI.md).

---

## 1. Regla Obligatoria de Uso de Mockups (`specs/mockups/`)

- Las capturas de referencia en `specs/mockups/` (`01-onboarding.png`, `02-mi-zona.png`, `04-aprender.png`) representan el **diseño completo ideal** y funcionan **exclusivamente como referencia estética** (paleta cromática, tipografía, espaciados, bordes, tarjetas y jerarquía visual).
- **NO copiar funcionalidades de forma literal:** si un botón, widget, métrica o pestaña aparece en una captura pero figura en la sección **"FUERA DE ALCANCE EN ESTA PoC"** de [01-alcance-y-hu-poc.md](01-alcance-y-hu-poc.md), **debe omitirse por completo**.
- Ante cualquier discrepancia entre un mockup y los documentos de `specs/`, prevalecen siempre las especificaciones de la PoC.

---

## 2. Sistema de Diseño (Material 3)

Definido en `ui/tema/` (`Color.kt`, `Tipografia.kt`, `Formas.kt`, `Tema.kt` exponiendo `TemaElPibe`).

### 2.1 Paleta de Colores

| Rol / Token | Hex | Uso en la PoC |
| :--- | :--- | :--- |
| `FondoPantalla` (`background`) | `#F2F5F9` | Fondo general de todas las pantallas (`Scaffold`) |
| `SuperficieTarjeta` (`surface`) | `#FFFFFF` | Tarjetas, barra inferior y campos de entrada |
| `BordeSutil` (`outlineVariant`) | `#E2E8F0` | Borde `1.dp` de tarjetas, divisores y barra inferior |
| `AzulPrimario` (`primary`) | `#0D47D9` | Botones primarios, ítem activo en píldora y acentos |
| `AcentoSuave` (`primaryContainer`) | `#E8F0FE` | Fondo de píldoras seleccionadas, chips y contenedores suaves |
| `TextoPrincipal` (`onSurface`) | `#0F172A` | Títulos, métricas numéricas y texto de alta jerarquía |
| `TextoSecundario` (`onSurfaceVariant`) | `#475569` | Subtítulos, descripciones, timestamps y textos legales |
| `SemaforoBajo` / Pastel | `#16A34A` / `#DCFCE7` | Estado **Bajo** y devoluciones de decisión **segura** |
| `SemaforoModerado` / Pastel | `#FFC42E` / `#FFF3C4` | Estado **Moderado** y banner global de advertencia (texto oscuro `#0F172A`) |
| `SemaforoAlto` / Pastel | `#D32F2F` / `#FEE2E2` | Estado **Alto**, banner global de peligro y decisión **peligrosa** |

### 2.2 Formas (`Shapes`) y Espaciados
- **Tarjetas principales:** `RoundedCornerShape(16.dp)` a `RoundedCornerShape(24.dp)`, fondo `#FFFFFF`, borde `1.dp` `#E2E8F0`, elevación plana (`0.dp`–`1.dp`).
- **Controles segmentados y botones primarios:** estilo píldora `RoundedCornerShape(50)` con altura mínima táctil de `48.dp`.
- **Márgenes de pantalla:** `padding(horizontal = 16.dp)` y separación vertical de `12.dp` a `16.dp` entre tarjetas.

### 2.3 Tipografía (`Typography`)
- **Título de pantalla:** `titleLarge` / `headlineSmall`, SemiBold/Bold, `#0F172A`.
- **Título de sección / tarjeta:** `titleMedium`, SemiBold, `#0F172A`.
- **Métricas clave (`mm`):** `headlineMedium` / `displaySmall`, Bold, `#0F172A`.
- **Cuerpo legible:** `bodyMedium`, Regular, `#475569` (line-height cómodo para lectura rápida).
- **Etiquetas, badges y pie legal:** `labelMedium` / `labelSmall`, `#475569`.

### 2.4 Componentes Reutilizables Obligatorios (`ui/componentes/`)
1. **`BannerEstadoGlobal`:** cinta superior visible en `PantallaMiZona` y `PantallaAprender` cuando el estado efectivo es **Moderado** (fondo `#FFF3C4`, borde/ícono `#FFC42E`, texto `#0F172A`) o **Alto** (fondo `#FEE2E2`, borde/ícono `#D32F2F`, texto `#7F1D1D`). Incluye ícono semántico y etiqueta `"Manual"` si el estado fue fijado desde el selector offline. No se muestra en estado **Bajo**.
2. **`ArcoSemaforoPreventivo`:** arco semicircular dibujado con `Canvas` de Compose representando el nivel actual (**Bajo**, **Moderado**, **Alto**), acompañado en el centro por **ícono semántico + etiqueta textual grande** (nunca depender solo del color) y debajo por el mensaje orientativo.
3. **`SelectorSegmentadoPildora`:** contenedor tipo píldora (`RoundedCornerShape(50)`) con fondo `#E8F0FE` (o `#FFFFFF` con borde `#E2E8F0`) donde la opción activa resalta en `#0D47D9` con texto `#FFFFFF`. Se reutiliza para: *Planta baja / Piso alto*, selector manual offline (*Bajo / Moderado / Alto*) y subpestañas de `"Aprender"` (*El Niño / Simulador / Trivias*).
4. **`BarraNavegacionInferior`:** fondo `#FFFFFF` con borde superior `1.dp` `#E2E8F0` e ítem activo en píldora azul (`#0D47D9` o `#E8F0FE` con contenido `#0D47D9`). En la PoC contiene **únicamente 2 destinos**.

> **Regla Compose (`GEMINI.md`):** cada pantalla y componente principal debe dividir sus bloques en subfunciones `private @Composable` cortas e incluir al menos una función `@Preview` sin parámetros envuelta en `TemaElPibe`.

---

## 3. Mapa de Navegación y Pantalla por Pantalla (PoC)

### 3.1 Grafo de Navegación (`Scaffold` + `NavHost`)
- **Destino inicial:** evaluado reactivamente desde `PerfilHogar` en Room:
  - `onboardingCompletado == false` -> **`RutaOnboarding`** (sin barra inferior).
  - `onboardingCompletado == true` -> **`RutaMiZona`**.
- **Barra de navegación inferior (solo 2 pestañas en la PoC):**
  1. **`Mi Zona`** (`RutaMiZona`)
  2. **`Aprender`** (`RutaAprender`)
- **Edición posterior:** el botón `"Editar contexto"` en `PantallaMiZona` navega a **`RutaEditarContexto`**, que reutiliza el formulario de `PantallaOnboarding` precargado con los datos de Room, sin barra inferior y con un botón superior **"Atrás"** (`Icons.AutoMirrored.Filled.ArrowBack`) para cancelar y volver sin guardar cambios (en el primer `RutaOnboarding` no existe botón de volver).

---

### 3.2 `PantallaOnboarding` (Ref. estética: `specs/mockups/01-onboarding.png`)
*(También utilizada en modo edición como `RutaEditarContexto`)*

- **Conservar en la PoC:**
  1. **Encabezado y aviso de privacidad:** título *"Configurá tu hogar en El Pibe"* (o *"Editar contexto del hogar"* en modo edición) y tarjeta/banner visible aclarando que los datos se guardan **100 % localmente en el dispositivo** y no requieren cuenta.
  2. **Tarjeta 1 — Ubicación (Obligatoria):**
     - Texto breve explicando el uso regional de la ubicación aproximada.
     - Botón píldora **"Usar ubicación aproximada (GPS)"** (solicita `ACCESS_COARSE_LOCATION` con `rememberLauncherForActivityResult` desde Compose).
     - Campo buscador manual de localidades (consulta Geocoding API al escribir y despliega lista seleccionable) + chip confirmando la localidad activa.
  3. **Tarjeta 2 — Características de la vivienda (Obligatoria):**
     - `SelectorSegmentadoPildora`: **`Planta baja`** | **`Piso alto`** (inicia sin selección `null` en el primer Onboarding para garantizar elección explícita según `HU-POC-03`).
     - Control booleano obligatorio: *"¿Vivís cerca de un arroyo o zona anegable?"* (`Sí` / `No`, también inicia en `null` en el primer Onboarding).
  4. **Tarjeta 3 — Integrantes y vulnerabilidades (Opcional):**
     - Contadores compactos (`-` / valor / `+`) para: *Adultos*, *Niños*, *Personas mayores o con movilidad reducida* y *Mascotas*.
     - Interruptor (`Switch`) opcional: **"¿Hay personas electrodependientes en el hogar?"** (apagado por defecto).
  5. **Tarjeta 4 — Medicamentos críticos (Opcional):**
     - Campo de texto con acción para agregar/quitar etiquetas (chips) de medicación esencial (ej. *Insulina*, *Antihipertensivos*).
  6. **Botón inferior fijo tipo píldora:** `"Guardar y continuar"` (o `"Guardar cambios"`), habilitado únicamente cuando se hayan completado localidad y características de la vivienda.

---

### 3.3 `PantallaMiZona` (Ref. estética: `specs/mockups/02-mi-zona.png`)

- **Conservar estrictamente en la PoC (orden vertical con scroll):**
  1. **`BannerEstadoGlobal`:** visible en estado **Moderado** o **Alto**.
  2. **Encabezado de localidad:**
     - Nombre de la localidad y provincia (ej. `La Plata, Buenos Aires`) + fecha y hora de última actualización (`Actualizado: dd/MM HH:mm`).
     - Badge discreto `"Sin conexión — datos guardados"` si la última consulta falló y se muestra caché de Room.
     - Acciones rápidas: botón de actualizar (refresco manual) y botón píldora/secundario **"Editar contexto"**.
  3. **Tarjeta del Semáforo Preventivo y Selector Manual Offline:**
     - `ArcoSemaforoPreventivo` con etiqueta textual, ícono y mensaje orientativo.
     - Sección integrada *"Cambiar estado manualmente (offline)"* con `SelectorSegmentadoPildora` (`Bajo` | `Moderado` | `Alto`) y botón de texto `"Volver a automático"` visible cuando el modo manual esté activo.
  4. **Tarjetas comparativas `"Lluvia hoy"` vs. `"Día típico"`:**
     - Dos tarjetas lado a lado (`Row` con igual peso):
       - Izquierda: **"Lluvia hoy"** con valor destacado en `mm` (ej. `22.4 mm`) e intensidad máxima (`mm/h`).
       - Derecha: **"Día típico"** con promedio histórico en `mm` (ej. `3.1 mm`) para el mes actual.
     - Franja/texto inferior resumiendo la anomalía respecto a un día típico y ráfagas máximas (`km/h`).
  5. **Tarjeta compacta `"Contexto del hogar"`:**
     - Muestra en una línea/chips el resumen del perfil activo (ej. `Planta baja · Cerca de arroyo · Electrodependencia`) y **1 recomendación breve** generada por `GenerarRecomendacionContextualCasoDeUso` acorde al nivel del semáforo y a las vulnerabilidades guardadas (sin incluir checklist ni puntajes).
  6. **Acceso a fuente oficial:**
     - Botón píldora **"Alertas SMN"** (`Intent.ACTION_VIEW` -> `https://www.smn.gob.ar/pronostico`).
  7. **Pie legal obligatorio:**
     - Atribución visible: `"Weather data by Open-Meteo.com (Licensed under CC BY 4.0)"`.
     - Descargo: *"Estimaciones orientativas no oficiales. No reemplazan al SMN ni a Defensa Civil."*
- **Estados de UI obligatorios:**
  - `estaCargando == true`: indicador de progreso lineal/circular sin ocultar datos cacheados si ya existen.
  - Sin caché y sin red: tarjeta de estado vacío/error claro con botón píldora `"Reintentar"`.
- **OMITIR EXPLÍCITAMENTE (aunque aparezcan en `02-mi-zona.png`):**
  - Widget **"Escudo del Hogar"** ($0\%$–$100\%$).
  - Indicador de **caudal de arroyos** (Flood API fuera de la PoC).
  - Botón **"Mapas ADA" / "Mapa Hídrico"**.
  - Pestañas **"Mi plan"** y **"Ayuda"** en la barra inferior.

---

### 3.4 `PantallaAprender` (Ref. estética: `specs/mockups/04-aprender.png`)

- **Conservar estrictamente en la PoC:**
  1. **`BannerEstadoGlobal`:** mismo estado reactivo global que en `PantallaMiZona`.
  2. **Encabezado y selector interno en píldora:**
     - `SelectorSegmentadoPildora` fijo en la parte superior con 3 opciones: **`El Niño`** | **`Simulador`** | **`Trivias`**.
     - Al ingresar a la pestaña `"Aprender"`, **`El Niño`** inicia seleccionada por defecto.
  3. **Área de contenido a pantalla completa (una sola subsección activa por vez, nunca apiladas):**
     - **Subsección 1 — `El Niño` (Infografías):**
       - `HorizontalPager` con tarjetas blancas limpias (`RoundedCornerShape(20.dp)`, borde `#E2E8F0`), ícono ilustrativo en contenedor `#E8F0FE`, título, explicación sin tecnicismos y recuadro `"Dato clave"`.
       - Indicador de puntos de página + controles `"Anterior"` / `"Siguiente"`.
     - **Subsección 2 — `Simulador` (`"¿Qué harías si...?"`):**
       - Encabezado con avance persistido (`X de N escenarios · Y decisiones seguras`) y botón `"Reiniciar"`.
       - Tarjeta limpia con chip de contexto (`Hogar` / `Vía pública` / `Vehículo`), descripción de la situación y botones de decisión con alto contraste táctil.
       - Recuadro inmediato de devolución: estilo verde (`#DCFCE7` / `#16A34A` + ícono check) si es **segura**, o rojo (`#FEE2E2` / `#D32F2F` + ícono alerta) si es **peligrosa**, con explicación clara y botón `"Siguiente escenario"`.
     - **Subsección 3 — `Trivias` (`"Cazadores de Mitos"`):**
       - Encabezado con progreso (`Pregunta X de N · Y aciertos`) y botón `"Reiniciar"`.
       - Tarjeta con el mito/enunciado y opciones seleccionables estilo píldora/tarjeta.
       - Bloque de devolución inmediata (correcta/incorrecta + explicación preventiva) y botón píldora `"Siguiente pregunta"`.
- **Barra de navegación inferior:** solo 2 pestañas (`Mi Zona` y `Aprender` activa).
