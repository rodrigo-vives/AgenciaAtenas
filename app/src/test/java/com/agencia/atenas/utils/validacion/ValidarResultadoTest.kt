package com.agencia.atenas.utils.validacion

import com.agencia.atenas.ui.oportunidades.resultado.ResultadoUiState
import com.agencia.atenas.utils.validacion.validarResultado
import org.junit.Assert.*
import org.junit.Test

class ValidarResultadoTest {
    private val base = ResultadoUiState(fechaRealizacion = "18/10/2026", evaluacion = "Resultado ficticio")
    /**
     * Qué comprueba: Valida un resultado con evaluación y fecha, sin indicadores numéricos.
     * Resultado esperado: Los indicadores opcionales pueden quedar sin información.
     */
    @Test fun permiteIndicadoresDesconocidos() {
        assertTrue(validarResultado(base, "2026-10-18").isEmpty())
    }
    /**
     * Qué comprueba: Valida una activación con fecha posterior al día de referencia y otra con fecha
     * inexistente.
     * Resultado esperado: Ambos casos marcan fechaRealizacion como incorrecta.
     */
    @Test fun rechazaFechaFuturaOImposible() {
        assertTrue(validarResultado(base.copy(fechaRealizacion = "19/10/2026"), "2026-10-18").containsKey("fechaRealizacion"))
        assertTrue(validarResultado(base.copy(fechaRealizacion = "31/02/2026"), "2026-10-18").containsKey("fechaRealizacion"))
    }
    /**
     * Qué comprueba: Prueba inscripciones negativas, decimales, no numéricas y mayores que el rango
     * permitido.
     * Resultado esperado: Cada valor produce error en el indicador en lugar de guardarse o truncarse.
     */
    @Test fun rechazaIndicadoresNegativosDecimalesODesbordados() {
        for (texto in listOf("-1", "1.5", "no sé", "99999999999999999")) {
            assertTrue(validarResultado(base.copy(inscripciones = texto), "2026-10-18").containsKey("inscripciones"))
        }
    }
    /**
     * Qué comprueba: Valida un resultado sin evaluación y con aprendizajes demasiado largos.
     * Resultado esperado: Se señalan ambos errores, conservando el texto escrito para corregirlo.
     */
    @Test fun exigeResultadoYLimitaTextoSinBorrarBorrador() {
        val borrador = base.copy(evaluacion = "", aprendizajes = "x".repeat(2001))
        val errores = validarResultado(borrador, "2026-10-18")
        assertTrue(errores.containsKey("evaluacion"))
        assertTrue(errores.containsKey("aprendizajes"))
        assertEquals(2001, borrador.aprendizajes.length)
    }
}
