package com.agencia.atenas.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object Medidas {
    val margen = 16.dp
    val separacion = 12.dp
    val boton = 48.dp
    val radioCampo = 12.dp
    val radioTarjeta = 16.dp
}
val FormasAtenas = Shapes(
    extraSmall = RoundedCornerShape(6.dp), small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(Medidas.radioCampo), large = RoundedCornerShape(Medidas.radioTarjeta),
    extraLarge = RoundedCornerShape(24.dp)
)
