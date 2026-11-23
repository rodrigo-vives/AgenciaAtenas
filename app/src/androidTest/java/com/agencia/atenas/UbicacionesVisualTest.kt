package com.agencia.atenas

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.agencia.atenas.data.ubicaciones.UbicacionesRepository
import com.agencia.atenas.ui.oportunidades.formulario.CrearViewModel
import com.agencia.atenas.ui.theme.TemaMarca
import com.agencia.atenas.ui.ubicaciones.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Verifica el selector real con datos HTTPS y el ViewModel real; no escribe en el backend. */
@RunWith(AndroidJUnit4::class)
class UbicacionesVisualTest {
    @get:Rule val pantalla = createComposeRule()

    @Test fun seleccionManualYRecuperacionSinPerderElBorrador() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("ubicaciones") == "true")
        val regiones = runBlocking { UbicacionesRepository().obtener() }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val vm = CrearViewModel(context.applicationContext as android.app.Application)
        vm.cambiar("region", "Metropolitana")
        vm.cambiar("comuna", "Puente Alto")
        var carga by mutableStateOf(UbicacionesUiState(regiones, cargando = false))
        var reintento = false
        pantalla.setContent {
            val borrador by vm.uiState.collectAsState()
            TemaMarca {
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SelectoresUbicacion(carga, borrador.region, borrador.comuna,
                        onRegion = { vm.cambiar("region", it) }, onComuna = { vm.cambiar("comuna", it) },
                        onReintentar = { reintento = true })
                }
            }
        }
        pantalla.onNodeWithText("Comuna: Puente Alto").assertExists()
        pantalla.onNodeWithText("Región: Metropolitana").performClick()
        pantalla.onNodeWithText("Valparaíso").performScrollTo().performClick()
        pantalla.onNodeWithText("Comuna: Seleccionar comuna").assertExists().performClick()
        pantalla.onNodeWithText("Viña del Mar").performScrollTo().performClick()
        pantalla.onNodeWithText("Comuna: Viña del Mar").assertExists()
        pantalla.runOnIdle {
            assertEquals("Valparaíso", vm.uiState.value.region)
            assertEquals("Viña del Mar", vm.uiState.value.comuna)
            val imagen = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            java.io.File(context.getExternalFilesDir(null), "ubicaciones-api-verificada.png").outputStream().use {
                imagen.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            }
            imagen.recycle()
        }
        pantalla.onNodeWithText("Escribir ubicación a mano").performClick()
        pantalla.onAllNodes(hasSetTextAction())[0].performTextReplacement("Región de prueba")
        pantalla.onAllNodes(hasSetTextAction())[1].performTextReplacement("Comuna de prueba")
        pantalla.runOnIdle { carga = UbicacionesUiState(cargando = false, error = "Servicio no disponible") }
        pantalla.onNodeWithText("Reintentar ubicaciones").performClick()
        pantalla.runOnIdle {
            assertTrue(reintento)
            assertEquals("Región de prueba", vm.uiState.value.region)
            assertEquals("Comuna de prueba", vm.uiState.value.comuna)
            carga = UbicacionesUiState(regiones, cargando = false)
        }
        pantalla.onAllNodes(hasSetTextAction())[0].assertTextContains("Región de prueba")
    }
}
