package com.agencia.atenas.data.oportunidades

import com.agencia.atenas.data.oportunidades.EstadoOportunidad
import com.agencia.atenas.data.oportunidades.estadosPermitidos
import org.junit.Assert.*
import org.junit.Test

class TransicionesEstadoTest {
    /**
     * Qué comprueba: Consulta los estados permitidos para un ejecutivo en distintas fases de
     * contacto.
     * Resultado esperado: Puede avanzar hacia propuesta o espera y volver a contacto realizado desde
     * espera.
     */
    @Test fun ejecutivoPuedeSaltarEntreEstadosDeGestion() {
        val opciones = estadosPermitidos(EstadoOportunidad.CONTACTO_PENDIENTE, false)
        assertTrue(opciones.contains(EstadoOportunidad.PROPUESTA_ENVIADA))
        assertTrue(opciones.contains(EstadoOportunidad.EN_ESPERA))
        assertTrue(estadosPermitidos(EstadoOportunidad.EN_ESPERA, false)
            .contains(EstadoOportunidad.CONTACTO_REALIZADO))
    }

    /**
     * Qué comprueba: Recorre los estados de un ejecutivo y comprueba las transiciones comerciales
     * restringidas.
     * Resultado esperado: No se permite confirmar ni descartar; una activación requiere confirmación
     * previa.
     */
    @Test fun ejecutivoNoPuedeConfirmarDescartarNiSaltarLaConfirmacion() {
        EstadoOportunidad.entries.forEach { actual ->
            val opciones = estadosPermitidos(actual, false)
            assertFalse(opciones.contains(EstadoOportunidad.CONFIRMADO))
            assertFalse(opciones.contains(EstadoOportunidad.DESCARTADO))
        }
        assertFalse(estadosPermitidos(EstadoOportunidad.EN_ESPERA, false)
            .contains(EstadoOportunidad.ACTIVACION_REALIZADA))
        assertEquals(listOf(EstadoOportunidad.ACTIVACION_REALIZADA),
            estadosPermitidos(EstadoOportunidad.CONFIRMADO, false))
    }

    /**
     * Qué comprueba: Consulta transiciones del supervisor en espera, cerrado y descartado, y también
     * el cierre para ejecutivo.
     * Resultado esperado: El supervisor puede confirmar o descartar, pero una oportunidad cerrada no
     * se reabre.
     */
    @Test fun supervisorResuelvePeroNoReabreUnaOportunidadCerrada() {
        val opciones = estadosPermitidos(EstadoOportunidad.EN_ESPERA, true)
        assertTrue(opciones.contains(EstadoOportunidad.CONFIRMADO))
        assertTrue(opciones.contains(EstadoOportunidad.DESCARTADO))
        assertTrue(estadosPermitidos(EstadoOportunidad.CERRADO, true).isEmpty())
        assertTrue(estadosPermitidos(EstadoOportunidad.CERRADO, false).isEmpty())
        assertEquals(listOf(EstadoOportunidad.CERRADO),
            estadosPermitidos(EstadoOportunidad.DESCARTADO, true))
    }

    /**
     * Qué comprueba: Recorre estados para ambos roles y consulta una activación ya realizada.
     * Resultado esperado: No se ofrece seleccionar el estado actual; una activación realizada solo
     * puede cerrarse.
     */
    @Test fun noSeOfreceElEstadoActualNiSeReabreUnResultado() {
        EstadoOportunidad.entries.forEach { actual ->
            assertFalse(estadosPermitidos(actual, true).contains(actual))
            assertFalse(estadosPermitidos(actual, false).contains(actual))
        }
        assertEquals(listOf(EstadoOportunidad.CERRADO),
            estadosPermitidos(EstadoOportunidad.ACTIVACION_REALIZADA, false))
    }
}
