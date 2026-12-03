package com.agencia.atenas.ui.theme

import androidx.compose.ui.graphics.Color

// COLORES GENERALES: se comparten en las pantallas que usan TemaMarca.
// ColorPrincipal cambia el acento de los botones, pestañas y acciones destacadas.
// Los botones con un color propio se configuran más abajo.
val FondoEncabezado = Color(0xFF142236)
val TextoPrincipal = FondoEncabezado
val FondoPantalla = Color(0xFFF5F7FA)
val TextoEncabezado = FondoPantalla
val FondoTarjeta = Color(0xFFFFFFFF)
val TextoBotonPrincipal = FondoTarjeta
val ColorPrincipal = Color(0xFF126B78)
val TextoSecundario = Color(0xFF536174)
val BordeCampo = Color(0xFF8796A8)
val BordeTarjeta = Color(0xFFDCE3EB)

// PALETA ALTERNATIVA: usada por el tema general cuando no se aplica TemaMarca.
val ColorPrincipalTemaOscuro = Color(0xFFD0BCFF)
val ColorSecundarioTemaOscuro = Color(0xFFCCC2DC)
val ColorTerciarioTemaOscuro = Color(0xFFEFB8C8)

val ColorPrincipalTemaClaro = Color(0xFF6650a4)
val ColorSecundarioTemaClaro = Color(0xFF625b71)
val ColorTerciarioTemaClaro = Color(0xFF7D5260)
// Colores semánticos de las tarjetas. Se centralizan aquí para que ListaScreen no
// repita valores hexadecimales ni mezcle las reglas de fecha con la definición de colores.
val FondoOportunidadConfirmada = Color(0xFFE5F3E8)
val FondoOportunidadEnEspera = Color(0xFFFFF3DE)
val FondoOportunidadDescartada = Color(0xFFFFEDEB)
val FondoOportunidadNormal = Color(0xFFEBEFF4)
val FondoEventoProximo = Color(0xFFFFF3DE)
val FondoEventoHoy = Color(0xFFFFEDEB)
// Las tarjetas tienen fondo claro incluso en modo oscuro, por eso su texto es oscuro.
val TextoTarjetaOportunidad = Color(0xFF142236)

// Avisos de operación: pares claros con texto oscuro, legibles también en tema oscuro.
val FondoExito = FondoOportunidadConfirmada
val TextoExito = Color(0xFF24633A)
val FondoAdvertencia = FondoEventoProximo
val TextoAdvertencia = Color(0xFF80551C)

// Colores explícitos de cada familia de botones, incluidos los estados deshabilitados.
// Estados y acentos de marca compartidos.
val ColorDoradoMarca = Color(0xFFC49A50)
val FondoCampo = FondoTarjeta
val FondoBotonDeshabilitado = Color(0xFFE4E9EF)
val TextoBotonDeshabilitado = Color(0xFF6D7989)
val FondoError = Color(0xFFFFEDEB)
val TextoError = Color(0xFFAA302C)
val TextoOportunidadConfirmada = Color(0xFF24633A)
val TextoOportunidadEnEspera = Color(0xFF80551C)

data class ColoresBoton(
    val fondo: Color = FondoTarjeta,
    val texto: Color = ColorPrincipal,
    val borde: Color = BordeTarjeta,
    val fondoDeshabilitado: Color = FondoBotonDeshabilitado,
    val textoDeshabilitado: Color = TextoBotonDeshabilitado
)

// Botones con fondo: accesos, guardar, editar y otras acciones principales.
val BotonGeneral = ColoresBoton(fondo = ColorPrincipal, texto = TextoBotonPrincipal)

// Acciones sin fondo, como Volver o Limpiar filtros.
val BotonTexto = ColoresBoton(fondo = Color.Transparent, texto = ColorPrincipal, fondoDeshabilitado = Color.Transparent)

// Acciones con borde, como los selectores y Abrir calendario.
val BotonContorno = ColoresBoton(fondo = FondoTarjeta, texto = TextoPrincipal)

// Botón de acceso: conserva la misma combinación del tema de marca.
val BotonIngresar = BotonGeneral

// Acentos de perfil y acciones sobre el encabezado oscuro.
val FondoDestacadoSuave = Color(0xFFE5F2F3)
val TextoDestacadoSuave = Color(0xFF126B78)
val FondoAvisoInicio = Color(0xFFFFF3DE)
val TextoAvisoInicio = Color(0xFF80551C)
val FondoGestionAtrasada = Color(0xFFFFF7F5)
val BordeGestionAtrasada = Color(0xFFF0C8C2)
val FondoIconoGestionAtrasada = Color(0xFFFFEDEB)
val ColorIconoGestionAtrasada = Color(0xFFAA302C)
val FondoAccesoOrganizaciones = Color(0xFFEAF0F8)
val TextoAccesoOrganizaciones = Color(0xFF315782)
val FondoAccesoContactos = Color(0xFFE5F2F3)
val TextoAccesoContactos = Color(0xFF126B78)
val BotonVolverEncabezado = ColoresBoton(fondo = Color.Transparent, texto = TextoEncabezado, fondoDeshabilitado = Color.Transparent)
val BotonCerrarSesion = ColoresBoton(
    fondo = Color(0xFFFFEDEB),
    texto = Color(0xFFAA302C)
)

// Acciones discretas sobre fondo claro, como Cerrar sesión al pie de Inicio.
val BotonTextoSecundario = ColoresBoton(fondo = Color.Transparent, texto = TextoSecundario, fondoDeshabilitado = Color.Transparent)

