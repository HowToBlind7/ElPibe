package com.example.elpibe.data.local.entidad

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Respuesta persistida por cada pregunta de Trivias "Cazadores de Mitos".
 */
@Entity(tableName = "progreso_trivia")
data class ProgresoTriviaEntidad(
    @PrimaryKey
    val preguntaId: String,
    val opcionSeleccionadaIndice: Int,
    val esCorrecta: Boolean,
    val fechaRespondidaEpochMs: Long
)
