package com.example.elpibe.ui.onboarding

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.elpibe.domain.modelo.LocalidadSugerida
import com.example.elpibe.domain.modelo.TipoVivienda
import com.example.elpibe.ui.componentes.SelectorSegmentadoPildora
import com.example.elpibe.ui.tema.AcentoSuave
import com.example.elpibe.ui.tema.AzulPrimario
import com.example.elpibe.ui.tema.BlancoPuro
import com.example.elpibe.ui.tema.BordeSutil
import com.example.elpibe.ui.tema.FondoPantalla
import com.example.elpibe.ui.tema.FormaPildora
import com.example.elpibe.ui.tema.SemaforoAlto
import com.example.elpibe.ui.tema.SemaforoBajo
import com.example.elpibe.ui.tema.SemaforoBajoPastel
import com.example.elpibe.ui.tema.SuperficieTarjeta
import com.example.elpibe.ui.tema.TemaElPibe
import com.example.elpibe.ui.tema.TextoPrincipal
import com.example.elpibe.ui.tema.TextoSecundario
import com.example.elpibe.ui.tema.TextoSeguroOscuro

/**
 * Pantalla de configuracion inicial (Onboarding) y edicion posterior de contexto del hogar.
 */
@Composable
fun PantallaOnboarding(
    viewModel: OnboardingViewModel,
    alFinalizarGuardado: (cambioLocalidad: Boolean) -> Unit,
    alVolver: (() -> Unit)? = null
) {
    val estado by viewModel.estado.collectAsState()
    val contexto = LocalContext.current

    val lanzadorPermisoUbicacion = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        viewModel.alRecibirResultadoPermisoUbicacion(concedido)
    }

    LaunchedEffect(estado.guardadoExitoso) {
        if (estado.guardadoExitoso) {
            val cambioLocalidad = estado.cambioLocalidadAlGuardar
            viewModel.alConsumirGuardadoExitoso()
            alFinalizarGuardado(cambioLocalidad)
        }
    }

    ContenidoPantallaOnboarding(
        estado = estado,
        alVolver = alVolver,
        alSolicitarGps = {
            val yaTienePermiso = ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            if (yaTienePermiso) {
                viewModel.alRecibirResultadoPermisoUbicacion(true)
            } else {
                lanzadorPermisoUbicacion.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        },
        alCambiarTextoBusqueda = viewModel::alCambiarTextoBusqueda,
        alSeleccionarLocalidad = viewModel::alSeleccionarLocalidad,
        alSeleccionarTipoVivienda = viewModel::alSeleccionarTipoVivienda,
        alSeleccionarCercaDeArroyo = viewModel::alSeleccionarCercaDeArroyo,
        alCambiarAdultos = viewModel::alCambiarAdultos,
        alCambiarNinos = viewModel::alCambiarNinos,
        alCambiarMovilidadReducida = viewModel::alCambiarMovilidadReducida,
        alCambiarMascotas = viewModel::alCambiarMascotas,
        alCambiarElectrodependientes = viewModel::alCambiarElectrodependientes,
        alCambiarTextoNuevoMedicamento = viewModel::alCambiarTextoNuevoMedicamento,
        alAgregarMedicamento = viewModel::alAgregarMedicamento,
        alEliminarMedicamento = viewModel::alEliminarMedicamento,
        alGuardar = viewModel::alGuardarPerfil
    )
}

