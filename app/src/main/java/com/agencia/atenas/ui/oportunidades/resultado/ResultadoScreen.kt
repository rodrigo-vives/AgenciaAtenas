package com.agencia.atenas.ui.oportunidades.resultado

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agencia.atenas.ui.componentes.Campo
import com.agencia.atenas.ui.componentes.MensajeOperacion
import com.agencia.atenas.ui.componentes.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import com.agencia.atenas.ui.theme.relleno
import com.agencia.atenas.ui.theme.BotonGeneral

/** Indicadores ficticios opcionales del caso, sin obligar a inventar cantidades. */
@Composable
fun ResultadoScreen(id: Int, onVolver: () -> Unit, viewModel: ResultadoViewModel = viewModel()) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    PaginaMarca("Resultado de activación", onVolver, accion = {
        Button(colors = BotonGeneral.relleno(), onClick = { viewModel.guardar(id) },
        enabled = !estado.guardando, modifier = Modifier.fillMaxWidth()) {
            Text(if (estado.guardando) "Guardando…" else "Guardar resultado")
        }
    }) {
        Text("La participación debe estar confirmada. Al registrar el resultado pasa a realizada.")
        TarjetaSeccion("Realización") {
            CampoFecha("Fecha de realización * DD/MM/AAAA", estado.fechaRealizacion, estado.errores["fechaRealizacion"], !estado.guardando) { viewModel.cambiar("fechaRealizacion", it) }
            Campo("Evaluación / resultado *", estado.evaluacion, estado.errores["evaluacion"], !estado.guardando) { viewModel.cambiar("evaluacion", it) }
        }
        TarjetaSeccion("Indicadores (opcionales)") {
            Text("Deja vacíos los datos desconocidos.")
            Campo("Asistentes", estado.asistentes, estado.errores["asistentes"], !estado.guardando) { viewModel.cambiar("asistentes", it) }
            Campo("Contactos generados", estado.contactosGenerados, estado.errores["contactosGenerados"], !estado.guardando) { viewModel.cambiar("contactosGenerados", it) }
            Campo("Personas interesadas", estado.interesados, estado.errores["interesados"], !estado.guardando) { viewModel.cambiar("interesados", it) }
            Campo("Inscripciones", estado.inscripciones, estado.errores["inscripciones"], !estado.guardando) { viewModel.cambiar("inscripciones", it) }
        }
        TarjetaSeccion("Observaciones y aprendizajes") {
            Campo("Observaciones", estado.observaciones, estado.errores["observaciones"], !estado.guardando) { viewModel.cambiar("observaciones", it) }
            Campo("Aprendizajes", estado.aprendizajes, estado.errores["aprendizajes"], !estado.guardando) { viewModel.cambiar("aprendizajes", it) }
        }
        MensajeOperacion(estado.mensaje, estado.esError)
    }
}
