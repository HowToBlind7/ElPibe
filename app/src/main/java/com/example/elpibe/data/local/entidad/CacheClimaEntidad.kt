package com.example.elpibe.data.local.entidad

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Ultima estimacion climatica persistida en Room para operar offline (SSOT).
 */
@Entity(tableName = "cache_clima")
data class CacheClimaEntidad(
    @PrimaryKey
    val id: Int = ID_UNICO,
    val nombreLocalidad: String,
    val lluviaHoyMm: Double,
    val diaTipicoMm: Double,
    val mesHistoricoCalculado: Int = 0,
    val intensidadMaximaHorariaMmH: Double,
    val rafagasVientoKmH: Double,
    val temperaturaActualC: Double,
    val nivelAlertaCalculado: String,
    val nivelAlertaManual: String? = null,
    val fechaActualizacionEpochMs: Long
) {
    companion object {
        const val ID_UNICO = 1
    }
}