@Composable
private fun ContenidoPantallaOnboarding(
    estado: OnboardingEstadoUi,
    alVolver: (() -> Unit)?,
    alSolicitarGps: () -> Unit,
    alCambiarTextoBusqueda: (String) -> Unit,
    alSeleccionarLocalidad: (LocalidadSugerida) -> Unit,
    alSeleccionarTipoVivienda: (TipoVivienda) -> Unit,
    alSeleccionarCercaDeArroyo: (Boolean) -> Unit,
    alCambiarAdultos: (Int) -> Unit,
    alCambiarNinos: (Int) -> Unit,
    alCambiarMovilidadReducida: (Int) -> Unit,
    alCambiarMascotas: (Int) -> Unit,
    alCambiarElectrodependientes: (Boolean) -> Unit,
    alCambiarTextoNuevoMedicamento: (String) -> Unit,
    alAgregarMedicamento: () -> Unit,
    alEliminarMedicamento: (String) -> Unit,
    alGuardar: () -> Unit
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = FondoPantalla,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            BarraInferiorGuardar(
                esEdicion = estado.esEdicion,
                habilitado = estado.puedeGuardar,
                guardando = estado.guardando,
                mensajeError = estado.mensajeErrorGuardar,
                alGuardar = alGuardar
            )
        }
    ) { rellenoInterno ->
        if (estado.cargandoInicial) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(rellenoInterno),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AzulPrimario)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(rellenoInterno)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            EncabezadoOnboarding(
                esEdicion = estado.esEdicion,
                alVolver = alVolver
            )

            BannerPrivacidadLocal()

            TarjetaUbicacion(
                estado = estado,
                alSolicitarGps = alSolicitarGps,
                alCambiarTextoBusqueda = alCambiarTextoBusqueda,
                alSeleccionarLocalidad = alSeleccionarLocalidad
            )

            TarjetaVivienda(
                tipoVivienda = estado.tipoVivienda,
                cercaDeArroyo = estado.cercaDeArroyo,
                alSeleccionarTipoVivienda = alSeleccionarTipoVivienda,
                alSeleccionarCercaDeArroyo = alSeleccionarCercaDeArroyo
            )

            TarjetaIntegrantesYVulnerabilidades(
                adultos = estado.cantidadAdultos,
                ninos = estado.cantidadNinos,
                movilidadReducida = estado.cantidadMovilidadReducida,
                mascotas = estado.cantidadMascotas,
                hayElectrodependientes = estado.hayElectrodependientes,
                alCambiarAdultos = alCambiarAdultos,
                alCambiarNinos = alCambiarNinos,
                alCambiarMovilidadReducida = alCambiarMovilidadReducida,
                alCambiarMascotas = alCambiarMascotas,
                alCambiarElectrodependientes = alCambiarElectrodependientes
            )

            TarjetaMedicamentosCriticos(
                textoNuevo = estado.textoNuevoMedicamento,
                medicamentos = estado.medicamentosCriticos,
                alCambiarTexto = alCambiarTextoNuevoMedicamento,
                alAgregar = alAgregarMedicamento,
                alEliminar = alEliminarMedicamento
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun EncabezadoOnboarding(
    esEdicion: Boolean,
    alVolver: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (esEdicion && alVolver != null) {
            IconButton(
                onClick = alVolver,
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = TextoPrincipal
                )
            }
        }
        Text(
            text = if (esEdicion) "Editar contexto del hogar" else "Configurá tu hogar en El Pibe",
            style = MaterialTheme.typography.headlineSmall,
            color = TextoPrincipal
        )
    }
}

@Composable
private fun BannerPrivacidadLocal() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = AcentoSuave
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Privacidad local",
                tint = AzulPrimario,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Tus datos se guardan solo en este dispositivo (100 % local). No pedimos cuenta ni datos personales.",
                style = MaterialTheme.typography.bodySmall,
                color = TextoPrincipal
            )
        }
    }
}

