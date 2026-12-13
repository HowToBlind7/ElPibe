package com.example.elpibe.data.local.entidad

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Avance persistido por cada carta resuelta del Simulador "¿Que harias si...?".
 */
@Entity(tableName = "progreso_simulador")
data class ProgresoSimuladorEntidad(
    @PrimaryKey
    val escenarioId: String,
    val opcionSeleccionadaId: String,
    val fueDecisionSegura: Boolean,
    val fechaCompletadoEpochMs: Long
)
