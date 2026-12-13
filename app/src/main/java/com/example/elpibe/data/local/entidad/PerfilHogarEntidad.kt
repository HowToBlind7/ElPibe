package com.example.elpibe.data.local.entidad

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Registro unico local con la configuracion y vulnerabilidades del hogar.
 */
@Entity(tableName = "perfil_hogar")
data class PerfilHogarEntidad(
    @PrimaryKey
    val id: Int = ID_UNICO,
    val onboardingCompletado: Boolean,
    val nombreLocalidad: String,
    val provincia: String,
    val latitud: Double,
    val longitud: Double,
    val usaUbicacionGps: Boolean,
    val tipoVivienda: String,
    val cercaDeArroyo: Boolean,
    val cantidadAdultos: Int = 0,
    val cantidadNinos: Int = 0,
    val cantidadMovilidadReducida: Int = 0,
    val cantidadMascotas: Int = 0,
    val hayElectrodependientes: Boolean = false,
    val medicamentosCriticos: String = ""
) {
    companion object {
        const val ID_UNICO = 1
    }
}