@Composable
private fun TarjetaUbicacion(
    estado: OnboardingEstadoUi,
    alSolicitarGps: () -> Unit,
    alCambiarTextoBusqueda: (String) -> Unit,
    alSeleccionarLocalidad: (LocalidadSugerida) -> Unit
) {
    TarjetaSeccion {
        TituloSeccionObligatoria(
            prefijo = "1 · Localidad ",
            etiqueta = "(obligatorio)"
        )
        Text(
            text = "Solo se usa a nivel regional para consultar el clima de tu zona sin registrar tu dirección exacta.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario
        )

        Button(
            onClick = alSolicitarGps,
            enabled = !estado.obteniendoUbicacionGps,
            shape = FormaPildora,
            colors = ButtonDefaults.buttonColors(
                containerColor = AzulPrimario,
                contentColor = BlancoPuro
            ),
            contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (estado.obteniendoUbicacionGps) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = BlancoPuro
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Obteniendo ubicación...",
                    style = MaterialTheme.typography.labelLarge
                )
            } else {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Usar ubicación aproximada (GPS)",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        OutlinedTextField(
            value = estado.textoBusqueda,
            onValueChange = alCambiarTextoBusqueda,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = FormaPildora,
            placeholder = {
                Text(
                    text = "Buscar localidad (ej. La Plata)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Buscar localidad",
                    tint = TextoSecundario
                )
            },
            trailingIcon = {
                when {
                    estado.buscandoLocalidades -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = AzulPrimario
                        )
                    }
                    estado.textoBusqueda.isNotEmpty() -> {
                        IconButton(onClick = { alCambiarTextoBusqueda("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpiar búsqueda",
                                tint = TextoSecundario
                            )
                        }
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AzulPrimario,
                unfocusedBorderColor = BordeSutil,
                focusedContainerColor = SuperficieTarjeta,
                unfocusedContainerColor = SuperficieTarjeta,
                focusedTextColor = TextoPrincipal,
                unfocusedTextColor = TextoPrincipal
            )
        )

        if (estado.sugerenciasLocalidad.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = FondoPantalla,
                border = BorderStroke(1.dp, BordeSutil)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    estado.sugerenciasLocalidad.take(5).forEachIndexed { indice, sugerencia ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { alSeleccionarLocalidad(sugerencia) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = AzulPrimario,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = sugerencia.etiquetaCompleta,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextoPrincipal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (indice < estado.sugerenciasLocalidad.take(5).lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = BordeSutil)
                        }
                    }
                }
            }
        }

        if (estado.tieneLocalidadValida) {
            Surface(
                shape = FormaPildora,
                color = SemaforoBajoPastel
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Localidad seleccionada",
                        tint = SemaforoBajo,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Localidad activa: ${estado.etiquetaLocalidadActiva}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextoSeguroOscuro
                    )
                }
            }
        }

        if (!estado.mensajeUbicacion.isNullOrBlank()) {
            Text(
                text = estado.mensajeUbicacion,
                style = MaterialTheme.typography.bodySmall,
                color = if (estado.esErrorUbicacion) SemaforoAlto else TextoSecundario
            )
        }
    }
}

