# GEMINI.md — Reglas de Arquitectura y Desarrollo (TFI Laboratorio de Software — UNLP)

Archivo testigo de cumplimiento obligatorio para todo el desarrollo del proyecto. Ninguna decisión de código puede contradecir estas reglas sin autorización explícita.

---

## 1. Propósito y Flujo de Trabajo (Metodología Specs)

- **Lectura obligatoria previa:** Antes de escribir o modificar código, leé siempre este `GEMINI.md` y los archivos correspondientes dentro de la carpeta `specs/`.
- **Control estricto de dependencias:** No agregues librerías ni dependencias externas que no estén autorizadas en el stack oficial sin pedir confirmación previa.
- **Verificación de compilación:** Ejecutá `./gradlew compileDebugKotlin` tras cada cambio importante para confirmar que el proyecto compila sin errores.

---

## 2. Stack Tecnológico Obligatorio (Estándar de Cátedra)

- **Lenguaje y Build:** Kotlin + Kotlin DSL (`build.gradle.kts`).
- **UI y Navegación:** Jetpack Compose + Material 3 (`MaterialTheme` con `Color`, `Typography` y `Shape`) + Navigation Compose (`Scaffold` + `NavHost`).
- **Estado Reactivo:** `ViewModel` + `StateFlow` / `Flow` (observado en Compose con `collectAsState()`).
- **Persistencia Local:** `Room` (`@Entity`, `@Dao` devolviendo `Flow` para consultas reactivas y funciones `suspend` para escrituras/consultas puntuales, `@Database` singleton construido con `Room.databaseBuilder`).
- **Red y JSON:** `Retrofit` + `Gson` (`GsonConverterFactory`).
- **Concurrencia:** Kotlin Coroutines (`viewModelScope.launch` en UI/ViewModel y `withContext(Dispatchers.IO)` en Repositorios/DataSources).
- **Inyección de Dependencias:** Manual mediante una clase `AppContainer(context: Context)` instanciada en `MainActivity` con `by lazy { AppContainer(applicationContext) }`, respetando estrictamente el orden de construcción:
  `Room -> DataSources -> Repository -> [Casos de Uso cuando correspondan] -> ViewModel` (creados con `viewModelFactory`).
- **Interacciones con el SO:**
  - `Intent` implícitos únicamente para delegar acciones externas: `Intent.ACTION_VIEW` para abrir URLs oficiales y `Intent.ACTION_DIAL` para marcar números de emergencia.
  - Permisos declarados en `AndroidManifest.xml` y solicitados en tiempo de ejecución desde Compose con `rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission())`, disparado desde el evento del botón del usuario (o dentro de un `LaunchedEffect` únicamente cuando corresponda).

---

## 3. Arquitectura Obligatoria (3 Capas Pragmática + MVVM + UDF)

Organizá el código en los paquetes `ui/`, `domain/` y `data/`. En tiempo de ejecución el flujo de llamadas va `ui -> domain -> data`, mientras que a nivel de imports/compilación se respeta la Inversión de Dependencias (`ui -> domain` y `data -> domain`, cableados por `AppContainer`; `domain/` nunca importa `data/` ni `ui/`):

### `ui/` (Capa de IU)
- Contiene `MainActivity` (única Activity heredando de `ComponentActivity` con `setContent`), pantallas `@Composable`, componentes visuales reutilizables, tema Material 3 y `ViewModel`s.
- Las funciones `@Composable` solo observan `StateFlow`, dibujan la interfaz y emiten eventos (callbacks) hacia el `ViewModel`. Nunca acceden a `Room`, `Retrofit` ni repositorios.
- Los `ViewModel`s trabajan siempre con modelos de `domain/` (nunca con DTOs de red ni entidades de Room). Delegan la lógica compleja a Casos de Uso o llaman directamente a la interfaz del `Repositorio` en operaciones simples.

### `domain/` (Capa de Dominio — Uso Pragmático y Criterio de Diseño)
- Debe ser código Kotlin puro e independiente de Android, Room y Retrofit. **Prohibido** importar `android.*`, `androidx.room.*` o `retrofit2.*`.
- **Siempre viven en `domain/`:** los **modelos de dominio** inmutables en español utilizados por toda la app y las **interfaces de los repositorios**.
- **Regla de análisis crítico para Casos de Uso (`CasoDeUso`):** NO modularices innecesariamente ni crees archivos triviales de pocas líneas que solo reenvían una llamada al repositorio (*pass-through*). Aplicá este criterio antes de crear un Caso de Uso:
  - **SÍ crear un Caso de Uso** cuando exista lógica de negocio real (ej.: cálculo de niveles de alerta, evaluación de vulnerabilidades, reglas de gamificación/puntajes), cuando se deban combinar datos de múltiples repositorios o cuando la misma regla se reutilice en más de un `ViewModel`.
  - **NO crear un Caso de Uso** para lecturas directas, CRUD simples o refrescos sin transformación lógica; en esos casos, el `ViewModel` invoca directamente a la interfaz del `Repositorio` (o delega la operación de datos al repositorio).
  - Ante la duda en una funcionalidad nueva, justificá brevemente la decisión de diseño antes de crear clases extra.

