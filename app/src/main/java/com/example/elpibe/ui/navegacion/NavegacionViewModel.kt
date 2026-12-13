package com.example.elpibe.ui.navegacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.elpibe.domain.modelo.PerfilHogar
import com.example.elpibe.domain.repositorio.PerfilHogarRepositorio
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Estado raiz de navegacion observado desde Room para resolver el destino inicial.
 */
data class EstadoNavegacionRaiz(
    val cargandoPerfilInicial: Boolean = true,
    val perfilHogar: PerfilHogar? = null
) {
    val onboardingCompletado: Boolean
        get() = perfilHogar?.onboardingCompletado == true
}

/**
 * ViewModel raiz de navegacion que observa el perfil local en Room (SSOT).
 */
class NavegacionViewModel(
    perfilHogarRepositorio: PerfilHogarRepositorio
) : ViewModel() {

    val estado: StateFlow<EstadoNavegacionRaiz> = perfilHogarRepositorio
        .observarPerfil()
        .map { perfil ->
            EstadoNavegacionRaiz(
                cargandoPerfilInicial = false,
                perfilHogar = perfil
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = EstadoNavegacionRaiz()
        )

    companion object {
        fun factory(
            perfilHogarRepositorio: PerfilHogarRepositorio
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                NavegacionViewModel(perfilHogarRepositorio = perfilHogarRepositorio)
            }
        }
    }
}
