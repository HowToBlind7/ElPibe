package com.example.elpibe.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.elpibe.domain.modelo.LocalidadSugerida
import com.example.elpibe.domain.modelo.PerfilHogar
import com.example.elpibe.domain.modelo.TipoVivienda
import com.example.elpibe.domain.repositorio.PerfilHogarRepositorio
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Estado inmutable de la pantalla de configuracion inicial y edicion de contexto.
 */
data class OnboardingEstadoUi(
    val esEdicion: Boolean = false,
    val cargandoInicial: Boolean = false,
    val nombreLocalidad: String = "",
    val provincia: String = "",
    val latitud: Double? = null,
    val longitud: Double? = null,
    val usaUbicacionGps: Boolean = false,
    val textoBusqueda: String = "",
    val sugerenciasLocalidad: List<LocalidadSugerida> = emptyList(),
    val buscandoLocalidades: Boolean = false,
    val obteniendoUbicacionGps: Boolean = false,
    val mensajeUbicacion: String? = null,
    val esErrorUbicacion: Boolean = false,
    val tipoVivienda: TipoVivienda? = null,
    val cercaDeArroyo: Boolean? = null,
    val cantidadAdultos: Int = 0,
    val cantidadNinos: Int = 0,
    val cantidadMovilidadReducida: Int = 0,
    val cantidadMascotas: Int = 0,
    val hayElectrodependientes: Boolean = false,
    val textoNuevoMedicamento: String = "",
    val medicamentosCriticos: List<String> = emptyList(),
    val guardando: Boolean = false,
    val mensajeErrorGuardar: String? = null,
    val guardadoExitoso: Boolean = false,
    val cambioLocalidadAlGuardar: Boolean = false
) {
    val tieneLocalidadValida: Boolean
        get() = nombreLocalidad.isNotBlank() && latitud != null && longitud != null

    val etiquetaLocalidadActiva: String
        get() = listOf(nombreLocalidad, provincia)
            .filter { it.isNotBlank() }
            .joinToString(", ")

    val puedeGuardar: Boolean
        get() = tieneLocalidadValida &&
            tipoVivienda != null &&
            cercaDeArroyo != null &&
            !guardando &&
            !cargandoInicial
}

/**
 * ViewModel para Onboarding inicial (HU-POC-01 a HU-POC-04) y edicion de contexto (HU-POC-05).
 */
