package com.example.elpibe.ui.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaColorClaro = lightColorScheme(
    primary = AzulPrimario,
    onPrimary = BlancoPuro,
    primaryContainer = AcentoSuave,
    onPrimaryContainer = AzulPrimario,
    secondary = TextoSecundario,
    onSecondary = BlancoPuro,
    secondaryContainer = AcentoSuave,
    onSecondaryContainer = TextoPrincipal,
    background = FondoPantalla,
    onBackground = TextoPrincipal,
    surface = SuperficieTarjeta,
    onSurface = TextoPrincipal,
    surfaceVariant = FondoPantalla,
    onSurfaceVariant = TextoSecundario,
    outline = BordeSutil,
    outlineVariant = BordeSutil,
    error = SemaforoAlto,
    onError = BlancoPuro,
    errorContainer = SemaforoAltoPastel,
    onErrorContainer = TextoPeligroOscuro
)

@Composable
fun TemaElPibe(
    contenido: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EsquemaColorClaro,
        typography = TipografiaElPibe,
        shapes = FormasElPibe,
        content = contenido
    )
}
