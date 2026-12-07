package com.agencia.atenas.utils.fechas

import com.agencia.atenas.data.oportunidades.EstadoOportunidad
import com.agencia.atenas.utils.fechas.diasDeAlertaEvento
import org.junit.Assert.*
import org.junit.Test

class AlertasEventoTest {
    private val activo = EstadoOportunidad.IDENTIFICADO

    /**
     * Qué comprueba: Calcula alertas para hoy, mañana, el séptimo día, el octavo y una fecha pasada.
     * Resultado esperado: La ventana incluye hoy y los siguientes siete días; excluye eventos pasados
     * y el octavo día.
     */
    @Test fun incluyeHoyYElSeptimoDiaPeroNoElOctavo() {
        assertEquals(0, diasDeAlertaEvento("2026-10-17", activo, "2026-10-17"))
        assertEquals(1, diasDeAlertaEvento("2026-10-18", activo, "2026-10-17"))
        assertEquals(7, diasDeAlertaEvento("2026-10-24", activo, "2026-10-17"))
        assertNull(diasDeAlertaEvento("2026-10-25", activo, "2026-10-17"))
        assertNull(diasDeAlertaEvento("2026-10-16", activo, "2026-10-17"))
    }

    /**
     * Qué comprueba: Consulta alertas con fechas imposibles o mal formadas y con oportunidades
     * finalizadas.
     * Resultado esperado: No se generan alertas para fechas inválidas ni estados descartado, cerrado
     * o activación realizada.
     */
    @Test fun omiteFechasInvalidasYEstadosTerminados() {
        assertNull(diasDeAlertaEvento("2026-02-31", activo, "2026-02-28"))
        assertNull(diasDeAlertaEvento("", activo, "2026-10-17"))
        assertNull(diasDeAlertaEvento("17/10/2026", activo, "2026-10-17"))
        listOf(EstadoOportunidad.DESCARTADO, EstadoOportunidad.CERRADO,
            EstadoOportunidad.ACTIVACION_REALIZADA).forEach { estado ->
            assertNull(diasDeAlertaEvento("2026-10-18", estado, "2026-10-17"))
        }
    }

    /**
     * Qué comprueba: Calcula distancias alrededor de año nuevo y de febrero de un año bisiesto.
     * Resultado esperado: La diferencia de días sigue siendo correcta al cambiar de mes o de año.
     */
    @Test fun calculaDiasAlCruzarMesYAnio() {
        assertEquals(1, diasDeAlertaEvento("2027-01-01", activo, "2026-12-31"))
        assertEquals(2, diasDeAlertaEvento("2024-03-01", activo, "2024-02-28"))
    }
}
