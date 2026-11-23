package com.agencia.atenas.ui.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.agencia.atenas.data.red.DatosRemotos
import com.agencia.atenas.ui.theme.*

@Composable
fun AvisoConexion() {
    val error by DatosRemotos.error.collectAsStateWithLifecycle()
    if (error.isNotBlank()) Surface(color = FondoAdvertencia, contentColor = TextoAdvertencia) {
        Column(Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp)) {
            Text(error)
            TextButton(onClick = DatosRemotos::reintentar, colors = BotonTexto.soloTexto()) { Text("Reintentar") }
        }
    }
}
