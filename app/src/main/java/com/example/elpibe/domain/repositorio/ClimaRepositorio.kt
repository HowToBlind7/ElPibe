package com.example.elpibe.domain.repositorio

import com.example.elpibe.domain.modelo.DatosClima
import com.example.elpibe.domain.modelo.NivelAlerta
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de consulta climatica, cache local y control manual offline del semaforo.
 */
interface ClimaRepositorio {
    fun observarDatosClima(): Flow<DatosClima?>
    suspend fun actualizarClima(
        nombreLocalidad: String,
        latitud: Double,
        longitud: Double
    ): Result<DatosClima>
    suspend fun establecerNivelAlertaManual(nivelManual: NivelAlerta?): Result<Unit>
}
