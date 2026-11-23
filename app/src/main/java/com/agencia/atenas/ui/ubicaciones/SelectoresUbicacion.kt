package com.agencia.atenas.ui.ubicaciones

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.agencia.atenas.data.ubicaciones.buscarRegion
import com.agencia.atenas.ui.componentes.Campo
import com.agencia.atenas.ui.componentes.Selector
import com.agencia.atenas.ui.theme.*

/** Misma presentación en oportunidades y organizaciones; no realiza llamadas de red. */
@Composable
fun SelectoresUbicacion(estado: UbicacionesUiState, region: String, comuna: String,
    errorRegion: String? = null, errorComuna: String? = null,
    obligatorios: Boolean = false, enabled: Boolean = true,
    onRegion: (String) -> Unit, onComuna: (String) -> Unit, onReintentar: () -> Unit) {
    var manual by rememberSaveable { mutableStateOf(false) }
    val elegida = buscarRegion(estado.regiones, region)
    val marca = if (obligatorios) " *" else ""
    Text("Regiones y comunas · Fuente: MINVU", style = MaterialTheme.typography.labelLarge)
    if (estado.cargando) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
        Text("Cargando ubicaciones…")
    }
    if (estado.error.isNotBlank()) {
        Text(estado.error, color = MaterialTheme.colorScheme.error)
        TextButton(colors = BotonTexto.soloTexto(), enabled = enabled && !estado.cargando,
            onClick = onReintentar) { Text("Reintentar ubicaciones") }
    }
    val escribir = manual || (!estado.cargando && estado.regiones.isEmpty())
    if (escribir) {
        Campo("Región$marca", region, errorRegion, enabled, onRegion)
        Campo("Comuna$marca", comuna, errorComuna, enabled, onComuna)
    } else {
        Selector("Región$marca", region.ifBlank { "Seleccionar región" }, estado.regiones.map { it.nombre },
            enabled && !estado.cargando, onRegion)
        if (errorRegion != null) Text(errorRegion, color = MaterialTheme.colorScheme.error)
        Selector("Comuna$marca", comuna.ifBlank { "Seleccionar comuna" }, elegida?.comunas.orEmpty(),
            enabled && !estado.cargando && elegida != null, onComuna)
        if (errorComuna != null) Text(errorComuna, color = MaterialTheme.colorScheme.error)
        if (region.isNotBlank() && elegida == null && !estado.cargando) {
            Text("Se conserva la ubicación guardada. Puedes elegir otra región o escribirla a mano.")
        } else if (region.isBlank()) Text("Elige primero una región para ver sus comunas.")
    }
    // Cambiar de modo no borra el borrador ni cambia automáticamente una ubicación anterior.
    if (estado.regiones.isNotEmpty() || estado.cargando) TextButton(colors = BotonTexto.soloTexto(), enabled = enabled, onClick = { manual = !manual }) {
        Text(if (manual) "Usar lista de regiones y comunas" else "Escribir ubicación a mano")
    }
}