class OnboardingViewModel(
    private val esEdicion: Boolean,
    private val perfilHogarRepositorio: PerfilHogarRepositorio
) : ViewModel() {

    private val _estado = MutableStateFlow(
        OnboardingEstadoUi(
            esEdicion = esEdicion,
            cargandoInicial = esEdicion
        )
    )
    val estado: StateFlow<OnboardingEstadoUi> = _estado.asStateFlow()

    private var perfilOriginal: PerfilHogar? = null
    private var trabajoBusqueda: Job? = null

    init {
        if (esEdicion) {
            cargarPerfilGuardado()
        }
    }

    private fun cargarPerfilGuardado() {
        viewModelScope.launch {
            val perfil = perfilHogarRepositorio.obtenerPerfilActual()
            perfilOriginal = perfil
            if (perfil != null) {
                _estado.update { actual ->
                    actual.copy(
                        cargandoInicial = false,
                        nombreLocalidad = perfil.nombreLocalidad,
                        provincia = perfil.provincia,
                        latitud = perfil.latitud,
                        longitud = perfil.longitud,
                        usaUbicacionGps = perfil.usaUbicacionGps,
                        textoBusqueda = perfil.nombreLocalidad,
                        tipoVivienda = perfil.tipoVivienda,
                        cercaDeArroyo = perfil.cercaDeArroyo,
                        cantidadAdultos = perfil.cantidadAdultos,
                        cantidadNinos = perfil.cantidadNinos,
                        cantidadMovilidadReducida = perfil.cantidadMovilidadReducida,
                        cantidadMascotas = perfil.cantidadMascotas,
                        hayElectrodependientes = perfil.hayElectrodependientes,
                        medicamentosCriticos = perfil.medicamentosCriticos
                    )
                }
            } else {
                _estado.update { it.copy(cargandoInicial = false) }
            }
        }
    }

    fun alRecibirResultadoPermisoUbicacion(concedido: Boolean) {
        if (!concedido) {
            _estado.update {
                it.copy(
                    obteniendoUbicacionGps = false,
                    mensajeUbicacion = "Permiso denegado. Podés elegir tu ciudad usando el buscador manual.",
                    esErrorUbicacion = true
                )
            }
            return
        }

        trabajoBusqueda?.cancel()
        viewModelScope.launch {
            _estado.update {
                it.copy(
                    obteniendoUbicacionGps = true,
                    buscandoLocalidades = false,
                    sugerenciasLocalidad = emptyList(),
                    mensajeUbicacion = null,
                    esErrorUbicacion = false
                )
            }

            perfilHogarRepositorio.obtenerUbicacionAproximada()
                .onSuccess { detectada ->
                    val etiquetaDetectada = listOf(detectada.nombreLocalidad, detectada.provincia)
                        .filter { it.isNotBlank() }
                        .joinToString(", ")
                    val mensaje = if (detectada.nombreLocalidad == "Mi ubicación") {
                        "Coordenadas aproximadas guardadas como \"Mi ubicación\" (sin resolución de nombre)."
                    } else {
                        "Ubicación aproximada detectada: $etiquetaDetectada"
                    }

                    _estado.update {
                        it.copy(
                            obteniendoUbicacionGps = false,
                            nombreLocalidad = detectada.nombreLocalidad,
                            provincia = detectada.provincia,
                            latitud = detectada.latitud,
                            longitud = detectada.longitud,
                            usaUbicacionGps = true,
                            textoBusqueda = detectada.nombreLocalidad,
                            sugerenciasLocalidad = emptyList(),
                            mensajeUbicacion = mensaje,
                            esErrorUbicacion = false
                        )
                    }
                }
                .onFailure {
                    _estado.update {
                        it.copy(
                            obteniendoUbicacionGps = false,
                            mensajeUbicacion = "No pudimos obtener tu ubicación aproximada. Usá el buscador manual.",
                            esErrorUbicacion = true
                        )
                    }
                }
        }
    }

    fun alCambiarTextoBusqueda(nuevoTexto: String) {
        _estado.update {
            it.copy(
                textoBusqueda = nuevoTexto,
                mensajeUbicacion = if (it.esErrorUbicacion) null else it.mensajeUbicacion,
                esErrorUbicacion = false
            )
        }

        trabajoBusqueda?.cancel()
        val consulta = nuevoTexto.trim()
        if (consulta.length < LONGITUD_MINIMA_BUSQUEDA) {
            _estado.update {
                it.copy(
                    buscandoLocalidades = false,
                    sugerenciasLocalidad = emptyList()
                )
            }
            return
        }

        trabajoBusqueda = viewModelScope.launch {
            delay(DEBOUNCE_BUSQUEDA_MS)
            _estado.update { it.copy(buscandoLocalidades = true) }

            perfilHogarRepositorio.buscarLocalidades(consulta)
                .onSuccess { sugerencias ->
                    _estado.update {
                        it.copy(
                            buscandoLocalidades = false,
                            sugerenciasLocalidad = sugerencias,
                            mensajeUbicacion = if (sugerencias.isEmpty()) {
                                "No encontramos coincidencias para \"$consulta\"."
                            } else {
                                null
                            },
                            esErrorUbicacion = false
                        )
                    }
                }
                .onFailure {
                    _estado.update {
                        it.copy(
                            buscandoLocalidades = false,
                            sugerenciasLocalidad = emptyList(),
                            mensajeUbicacion = "Sin conexión para buscar localidades. Verificá tu internet o intentá de nuevo.",
                            esErrorUbicacion = true
                        )
                    }
                }
        }
    }

    fun alSeleccionarLocalidad(localidad: LocalidadSugerida) {
        trabajoBusqueda?.cancel()
        _estado.update {
            it.copy(
                nombreLocalidad = localidad.nombre,
                provincia = localidad.provincia,
                latitud = localidad.latitud,
                longitud = localidad.longitud,
                usaUbicacionGps = false,
                textoBusqueda = localidad.nombre,
                sugerenciasLocalidad = emptyList(),
                buscandoLocalidades = false,
                mensajeUbicacion = null,
                esErrorUbicacion = false
            )
        }
    }

    fun alSeleccionarTipoVivienda(tipo: TipoVivienda) {
        _estado.update { it.copy(tipoVivienda = tipo) }
    }

    fun alSeleccionarCercaDeArroyo(cerca: Boolean) {
        _estado.update { it.copy(cercaDeArroyo = cerca) }
    }

    fun alCambiarAdultos(delta: Int) {
        _estado.update {
            it.copy(cantidadAdultos = (it.cantidadAdultos + delta).coerceIn(0, MAXIMO_INTEGRANTES))
        }
    }

    fun alCambiarNinos(delta: Int) {
        _estado.update {
            it.copy(cantidadNinos = (it.cantidadNinos + delta).coerceIn(0, MAXIMO_INTEGRANTES))
        }
    }

    fun alCambiarMovilidadReducida(delta: Int) {
        _estado.update {
            it.copy(
                cantidadMovilidadReducida = (it.cantidadMovilidadReducida + delta)
                    .coerceIn(0, MAXIMO_INTEGRANTES)
            )
        }
    }

    fun alCambiarMascotas(delta: Int) {
        _estado.update {
            it.copy(cantidadMascotas = (it.cantidadMascotas + delta).coerceIn(0, MAXIMO_INTEGRANTES))
        }
    }

    fun alCambiarElectrodependientes(activo: Boolean) {
        _estado.update { it.copy(hayElectrodependientes = activo) }
    }

    fun alCambiarTextoNuevoMedicamento(texto: String) {
        _estado.update { it.copy(textoNuevoMedicamento = texto) }
    }

    fun alAgregarMedicamento() {
        val actual = _estado.value
        val limpio = actual.textoNuevoMedicamento.trim()
        if (limpio.isEmpty()) return

        val yaExiste = actual.medicamentosCriticos.any { it.equals(limpio, ignoreCase = true) }
        _estado.update {
            it.copy(
                medicamentosCriticos = if (yaExiste) {
                    it.medicamentosCriticos
                } else {
                    it.medicamentosCriticos + limpio
                },
                textoNuevoMedicamento = ""
            )
        }
    }

    fun alEliminarMedicamento(medicamento: String) {
        _estado.update {
            it.copy(
                medicamentosCriticos = it.medicamentosCriticos.filterNot { item -> item == medicamento }
            )
        }
    }

    fun alGuardarPerfil() {
        val actual = _estado.value
        val latitud = actual.latitud ?: return
        val longitud = actual.longitud ?: return
        val tipoVivienda = actual.tipoVivienda ?: return
        val cercaDeArroyo = actual.cercaDeArroyo ?: return

        if (!actual.puedeGuardar) return

        val medicamentoPendiente = actual.textoNuevoMedicamento.trim()
        val listaMedicamentosFinal = if (
            medicamentoPendiente.isNotEmpty() &&
            actual.medicamentosCriticos.none { it.equals(medicamentoPendiente, ignoreCase = true) }
        ) {
            actual.medicamentosCriticos + medicamentoPendiente
        } else {
            actual.medicamentosCriticos
        }

        val nuevoPerfil = PerfilHogar(
            onboardingCompletado = true,
            nombreLocalidad = actual.nombreLocalidad.trim(),
            provincia = actual.provincia.trim(),
            latitud = latitud,
            longitud = longitud,
            usaUbicacionGps = actual.usaUbicacionGps,
            tipoVivienda = tipoVivienda,
            cercaDeArroyo = cercaDeArroyo,
            cantidadAdultos = actual.cantidadAdultos,
            cantidadNinos = actual.cantidadNinos,
            cantidadMovilidadReducida = actual.cantidadMovilidadReducida,
            cantidadMascotas = actual.cantidadMascotas,
            hayElectrodependientes = actual.hayElectrodependientes,
            medicamentosCriticos = listaMedicamentosFinal
        )

        val cambioLocalidad = perfilOriginal == null ||
            !perfilOriginal!!.nombreLocalidad.equals(nuevoPerfil.nombreLocalidad, ignoreCase = true) ||
            perfilOriginal!!.latitud != nuevoPerfil.latitud ||
            perfilOriginal!!.longitud != nuevoPerfil.longitud

        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, mensajeErrorGuardar = null) }

            perfilHogarRepositorio.guardarPerfil(nuevoPerfil)
                .onSuccess {
                    _estado.update {
                        it.copy(
                            guardando = false,
                            textoNuevoMedicamento = "",
                            medicamentosCriticos = listaMedicamentosFinal,
                            guardadoExitoso = true,
                            cambioLocalidadAlGuardar = cambioLocalidad
                        )
                    }
                }
                .onFailure {
                    _estado.update {
                        it.copy(
                            guardando = false,
                            mensajeErrorGuardar = "No pudimos guardar tu configuración. Intentá nuevamente."
                        )
                    }
                }
        }
    }

    fun alConsumirGuardadoExitoso() {
        _estado.update {
            it.copy(
                guardadoExitoso = false,
                cambioLocalidadAlGuardar = false
            )
        }
    }

    companion object {
        private const val LONGITUD_MINIMA_BUSQUEDA = 2
        private const val DEBOUNCE_BUSQUEDA_MS = 350L
        private const val MAXIMO_INTEGRANTES = 20

        fun factory(
            esEdicion: Boolean,
            perfilHogarRepositorio: PerfilHogarRepositorio
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                OnboardingViewModel(
                    esEdicion = esEdicion,
                    perfilHogarRepositorio = perfilHogarRepositorio
                )
            }
        }
    }
}
