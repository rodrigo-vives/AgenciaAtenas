package com.agencia.atenas.ui.theme

import androidx.compose.ui.graphics.Color

// COLORES GENERALES: se comparten en las pantallas que usan TemaMarca.
// ColorPrincipal cambia el morado de los botones, pestañas y acciones destacadas.
// Los botones con un color propio se configuran más abajo.
val FondoEncabezado = Color(0xFF0F172A)
val TextoPrincipal = FondoEncabezado
val FondoPantalla = Color(0xFFF8FAFC)
val TextoEncabezado = FondoPantalla
val FondoTarjeta = Color(0xFFFFFFFF)
val TextoBotonPrincipal = FondoTarjeta
val ColorPrincipal = Color(0xFF7C3AED)
val TextoSecundario = Color(0xFF475569)
val BordeCampo = Color(0xFF64748B)
val BordeTarjeta = Color(0xFFCBD5E1)

// PALETA ALTERNATIVA: usada por el tema general cuando no se aplica TemaMarca.
val ColorPrincipalTemaOscuro = Color(0xFFD0BCFF)
val ColorSecundarioTemaOscuro = Color(0xFFCCC2DC)
val ColorTerciarioTemaOscuro = Color(0xFFEFB8C8)

val ColorPrincipalTemaClaro = Color(0xFF6650a4)
val ColorSecundarioTemaClaro = Color(0xFF625b71)
val ColorTerciarioTemaClaro = Color(0xFF7D5260)
// Colores semánticos de las tarjetas. Se centralizan aquí para que ListaScreen no
// repita valores hexadecimales ni mezcle las reglas de fecha con la definición de colores.
val FondoOportunidadConfirmada = Color(0xFFC8E6C9)
val FondoOportunidadEnEspera = Color(0xFFFFF9C4)
val FondoOportunidadDescartada = Color(0xFFFFCDD2)
val FondoOportunidadNormal = Color(0xFFE0E0E0)
val FondoEventoProximo = Color(0xFFFFE0B2)
val FondoEventoHoy = Color(0xFFFFCDD2)
// Las tarjetas tienen fondo claro incluso en modo oscuro, por eso su texto es oscuro.
val TextoTarjetaOportunidad = Color(0xFF1D1B20)

// Avisos de operación: pares claros con texto oscuro, legibles también en tema oscuro.
val FondoExito = FondoOportunidadConfirmada
val TextoExito = TextoTarjetaOportunidad
val FondoAdvertencia = FondoEventoProximo
val TextoAdvertencia = TextoTarjetaOportunidad

// Si no se indica fondo o texto, el botón conserva el color del tema activo.
data class ColoresBoton(
    val fondo: Color = Color.Unspecified,
    val texto: Color = Color.Unspecified
)

// Botones con fondo: accesos, guardar, editar y otras acciones principales.
val BotonGeneral = ColoresBoton()

// Acciones sin fondo, como Volver o Limpiar filtros.
val BotonTexto = ColoresBoton()

// Acciones con borde, como los selectores y Abrir calendario.
val BotonContorno = ColoresBoton()

// Botón de acceso: conserva la misma combinación del tema de marca.
val BotonIngresar = ColoresBoton(fondo = ColorPrincipal, texto = TextoBotonPrincipal)

// Acentos de perfil y acciones sobre el encabezado oscuro.
val FondoDestacadoSuave = Color(0xFFF0E7FF)
val TextoDestacadoSuave = Color(0xFF5422A6)
val FondoAvisoInicio = Color(0xFFFFF3DA)
val TextoAvisoInicio = Color(0xFF805000)
val FondoGestionAtrasada = Color(0xFFFFF4F3)
val BordeGestionAtrasada = Color(0xFFF17D82)
val FondoIconoGestionAtrasada = Color(0xFFFFDFE0)
val ColorIconoGestionAtrasada = Color(0xFFB72D3B)
val FondoAccesoOrganizaciones = Color(0xFFE8F0FF)
val TextoAccesoOrganizaciones = Color(0xFF174A9C)
val FondoAccesoContactos = Color(0xFFE5F4F2)
val TextoAccesoContactos = Color(0xFF006567)
val BotonVolverEncabezado = ColoresBoton(texto = TextoEncabezado)
val BotonCerrarSesion = ColoresBoton(
    fondo = Color(0xFFFFDAD8),
    texto = Color(0xFF93000A)
)

// Acciones discretas sobre fondo claro, como Cerrar sesión al pie de Inicio.
val BotonTextoSecundario = ColoresBoton(texto = TextoSecundario)
