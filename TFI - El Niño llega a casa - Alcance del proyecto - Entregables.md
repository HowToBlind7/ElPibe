**Facultad de Informática - UNLP** 

**Cursada 2026** 

# **Laboratorio de Software** 

# **Trabajo Final Integrador  "El Niño llega a casa"** 

# **Alcance del TFI** 

|**Índice**||
|---|---|
|1. Introducción|2|
|2. Módulos y funcionalidades del TFI|2|
|2.1. Información dura, peligrosidad y mapas (sensibilización y datos)|2|
|2.2. Configuración|3|
|2.3. Gamificación|3|
|2.4. Inteligencia Artificial (IA)|4|
|2.5. Persistencia, arquitectura y stack tecnológico|4|
|3. Recomendaciones para el desarrollo|4|
|4. PoC: 2do entregable del TFI|5|
|4.1 Fechas importantes|5|
|4.2 Funcionalidad a desarrollar para la PoC|5|
|4.3 Arquitectura y stack tecnológico|5|
|4.4 ¿Qué funcionalidad debe implementar cada grupo?|6|
|5. Criterios de aprobación de la promoción|6|



**Facultad de Informática - UNLP** 

**Cursada 2026** 

# **1.  Introducción** 

En  este  documento  se  establecen:  a)  el **alcance  mínimo  obligatorio  del  proyecto  final** y  qué debe  desarrollar  cada  grupo  en  la  aplicación  móvil  nativa  para  Android  (en  Kotlin);  b)  la **arquitectura  de  la  app** y  el **stack  tecnológico** a  utilizar  y,  c)  los **criterios  de  aprobación** de  la cursada y de promoción (final), junto a las **pautas  de trabajo** para los **entregables** . El  diseño  y  análisis  que  entregó  cada  grupo  es  más  amplio  que  lo  que  se  solicita  desarrollar  e implementar.  El  alcance  definido  aquí  establece  la **funcionalidad** (mínima)  que  debe  estar implementada  y  funcionando  en  la  entrega  de  la **PoC** (2do  entregable  del  TFI),  en  la **entrega final** (3er entregable del TFI) y la arquitectura de  la app y el stack tecnológico. 

# **2.  Módulos y funcionalidades del TFI** 

## **2.1. Información dura, peligrosidad y mapas (sensibilización y datos)** 

- **Explicación  del  fenómeno:** contenidos  claros  y  accesibles  sobre  qué  es  "El  Niño",  cómo funciona  y  por  qué  impacta  en  la  provincia  de  Buenos  Aires  (exceso  de  lluvias, anegamientos,  crecidas  de  ríos,  etc.),  evitando  tecnicismos  innecesarios  y  manteniendo un tono responsable (sin alarmar ni minimizar el riesgo). 

- **Datos  de  Open-Meteo  (actuales  e  históricos):** integración  con  la  API  de  Open-Meteo para  consultar  información  meteorológica,  hídrica  o  climática  relevante,  incluyendo tanto **datos  actuales  del  día** (condiciones  vigentes)  como **datos  históricos** (y/o comparativas  con  registros  pasados)  para  vincular  los  datos  locales  con  el  fenómeno  de "El Niño". 

- **Semáforo  de  peligrosidad:** representación  visual  mediante  un  esquema  de **semáforo** (por  ejemplo:  verde,  amarillo,  rojo)  que  traduzca  los  datos  meteorológicos/hídricos (actuales  e  históricos)  y  el  contexto  local  en  un **nivel  de  peligrosidad  claro  y comprensible** para  el/la  usuario/a,  explicitando  qué  significa  cada  nivel  y  qué  acciones preventivas corresponden. 

- **Mapas  de  zonas  de  riesgo  y  refugios:** integración  de  mapas  interactivos  en  la  aplicación para  visualizar **zonas  de  riesgo  hídrico  /  anegamiento** y  la  ubicación  de **refugios  o centros  de  evacuación** relevantes  para  la  localidad  del  usuario  (pudiendo  apoyarse  en datos  abiertos,  mapas  de  peligrosidad  oficiales  o  conjuntos  de  datos  cargados localmente). 

- **Atribución  y  descargo  de  responsabilidad:** debe  incluirse  de  forma  visible  la  atribución obligatoria  según  la  licencia  de  Open-Meteo  (CC  BY  4.0)  y  la  aclaración  de  que  tanto  los datos  como  el  semáforo  son  estimaciones  orientativas  y  no  constituyen  un  sistema oficial de alerta ni reemplazan al Servicio Meteorológico Nacional o a Defensa Civil. 

