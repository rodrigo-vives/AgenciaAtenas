package com.agencia.atenas.utils.fechas

import org.junit.Assert.*
import org.junit.Test
import com.agencia.atenas.utils.fechas.SituacionRecordatorio
import com.agencia.atenas.utils.fechas.situacionRecordatorio
import com.agencia.atenas.utils.validacion.validarSeguimiento

class RecordatoriosTest {
    /**
     * Qué comprueba: Clasifica recordatorios con fechas anterior, igual y posterior al día de
     * referencia.
     * Resultado esperado: Devuelve atrasado, hoy y pendiente respectivamente.
     */
    @Test fun separaAyerHoyYFechasFuturas() {
        assertEquals(SituacionRecordatorio.ATRASADO,
            situacionRecordatorio("2026-10-16", hoy = "2026-10-17"))
        assertEquals(SituacionRecordatorio.HOY,
            situacionRecordatorio("2026-10-17", hoy = "2026-10-17"))
        assertEquals(SituacionRecordatorio.PENDIENTE,
            situacionRecordatorio("2026-10-18", hoy = "2026-10-17"))
    }

    /**
     * Qué comprueba: Consulta recordatorios resueltos y fechas imposibles, vacías o mal formadas.
     * Resultado esperado: Devuelve null para que no se muestre un aviso que no corresponde.
     */
    @Test fun noAvisaDeTareasResueltasNiFechasInvalidas() {
        assertNull(situacionRecordatorio("2026-10-16", resuelto = true, hoy = "2026-10-17"))
        assertNull(situacionRecordatorio("2026-02-31", hoy = "2026-10-17"))
        assertNull(situacionRecordatorio("17/10/2026", hoy = "2026-10-17"))
        assertNull(situacionRecordatorio("", hoy = "2026-10-17"))
    }

    /**
     * Qué comprueba: Clasifica recordatorios en los dos lados de año nuevo.
     * Resultado esperado: Un día del año anterior se reconoce como atrasado y uno del siguiente como
     * pendiente.
     */
    @Test fun comparaCorrectamenteAlCambiarDeAnio() {
        assertEquals(SituacionRecordatorio.ATRASADO,
            situacionRecordatorio("2026-12-31", hoy = "2027-01-01"))
        assertEquals(SituacionRecordatorio.PENDIENTE,
            situacionRecordatorio("2027-01-01", hoy = "2026-12-31"))
    }

    /**
     * Qué comprueba: Completa solo acción futura, solo fecha y una combinación con fecha imposible.
     * Resultado esperado: Se marca el campo faltante o la fecha inválida: una tarea programada
     * necesita ambos datos válidos.
     */
    @Test fun proximaAccionYFechaDebenEstarJuntas() {
        assertTrue(validarSeguimiento("Llamada", "Sin respuesta", "Llamar", "", "")
            .containsKey("fechaProxima"))
        assertTrue(validarSeguimiento("Llamada", "Sin respuesta", "", "18/10/2026", "")
            .containsKey("proximaAccion"))
        assertTrue(validarSeguimiento("Llamada", "Sin respuesta", "Llamar", "31/02/2026", "")
            .containsKey("fechaProxima"))
    }

    /**
     * Qué comprueba: Valida una gestión sin resultado y otras con resultado, con o sin próxima tarea.
     * Resultado esperado: El resultado es obligatorio y programar otra acción continúa siendo
     * opcional.
     */
    @Test fun resolverExigeResultadoYPermiteProgramarOtraAccion() {
        assertTrue(validarSeguimiento("Llamar", "", "", "", "").containsKey("resultado"))
        assertTrue(validarSeguimiento("Llamar", "Confirmó recepción", "Enviar resumen", "18/10/2026", "").isEmpty())
        assertTrue(validarSeguimiento("Llamar", "Sin respuesta", "", "", "").isEmpty())
    }
}