@Composable
private fun TarjetaVivienda(
    tipoVivienda: TipoVivienda?,
    cercaDeArroyo: Boolean?,
    alSeleccionarTipoVivienda: (TipoVivienda) -> Unit,
    alSeleccionarCercaDeArroyo: (Boolean) -> Unit
) {
    TarjetaSeccion {
        TituloSeccionObligatoria(
            prefijo = "2 · Tu vivienda ",
            etiqueta = "(obligatorio)"
        )

        SelectorSegmentadoPildora(
            opciones = listOf(TipoVivienda.PLANTA_BAJA, TipoVivienda.PISO_ALTO),
            seleccionado = tipoVivienda,
            alSeleccionar = alSeleccionarTipoVivienda,
            etiqueta = { tipo ->
                when (tipo) {
                    TipoVivienda.PLANTA_BAJA -> "Planta baja"
                    TipoVivienda.PISO_ALTO -> "Piso alto / Depto."
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "¿Vivís cerca de un arroyo o en zona anegable?",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = TextoPrincipal,
                modifier = Modifier.weight(1f)
            )
            SelectorSegmentadoPildora(
                opciones = listOf(true, false),
                seleccionado = cercaDeArroyo,
                alSeleccionar = alSeleccionarCercaDeArroyo,
                etiqueta = { si -> if (si) "Sí" else "No" },
                modifier = Modifier.width(128.dp)
            )
        }
    }
}

@Composable
private fun TarjetaIntegrantesYVulnerabilidades(
    adultos: Int,
    ninos: Int,
    movilidadReducida: Int,
    mascotas: Int,
    hayElectrodependientes: Boolean,
    alCambiarAdultos: (Int) -> Unit,
    alCambiarNinos: (Int) -> Unit,
    alCambiarMovilidadReducida: (Int) -> Unit,
    alCambiarMascotas: (Int) -> Unit,
    alCambiarElectrodependientes: (Boolean) -> Unit
) {
    TarjetaSeccion {
        Text(
            text = "3 · Integrantes y vulnerabilidades (opcional)",
            style = MaterialTheme.typography.titleSmall,
            color = TextoSecundario
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ContadorIntegrante(
                etiqueta = "Adultos",
                valor = adultos,
                alRestar = { alCambiarAdultos(-1) },
                alSumar = { alCambiarAdultos(1) },
                modifier = Modifier.weight(1f)
            )
            ContadorIntegrante(
                etiqueta = "Niños",
                valor = ninos,
                alRestar = { alCambiarNinos(-1) },
                alSumar = { alCambiarNinos(1) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ContadorIntegrante(
                etiqueta = "Mayores / mov. reducida",
                valor = movilidadReducida,
                alRestar = { alCambiarMovilidadReducida(-1) },
                alSumar = { alCambiarMovilidadReducida(1) },
                modifier = Modifier.weight(1f)
            )
            ContadorIntegrante(
                etiqueta = "Mascotas",
                valor = mascotas,
                alRestar = { alCambiarMascotas(-1) },
                alSumar = { alCambiarMascotas(1) },
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = BordeSutil,
            modifier = Modifier.padding(vertical = 2.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "¿Hay personas electrodependientes en el hogar?",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = TextoPrincipal,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = hayElectrodependientes,
                onCheckedChange = alCambiarElectrodependientes,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = BlancoPuro,
                    checkedTrackColor = AzulPrimario,
                    uncheckedThumbColor = BlancoPuro,
                    uncheckedTrackColor = BordeSutil,
                    uncheckedBorderColor = BordeSutil
                )
            )
        }
    }
}

@Composable
private fun ContadorIntegrante(
    etiqueta: String,
    valor: Int,
    alRestar: () -> Unit,
    alSumar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SuperficieTarjeta,
        border = BorderStroke(1.dp, BordeSutil)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelMedium,
                color = TextoSecundario,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BotonContador(
                    simbolo = "-",
                    habilitado = valor > 0,
                    alPulsar = alRestar
                )
                Text(
                    text = valor.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextoPrincipal
                )
                BotonContador(
                    simbolo = "+",
                    habilitado = true,
                    alPulsar = alSumar
                )
            }
        }
    }
}

