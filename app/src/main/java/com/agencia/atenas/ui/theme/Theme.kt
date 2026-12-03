package com.agencia.atenas.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ColorPrincipalTemaOscuro,
    secondary = ColorSecundarioTemaOscuro,
    tertiary = ColorTerciarioTemaOscuro
)

private val LightColorScheme = lightColorScheme(
    primary = ColorPrincipalTemaClaro,
    secondary = ColorSecundarioTemaClaro,
    tertiary = ColorTerciarioTemaClaro


)

private val PaletaMarca = lightColorScheme(
    primary = ColorPrincipal,
    onPrimary = TextoBotonPrincipal,
    primaryContainer = FondoDestacadoSuave,
    onPrimaryContainer = TextoDestacadoSuave,
    secondary = TextoSecundario,
    secondaryContainer = FondoDestacadoSuave,
    onSecondaryContainer = TextoPrincipal,
    tertiary = TextoAvisoInicio,
    tertiaryContainer = FondoAvisoInicio,
    onTertiaryContainer = TextoAvisoInicio,
    error = TextoError,
    onError = TextoEncabezado,
    errorContainer = FondoError,
    onErrorContainer = TextoError,
    background = FondoPantalla,
    onBackground = TextoPrincipal,
    surface = FondoTarjeta,
    surfaceContainer = FondoPantalla,
    surfaceContainerLow = FondoTarjeta,
    surfaceContainerHighest = FondoOportunidadNormal,
    surfaceTint = ColorPrincipal,
    onSurface = TextoPrincipal,
    onSurfaceVariant = TextoSecundario,
    outline = BordeCampo,
    outlineVariant = BordeTarjeta,
    inverseSurface = FondoEncabezado,
    inverseOnSurface = TextoEncabezado
)

// Ingreso y perfil comparten la paleta de marca.
@Composable
fun TemaMarca(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = PaletaMarca, typography = Typography, shapes = FormasAtenas, content = content)
}

// Material 3 conserva sus colores originales cuando el valor es Color.Unspecified.
@Composable
fun ColoresBoton.relleno(): ButtonColors =
    ButtonDefaults.buttonColors(containerColor = fondo, contentColor = texto,
        disabledContainerColor = fondoDeshabilitado, disabledContentColor = textoDeshabilitado)

@Composable
fun ColoresBoton.soloTexto(): ButtonColors =
    ButtonDefaults.textButtonColors(containerColor = fondo, contentColor = texto,
        disabledContainerColor = fondoDeshabilitado, disabledContentColor = textoDeshabilitado)

@Composable
fun ColoresBoton.contorno(): ButtonColors =
    ButtonDefaults.outlinedButtonColors(containerColor = fondo, contentColor = texto,
        disabledContainerColor = fondoDeshabilitado, disabledContentColor = textoDeshabilitado)

@Composable
fun AgenciaAtenasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // En Android 12 o posterior se puede usar la paleta del dispositivo.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> PaletaMarca
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = FormasAtenas,
        content = content
    )
}
