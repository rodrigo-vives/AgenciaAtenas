package com.agencia.atenas.data.ubicaciones

import com.agencia.atenas.data.ubicaciones.*

import com.agencia.atenas.ui.ubicaciones.UbicacionesFormulario
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RegionDtoTest {
    /**
     * Qué comprueba: Compara nombres equivalentes de regiones y prueba un cambio real de región.
     * Resultado esperado: Se conserva la comuna en una región equivalente, se limpia al cambiar y no
     * se confunden regiones distintas.
     */
    @Test fun preservaUbicacionesAnterioresYReconoceAcentos() {
        assertEquals("Puente Alto", comunaAlCambiarRegion("Metropolitana", "Metropolitana de Santiago", "Puente Alto"))
        assertEquals("", comunaAlCambiarRegion("Metropolitana", "Valparaíso", "Puente Alto"))
        assertTrue(mismaRegion("Región de La Araucanía", "La Araucanía"))
        assertTrue(mismaRegion("O'Higgins", "Libertador General Bernardo O'Higgins"))
        assertTrue(mismaRegion("Aysén", "Aysén del General Carlos Ibáñez del Campo"))
        assertFalse(mismaRegion("Los Ríos", "Los Lagos"))
    }

}
