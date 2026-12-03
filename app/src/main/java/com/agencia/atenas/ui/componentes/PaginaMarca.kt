package com.agencia.atenas.ui.componentes

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.agencia.atenas.ui.theme.*
import com.agencia.atenas.utils.validacion.Fechas
import java.util.Calendar
import java.util.Locale

/** Estructura compartida: colores del tema, cabecera y acción fija fuera del scroll.
* Solo recibe callbacks: no consulta datos ni decide rutas de navegación.
*/
@Composable
fun PaginaMarca(titulo: String, onVolver: () -> Unit,
accion: (@Composable () -> Unit)? = null,
onPerfil: (() -> Unit)? = null,
mostrarVolver: Boolean = true,
contenido: @Composable ColumnScope.() -> Unit) {
    TemaMarca {
        Scaffold(topBar = {
            CabeceraMarca(titulo, if (mostrarVolver) onVolver else null, onPerfil)
        }, bottomBar = {
            if (accion != null) Surface(shadowElevation = 4.dp) {
                Box(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(16.dp)) {
                    androidx.compose.runtime.CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Medidas.boton) { accion() }
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()
            .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp), content = contenido)
        }
    }
}

@Composable
fun TarjetaSeccion(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth(), border = androidx.compose.foundation.BorderStroke(1.dp, BordeTarjeta),
        colors = CardDefaults.outlinedCardColors(containerColor = FondoTarjeta)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (titulo.isNotBlank()) Text(titulo, style = MaterialTheme.typography.titleMedium)
            contenido()
        }
    }
}

/** Permite escribir una fecha o elegirla; el ViewModel conserva la validación. */
@Composable
fun CampoFecha(etiqueta: String, valor: String, error: String? = null,
enabled: Boolean = true, onCambio: (String) -> Unit) {
    val context = LocalContext.current
    val abrirCalendario = {
        val calendario = Calendar.getInstance()
        Fechas.aIso(valor)?.split("-")?.let { partes ->
            calendario.set(partes[0].toInt(), partes[1].toInt() - 1, partes[2].toInt())
        }
        DatePickerDialog(context, { _, anio, mes, dia ->
            onCambio(String.format(Locale.ROOT, "%02d/%02d/%04d", dia, mes + 1, anio))
        }, calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH)).show()
    }
    OutlinedTextField(value = valor, onValueChange = onCambio, label = { Text(etiqueta) },
        isError = error != null, enabled = enabled, singleLine = true,
        colors = coloresCampoMarca(), shape = MaterialTheme.shapes.medium,
        trailingIcon = { IconButton(onClick = abrirCalendario, enabled = enabled) {
            IconoMarca(com.agencia.atenas.R.drawable.ic_inicio_calendario, "Elegir fecha en calendario")
        } }, supportingText = if (error != null) ({ Text(error) }) else null,
        modifier = Modifier.fillMaxWidth())
}