### `data/` (Capa de Datos)
- Contiene las implementaciones concretas de los repositorios (único punto de entrada a los datos), Data Sources separados (`LocalDataSource` para Room y `RemoteDataSource` para Retrofit), entidades de Room (`@Entity`), DTOs de red y **mappers** que convierten DTOs/entidades de Room a modelos de `domain/`.

### Principios Obligatorios
- **Única fuente de información (SSOT):** Room es la fuente de verdad local; la UI observa flujos provenientes de Room y las llamadas de red actualizan la base local.
- **Flujo de datos unidireccional (UDF):**
  - El estado baja: `Data -> Domain -> ViewModel (StateFlow inmutable) -> UI`.
  - Los eventos del usuario suben: `UI -> ViewModel -> Domain/Repository -> Data`.
- **Encapsulamiento en `ViewModel`:** Declarar el estado mutable como privado (`private val _estado = MutableStateFlow(...)`) y exponer únicamente `StateFlow` inmutable (`val estado: StateFlow<...> = _estado.asStateFlow()`, o mediante `.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ...)`).

---

## 4. PROHIBIDO — Patrones Desactualizados y Exclusiones

Rechazo absoluto para los siguientes patrones y librerías (no arrastrar código heredado de teorías introductorias):

- **NO usar XML para vistas ni navegación:** prohibido `res/layout/*.xml`, `LinearLayout`, `RelativeLayout`, `GridLayout`, `setContentView()`, `findViewById()`, `ViewBinding` o `DataBinding`.
- **NO usar arquitectura legada de pantallas:** prohibido `Fragments`, `FragmentManager`, `FragmentTransaction`, `AppCompatActivity`, `ActionBar`/`Toolbar` en XML o múltiples Activities para pantallas internas.
- **NO usar `LiveData` ni `Timer`/`TimerTask`:** usar siempre `StateFlow`, `Flow` y corrutinas.
- **NO usar frameworks externos de inyección de dependencias:** prohibido Hilt, Dagger o Koin; usar exclusivamente `AppContainer`.
- **NO usar concurrencia legada de Java:** prohibido `Thread`, `AsyncTask`, `Executors` o `FutureTask`.
- **NO copiar lógica específica de la API del SMN:** ignorar autenticación por tokens (`SmnTokenStore`, `ensureUser`) o manejo de HTTP 204; los consumos de red deben ser limpios para APIs REST públicas (como Open-Meteo).
- **Mapas (OSMDroid) fuera de alcance en la PoC:** no implementar mapas ni agregar la dependencia `osmdroid` en esta etapa. Cuando se habilite en el entregable final, deberá integrarse dentro de Compose mediante `AndroidView` y nunca en un layout XML.

---

## 5. Idioma del Código y Convenciones

### Idioma y Nomenclatura
- **Todo el código propio debe escribirse en español** para distinguir fácilmente lo desarrollado por el equipo de lo perteneciente a Kotlin/Android SDK:
  - Nombres de clases, modelos de dominio, casos de uso, pantallas, funciones, parámetros, variables, tablas/columnas de Room y rutas de navegación en español, **sin tildes ni `ñ` en identificadores** (ej.: `PantallaInicio`, `ClimaViewModel`, `ClimaRepositorio`, `CalcularNivelAlertaCasoDeUso`, `estaCargando`, `nivelAlerta`).
  - Se permite mantener sufijos técnicos estándar de arquitectura cuando aporten claridad: `ViewModel`, `Dao`, `Dto`, `AppContainer`, `MainActivity`.
- **Excepción para DTOs de APIs externas (sin `@SerializedName`):**
  - **NO usar `@SerializedName`** ni alias de Gson.
  - En las clases `*Dto` de `data/`, usar directamente los nombres exactos en inglés que devuelve la API externa (ej.: `temperature_2m`, `precipitation`).
  - El mapper de `data/` traduce inmediatamente esos campos a los modelos de `domain/` en español, garantizando que el resto de la app trabaje 100 % en español.
- **Documentación y logs:** Comentarios, KDoc y mensajes de log en español, breves y claros.

### Convenciones de Compose y Manejo de Errores
- **Previews obligatorias:** Incluir funciones `@Preview` sin parámetros, envueltas en el `MaterialTheme` de la app, para los componentes visuales principales.
- **Composables cortos y modulares:** Dividir bloques visuales extensos en subfunciones `private @Composable`.
- **Resiliencia de estado y red:** Manejar explícitamente estados de carga (`estaCargando`), estados vacíos y errores de red (`Result<T>` con `try/catch` en la capa de datos) para evitar cierres inesperados ante falta de conexión.
