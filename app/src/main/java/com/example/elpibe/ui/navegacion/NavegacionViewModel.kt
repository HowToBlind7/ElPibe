package com.example.elpibe.ui.navegacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.elpibe.domain.modelo.DatosClima
import com.example.elpibe.domain.modelo.PerfilHogar
import com.example.elpibe.domain.repositorio.ClimaRepositorio
import com.example.elpibe.domain.repositorio.PerfilHogarRepositorio
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Estado raiz de navegacion observado desde Room para resolver el destino inicial.
 */
data class EstadoNavegacionRaiz(
    val cargandoPerfilInicial: Boolean = true,
    val perfilHogar: PerfilHogar? = null,
    val datosClima: DatosClima? = null
) {
    val onboardingCompletado: Boolean
        get() = perfilHogar?.onboardingCompletado == true
}

/**
 * ViewModel raiz de navegacion que observa Room (SSOT) y dispara refrescos
 * climaticos cuando cambia la localidad sin cancelarse al cerrar Editar Contexto.
 */
class NavegacionViewModel(
    private val perfilHogarRepositorio: PerfilHogarRepositorio,
    private val climaRepositorio: ClimaRepositorio
) : ViewModel() {

    val estado: StateFlow<EstadoNavegacionRaiz> = combine(
        perfilHogarRepositorio.observarPerfil(),
        climaRepositorio.observarDatosClima()
    ) { perfil, clima ->
        EstadoNavegacionRaiz(
            cargandoPerfilInicial = false,
            perfilHogar = perfil,
            datosClima = clima
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EstadoNavegacionRaiz()
    )

    fun sincronizarClimaParaPerfilActual() {
        viewModelScope.launch {
            val perfil = perfilHogarRepositorio.obtenerPerfilActual() ?: return@launch
            if (perfil.nombreLocalidad.isBlank()) return@launch
            climaRepositorio.actualizarClima(
                nombreLocalidad = perfil.nombreLocalidad,
                latitud = perfil.latitud,
                longitud = perfil.longitud
            )
        }
    }

    companion object {
        fun factory(
            perfilHogarRepositorio: PerfilHogarRepositorio,
            climaRepositorio: ClimaRepositorio
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                NavegacionViewModel(
                    perfilHogarRepositorio = perfilHogarRepositorio,
                    climaRepositorio = climaRepositorio
                )
            }
        }
    }
}