**Facultad de Informática - UNLP** 

**Cursada 2026** 

## **2.2. Configuración** 

- **Acceso  a  la  ubicación:** gestión  de  permisos  y  configuración  de  la  ubicación  del  usuario, contemplando  también  los  casos  en  que  no  se  comparta  la  ubicación  o  se  seleccione  una localidad manualmente, resguardando siempre la privacidad. 

- **Datos  personales  y  vulnerabilidades:** configuración  opcional  de  variables  de  contexto  y vulnerabilidad  individual  o  familiar  para  que  las  recomendaciones  y  orientaciones tengan  sentido  práctico  para  quien  las  recibe.  Entre  otros  aspectos,  se  pueden considerar: 

   - **Condiciones  del  entorno  y  vivienda:** tipo  de  vivienda,  cercanía  a  arroyos/zonas bajas o problemas frecuentes de drenaje. 

   - **Salud,  enfermedades  y  discapacidades:** necesidades  funcionales  del  usuario  o de integrantes del hogar, como movilidad reducida, discapacidad visual/auditiva/cognitiva, electrodependencia, enfermedades crónicas o necesidad  de  medicación  continua/refrigerada,  presencia  de  personas  adultas mayores o niñas y niños. 

   - **Cuidado  de  la  privacidad:** estos  datos  deben  ser  opcionales,  justificados  ante el/la  usuario/a  y  almacenados  únicamente  de  forma  local  en  el  dispositivo  (sin envío a servidores externos). 

## **2.3. Gamificación** 

Cada  grupo  debe  implementar  mecánicas  de  gamificación  orientadas  a  la  sensibilización  y  la gestión  responsable  del  riesgo,  evitando  que  el  juego  distraiga  del  objetivo  e  incentive conductas  peligrosas.  En  la  presentación  de  los  diseños  se  plantearon  distintas  alternativas como: 

- Trivias 

- Mascotas 

- Insignias 

- Rachas 

- Minijuegos 

- Casa segura 

- Recompensas 

- Tienda 

**Regla  para  las  estrategias  de  gamificación:** si  el  grupo  elige  implementar  únicamente  trivias, deberá  agregar  al  menos  otra  mecánica  (por  ejemplo:  minijuego)  para  cumplir  con  el  alcance mínimo de gamificación. 

**Facultad de Informática - UNLP** 

**Cursada 2026** 

## **2.4. Inteligencia Artificial (IA)** 

Se  debe  incorporar  al  menos  una  funcionalidad  basada  en  IA  de  acuerdo  con  el  propósito  de  la aplicación. Entre las opciones planteadas en las presentaciones, se encuentran: 

- **Chatbot:** asistente  para  orientar  y  responder  consultas  frecuentes  sobre  "El  Niño", prevención o qué hacer ante distintos escenarios de riesgo. 

- **Predicción  /  análisis:** interpretación  o  estimación  asistida  a  partir  de  datos meteorológicos/históricos y contexto del usuario. 

- **"Elige  tu  propia  aventura":** escenarios  interactivos  de  toma  de  decisiones  para  entrenar conductas seguras antes, durante y después de un evento hídrico. 

## **2.5. Persistencia, arquitectura y stack tecnológico** 

- **Sin  servidor  central  propio :** la  solución  no  requiere  desarrollar  ni  desplegar  un backend/servidor propio. 

- **Persistencia  local  con  Room:** la  información  local  de  la  aplicación  (configuración, perfil/vulnerabilidades,  progreso  de  gamificación,  datos  de  refugios/zonas  de  riesgo  o caché  necesaria  para  operar  ante  fallos  o  falta  de  conectividad)  debe  persistirse localmente utilizando Room. 

- **Arquitectura  de  la  aplicación  móvil  en  capas  y  uso  de  los  patrones  enseñados  en  la materia:** consultar última clase teórica. 

- **Stack tecnológico establecido en la materia:** consultar  última clase teórica. 

# **3.  Recomendaciones para el desarrollo** 

- **Accesibilidad  en  el  semáforo  y  mapas:** acompañar  los  colores  del  semáforo  con etiquetas  textuales  e  íconos  claros  (para  garantizar  accesibilidad  ante  daltonismo  o discapacidad  visual)  y  prever  alternativas  de  visualización  o  listado  de  refugios  si  el  mapa no puede cargarse sin conexión. 

