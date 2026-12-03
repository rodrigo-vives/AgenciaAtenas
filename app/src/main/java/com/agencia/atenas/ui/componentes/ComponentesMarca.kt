package com.agencia.atenas.ui.componentes

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import android.app.Activity
import androidx.core.view.WindowCompat
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.agencia.atenas.R
import com.agencia.atenas.ui.theme.*
import com.agencia.atenas.utils.SesionActual

@Composable
fun IconoMarca(recurso: Int, descripcion: String? = null, modifier: Modifier = Modifier.size(20.dp)) {
    Icon(painterResource(recurso), contentDescription = descripcion, modifier = modifier)
}

/** Cabecera compartida. Los callbacks mantienen las decisiones de navegación fuera de la vista. */
@Composable
fun CabeceraMarca(titulo: String, onVolver: (() -> Unit)? = null,
    onPerfil: (() -> Unit)? = null, marca: Boolean = false) {
    val vista = LocalView.current
    val actividad = vista.context as? Activity
    DisposableEffect(vista) {
        onDispose {
            actividad?.let { WindowCompat.getInsetsController(it.window, vista).isAppearanceLightStatusBars = true }
        }
    }
    SideEffect {
        actividad?.let { WindowCompat.getInsetsController(it.window, vista).isAppearanceLightStatusBars = false }
    }
    Surface(color = FondoEncabezado, contentColor = TextoEncabezado) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 64.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (onVolver != null) IconButton(onClick = onVolver) { IconoMarca(R.drawable.ic_marca_volver, "Volver") }
            if (marca) Image(painterResource(R.drawable.atenea_icono), null, Modifier.size(34.dp))
            Text(titulo, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (onPerfil != null) {
                Surface(onClick = onPerfil, shape = CircleShape, color = FondoTarjeta, contentColor = TextoPrincipal,
                    modifier = Modifier.size(44.dp).semantics { contentDescription = "Mi perfil" }) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(SesionActual.usuario.orEmpty().take(2).uppercase().ifBlank { "Mi" },
                            style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun CampoBusqueda(valor: String, etiqueta: String, onCambio: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(value = valor, onValueChange = onCambio, singleLine = true,
        placeholder = { Text(etiqueta, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = { IconoMarca(R.drawable.ic_marca_buscar) },
        shape = MaterialTheme.shapes.medium, colors = coloresCampoMarca(),
        modifier = modifier.fillMaxWidth())
}

@Composable
fun coloresCampoMarca() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ColorPrincipal, unfocusedBorderColor = BordeTarjeta,
    focusedContainerColor = FondoCampo, unfocusedContainerColor = FondoCampo,
    disabledContainerColor = FondoPantalla, errorContainerColor = FondoError,
    focusedTextColor = TextoPrincipal, unfocusedTextColor = TextoPrincipal,
    focusedLabelColor = ColorPrincipal, unfocusedLabelColor = TextoSecundario,
    errorBorderColor = TextoError, errorLabelColor = TextoError, cursorColor = ColorPrincipal
)

@Composable
fun EtiquetaMarca(texto: String, fondo: androidx.compose.ui.graphics.Color = FondoOportunidadNormal,
    color: androidx.compose.ui.graphics.Color = TextoSecundario) {
    Surface(color = fondo, contentColor = color, shape = MaterialTheme.shapes.small) {
        Text(texto, Modifier.padding(horizontal = 9.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun FilaDatoMarca(icono: Int, texto: String, modifier: Modifier = Modifier) {
    if (texto.isBlank()) return
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconoMarca(icono)
        Text(texto, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
    }
}

@Composable
fun EstadoVacioMarca(titulo: String, detalle: String = "", accion: String? = null, onAccion: () -> Unit = {}) {
    OutlinedCard(Modifier.fillMaxWidth(), colors = CardDefaults.outlinedCardColors(containerColor = FondoTarjeta),
        border = BorderStroke(1.dp, BordeTarjeta)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            if (detalle.isNotBlank()) Text(detalle, color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
            if (accion != null) TextButton(onClick = onAccion, colors = BotonTexto.soloTexto()) { Text(accion) }
        }
    }
}