@Composable
private fun BotonContador(
    simbolo: String,
    habilitado: Boolean,
    alPulsar: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (habilitado) AcentoSuave else FondoPantalla)
            .clickable(enabled = habilitado, onClick = alPulsar),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = simbolo,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (habilitado) AzulPrimario else TextoSecundario
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaMedicamentosCriticos(
    textoNuevo: String,
    medicamentos: List<String>,
    alCambiarTexto: (String) -> Unit,
    alAgregar: () -> Unit,
    alEliminar: (String) -> Unit
) {
    TarjetaSeccion {
        Text(
            text = "4 · Medicamentos críticos (opcional)",
            style = MaterialTheme.typography.titleSmall,
            color = TextoSecundario
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = textoNuevo,
                onValueChange = alCambiarTexto,
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = FormaPildora,
                placeholder = {
                    Text(
                        text = "Ej. Insulina, antihipertensivos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoSecundario
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { alAgregar() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AzulPrimario,
                    unfocusedBorderColor = BordeSutil,
                    focusedContainerColor = SuperficieTarjeta,
                    unfocusedContainerColor = SuperficieTarjeta,
                    focusedTextColor = TextoPrincipal,
                    unfocusedTextColor = TextoPrincipal
                )
            )
            Button(
                onClick = alAgregar,
                enabled = textoNuevo.isNotBlank(),
                shape = FormaPildora,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AcentoSuave,
                    contentColor = AzulPrimario
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar medicamento",
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (medicamentos.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                medicamentos.forEach { medicamento ->
                    ChipMedicamento(
                        texto = medicamento,
                        alEliminar = { alEliminar(medicamento) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChipMedicamento(
    texto: String,
    alEliminar: () -> Unit
) {
    Surface(
        shape = FormaPildora,
        color = AcentoSuave
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = texto,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = AzulPrimario
            )
            IconButton(
                onClick = alEliminar,
                modifier = Modifier.size(22.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Quitar $texto",
                    tint = AzulPrimario,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun BarraInferiorGuardar(
    esEdicion: Boolean,
    habilitado: Boolean,
    guardando: Boolean,
    mensajeError: String?,
    alGuardar: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SuperficieTarjeta
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = BordeSutil)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!mensajeError.isNullOrBlank()) {
                    Text(
                        text = mensajeError,
                        style = MaterialTheme.typography.bodySmall,
                        color = SemaforoAlto
                    )
                }
                Button(
                    onClick = alGuardar,
                    enabled = habilitado,
                    shape = FormaPildora,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulPrimario,
                        contentColor = BlancoPuro,
                        disabledContainerColor = BordeSutil,
                        disabledContentColor = TextoSecundario
                    ),
                    contentPadding = PaddingValues(vertical = 15.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (guardando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = BlancoPuro
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = if (esEdicion) "Guardar cambios" else "Guardar y continuar",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaSeccion(
    contenido: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieTarjeta),
        border = BorderStroke(1.dp, BordeSutil),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            contenido()
        }
    }
}

@Composable
private fun TituloSeccionObligatoria(
    prefijo: String,
    etiqueta: String
) {
    Text(
        text = buildAnnotatedString {
            append(prefijo)
            withStyle(SpanStyle(color = AzulPrimario, fontWeight = FontWeight.SemiBold)) {
                append(etiqueta)
            }
        },
        style = MaterialTheme.typography.titleSmall,
        color = TextoPrincipal
    )
}

@Preview(showBackground = true)
@Composable
private fun PantallaOnboardingPrimerInicioPreview() {
    TemaElPibe {
        ContenidoPantallaOnboarding(
            estado = OnboardingEstadoUi(
                esEdicion = false,
                textoBusqueda = ""
            ),
            alVolver = null,
            alSolicitarGps = {},
            alCambiarTextoBusqueda = {},
            alSeleccionarLocalidad = {},
            alSeleccionarTipoVivienda = {},
            alSeleccionarCercaDeArroyo = {},
            alCambiarAdultos = {},
            alCambiarNinos = {},
            alCambiarMovilidadReducida = {},
            alCambiarMascotas = {},
            alCambiarElectrodependientes = {},
            alCambiarTextoNuevoMedicamento = {},
            alAgregarMedicamento = {},
            alEliminarMedicamento = {},
            alGuardar = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PantallaOnboardingEdicionPreview() {
    TemaElPibe {
        ContenidoPantallaOnboarding(
            estado = OnboardingEstadoUi(
                esEdicion = true,
                nombreLocalidad = "La Plata",
                provincia = "Buenos Aires",
                latitud = -34.9214,
                longitud = -57.9545,
                textoBusqueda = "La Plata",
                tipoVivienda = TipoVivienda.PLANTA_BAJA,
                cercaDeArroyo = true,
                cantidadAdultos = 2,
                cantidadMovilidadReducida = 1,
                cantidadMascotas = 1,
                hayElectrodependientes = true,
                medicamentosCriticos = listOf("Insulina", "Antihipertensivos")
            ),
            alVolver = {},
            alSolicitarGps = {},
            alCambiarTextoBusqueda = {},
            alSeleccionarLocalidad = {},
            alSeleccionarTipoVivienda = {},
            alSeleccionarCercaDeArroyo = {},
            alCambiarAdultos = {},
            alCambiarNinos = {},
            alCambiarMovilidadReducida = {},
            alCambiarMascotas = {},
            alCambiarElectrodependientes = {},
            alCambiarTextoNuevoMedicamento = {},
            alAgregarMedicamento = {},
            alEliminarMedicamento = {},
            alGuardar = {}
        )
    }
}
