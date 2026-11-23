package com.agencia.atenas

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.agencia.atenas.data.ubicaciones.*
import com.agencia.atenas.ui.catalogos.CatalogoViewModel
import com.agencia.atenas.ui.oportunidades.formulario.CrearViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Consulta real HTTPS, opcional: no crea registros en el backend ni escribe en SQL. */
@RunWith(AndroidJUnit4::class)
class UbicacionesExternasTest {
    @Test fun consultaExternaYReglasEnAmbosFormularios() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("ubicaciones") == "true")
        val regiones = UbicacionesRepository().obtener()
        assertTrue(regiones.size >= 16)
        assertTrue(buscarRegion(regiones, "Metropolitana")!!.comunas.contains("Puente Alto"))
        assertTrue(buscarRegion(regiones, "Valparaíso")!!.comunas.contains("Viña del Mar"))
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as android.app.Application
        val oportunidad = CrearViewModel(app)
        oportunidad.cambiar("region", "Metropolitana")
        oportunidad.cambiar("comuna", "Puente Alto")
        oportunidad.cambiar("region", "Metropolitana de Santiago")
        assertEquals("Puente Alto", oportunidad.uiState.value.comuna)
        oportunidad.cambiar("region", "Valparaíso")
        assertEquals("", oportunidad.uiState.value.comuna)
        val organizacion = CatalogoViewModel(app)
        organizacion.cambiar("region", "Metropolitana")
        organizacion.cambiar("comuna", "Santiago")
        organizacion.cambiar("region", "Valparaíso")
        assertEquals("", organizacion.uiState.value.comuna)
    }
}
