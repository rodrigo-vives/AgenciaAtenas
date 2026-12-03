package com.agencia.atenas.ui.theme
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private fun estilo(tamano: Int, alto: Int, peso: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = FontFamily.SansSerif, fontWeight = peso,
    fontSize = tamano.sp, lineHeight = alto.sp, letterSpacing = 0.sp
)
val Typography = Typography(
    headlineLarge = estilo(30, 36, FontWeight.Bold),
    headlineMedium = estilo(26, 32, FontWeight.Bold),
    headlineSmall = estilo(23, 30, FontWeight.SemiBold),
    titleLarge = estilo(20, 26, FontWeight.SemiBold),
    titleMedium = estilo(16, 23, FontWeight.SemiBold),
    titleSmall = estilo(14, 20, FontWeight.SemiBold),
    bodyLarge = estilo(16, 24), bodyMedium = estilo(14, 21), bodySmall = estilo(12, 18),
    labelLarge = estilo(14, 20, FontWeight.SemiBold),
    labelMedium = estilo(12, 18, FontWeight.Medium), labelSmall = estilo(11, 16, FontWeight.Medium)
)
