package com.example.elpibe.data.mapper

import com.example.elpibe.data.local.entidad.PerfilHogarEntidad
import com.example.elpibe.data.remote.dto.ResultadoGeocodingDto
import com.example.elpibe.domain.modelo.LocalidadSugerida
import com.example.elpibe.domain.modelo.PerfilHogar
import com.example.elpibe.domain.modelo.TipoVivienda

private const val SEPARADOR_MEDICAMENTOS = "\n"

fun PerfilHogarEntidad.aDominio(): PerfilHogar = PerfilHogar(
    onboardingCompletado = onboardingCompletado,
    nombreLocalidad = nombreLocalidad,
    provincia = provincia,
    latitud = latitud,
    longitud = longitud,
    usaUbicacionGps = usaUbicacionGps,
    tipoVivienda = parsearTipoVivienda(tipoVivienda),
    cercaDeArroyo = cercaDeArroyo,
    cantidadAdultos = cantidadAdultos,
    cantidadNinos = cantidadNinos,
    cantidadMovilidadReducida = cantidadMovilidadReducida,
    cantidadMascotas = cantidadMascotas,
    hayElectrodependientes = hayElectrodependientes,
    medicamentosCriticos = deserializarMedicamentos(medicamentosCriticos)
)

fun PerfilHogar.aEntidad(): PerfilHogarEntidad = PerfilHogarEntidad(
    id = PerfilHogarEntidad.ID_UNICO,
    onboardingCompletado = onboardingCompletado,
    nombreLocalidad = nombreLocalidad,
    provincia = provincia,
    latitud = latitud,
    longitud = longitud,
    usaUbicacionGps = usaUbicacionGps,
    tipoVivienda = tipoVivienda.name,
    cercaDeArroyo = cercaDeArroyo,
    cantidadAdultos = cantidadAdultos,
    cantidadNinos = cantidadNinos,
    cantidadMovilidadReducida = cantidadMovilidadReducida,
    cantidadMascotas = cantidadMascotas,
    hayElectrodependientes = hayElectrodependientes,
    medicamentosCriticos = medicamentosCriticos
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString(SEPARADOR_MEDICAMENTOS)
)

fun ResultadoGeocodingDto.aDominio(): LocalidadSugerida? {
    val nombreValido = name?.trim().takeUnless { it.isNullOrEmpty() } ?: return null
    val latitudValida = latitude ?: return null
    val longitudValida = longitude ?: return null
    return LocalidadSugerida(
        id = id ?: "${nombreValido}_${latitudValida}_${longitudValida}".hashCode().toLong(),
        nombre = nombreValido,
        provincia = admin1.orEmpty().trim(),
        pais = country.orEmpty().trim(),
        codigoPais = country_code.orEmpty().trim(),
        latitud = latitudValida,
        longitud = longitudValida
    )
}

private fun parsearTipoVivienda(valor: String): TipoVivienda =
    TipoVivienda.entries.firstOrNull { it.name == valor } ?: TipoVivienda.PLANTA_BAJA

private fun deserializarMedicamentos(texto: String): List<String> =
    texto.split(SEPARADOR_MEDICAMENTOS)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