- **Resiliencia  y  manejo  de  fallos:** contemplar  estados  sin  conectividad,  falta  de  permisos de  ubicación  o  datos  incompletos  de  la  API  mediante  el  uso  de  Room,  comunicando  con claridad la incertidumbre de las estimaciones. 

- **Coherencia  de  las  recomendaciones:** asegurar  que  las  orientaciones  cubran  momentos concretos  (antes,  durante  y  después  de  un  evento)  y  se  adapten  al  nivel  del  semáforo,  al perfil y a las vulnerabilidades configuradas por el usuario. 

- **Incluir  fuentes  oficiales:** incluir  enlaces  o  referencias  claras  hacia  organismos  oficiales, como los que se describen a continuación. 

   - Servicio Meteorológico Nacional (SMN): <u>https://www.smn.gob.ar/pronostico</u> 

   - PRONO_UNLP: 

      - <u>https://www.fcaglp.unlp.edu.ar/index.php/pronostico-del-tiempo/</u> 

**Facultad de Informática - UNLP** 

**Cursada 2026** 

- Plan de Reducción del Riesgo por Inundaciones de La Plata: <u>https://riesgolaplata.org/</u> 

- Guía de la UNLP: <u>https://unlp.edu.ar/wp-content/uploads/2026/11/El-Nino-Documento-base.pdf</u> 

- Números de teléfonos: 

   - 911 - Emergencias 

   - 107 - SAME (médico) 

   - 103 - Defensa Civil 

   - 100 - Bomberos 

# **4.  PoC: 2do entregable del TFI** 

La  PoC  es  una  versión  simplificada  de  la  app  móvil  que  se  usará  para  demostrar  la viabilidad técnica de la misma. 

Las  y  los  estudiantes  que  aprueben  la  PoC  junto  con  las  3  evaluaciones  previas, aprobarán  la  cursada.  Para  aprobar  la  cursada  se  debe  obtener  al  menos  4  puntos  en cada una de estas evaluaciones. 

## **4.1 Fechas importantes** 

Fecha de entrega y coloquio -desdoblada-: 16 de diciembre y 3 de febrero de 2027. 

## **4.2 Funcionalidad a desarrollar para la PoC** 

● **Módulo: Información dura, peligrosidad y mapas (sensibilización y datos)** 

○ Consulta y visualización de datos de Open-Meteo (actuales e históricos) 

## ● **Módulo: Configuración** 

○ Acceso a la ubicación. 

   - Datos personales y vulnerabilidades. 

   - Condiciones del entorno y vivienda. 

   - Salud, enfermedades y discapacidades 

   - Cuidado de la privacidad 

- **Módulo: Gamificación** 

## **4.3 Arquitectura y stack tecnológico** 

La arquitectura de la PoC y el stack tecnológico usado debe respetar la separación en capas propuesta por la cátedra como arquitectura de la app móvil. 

**Facultad de Informática - UNLP** 

**Cursada 2026** 

## **4.4 ¿Qué funcionalidad debe implementar cada grupo?** 

|**Cantidad de**|**Funcionalidades a desarrollar**|
|---|---|
|**integrantes**||
|3 integrantes|**Información**: consulta y visualización de datos de  Open-Meteo (actuales e históricos)<br>**Configuración**: todas las funcionalidades<br>**Gamificación**: al menos 2 mecánicas|
|2 integrantes|**Información**: consulta y visualización de datos de  Open-Meteo (actuales e históricos)<br>**Configuración**: al menos 2 configuraciones<br>**Gamificación**: al menos 1 mecánica|
|1 integrante|**Información**: consulta y visualización de datos de  Open-Meteo (actuales e históricos)<br>**Configuración**: al menos una configuración|



# **5.  Criterios de aprobación de la promoción** 

Para promocionar la materia (no rendir final) es necesario obtener al menos 6 puntos de promedio entre las siguientes evaluaciones y al menos 4 puntos en cada una de ellas: 

- Los 2 parciales individuales. 

- El 1er entregable del TFI: análisis, diseño y presentación. 

- El 2do entregable del TFI: PoC. 

- El  3er  entregable  del  TFI:  app  móvil  completa  y  visada  por  el  docente  que  tutorea el grupo. 

- El 4to entregable del TFI: presentación del proyecto. 

El 3er y 4to entregable se realizan entre febrero y marzo de 2027. 

