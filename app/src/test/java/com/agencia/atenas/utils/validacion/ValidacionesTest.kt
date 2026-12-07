package com.agencia.atenas.utils.validacion

import com.agencia.atenas.ui.oportunidades.formulario.CrearUiState
import org.junit.Assert.*
import org.junit.Test
import com.agencia.atenas.data.oportunidades.EstadoOportunidad
import com.agencia.atenas.data.oportunidades.estadosPermitidos
import com.agencia.atenas.data.usuarios.cuentasIniciales
import com.agencia.atenas.utils.SesionActual
import com.agencia.atenas.utils.validacion.Fechas
import com.agencia.atenas.utils.validacion.validarCorreo
import com.agencia.atenas.utils.validacion.validarOportunidad
import com.agencia.atenas.utils.validacion.validarTelefono

class ValidacionesTest {
    private fun minimo() = CrearUiState(nombreOportunidad = "Feria de prueba",
        tipoOportunidad = "Feria empresarial", fechaInicio = "20/10/2026",
        fechaDeteccion = "17/10/2026", comuna = "Comuna de prueba", region = "Región de prueba",
        publicoEsperado = "Trabajadores")

    /**
     * Qué comprueba: Convierte fechas entre ISO y formato visible y prueba formatos estrictos y años
     * bisiestos.
     * Resultado esperado: Las fechas reales se convierten; las imposibles o mal formadas se rechazan
     * sin inventar otra fecha.
     */
    @Test fun fechasRealesYFormatoVisible() {
        assertEquals("2026-10-17", Fechas.aIso("17/10/2026"))
        assertEquals("17/10/2026", Fechas.visible("2026-10-17"))
        assertEquals("2026-10-17texto", Fechas.visible("2026-10-17texto"))
        assertEquals("fecha incorrecta", Fechas.visible("fecha incorrecta"))
        assertNull(Fechas.aIso("31/02/2026"))
        assertNull(Fechas.aIso("1/2/2026"))
        assertEquals("2024-02-29", Fechas.aIso("29/02/2024"))
        assertNull(Fechas.aIso("29/02/2025"))
    }
    /**
     * Qué comprueba: Valida una oportunidad mínima y datos de correo y teléfono vacíos.
     * Resultado esperado: Los datos opcionales desconocidos se admiten sin obligar a rellenarlos con
     * valores ficticios.
     */
    @Test fun permiteDatosDesconocidosSinInventarlos() {
        assertTrue(validarOportunidad(minimo()).isEmpty())
        assertTrue(validarCorreo(""))
        assertTrue(validarTelefono(""))
    }
    /**
     * Qué comprueba: Introduce término anterior al inicio, asistentes negativos, costo NaN y datos de
     * contacto mal formados.
     * Resultado esperado: Los errores se asocian a sus campos y los formatos de correo y teléfono
     * inválidos se rechazan.
     */
    @Test fun rechazaRangosYNumerosInvalidos() {
        val errores = validarOportunidad(minimo().copy(fechaTermino = "19/10/2026",
            cantidadAsistentes = "-1", costosReferenciales = "NaN"))
        assertTrue(errores.containsKey("fechaTermino"))
        assertTrue(errores.containsKey("cantidadAsistentes"))
        assertTrue(errores.containsKey("costosReferenciales"))
        assertFalse(validarCorreo("sin-arroba"))
        assertFalse(validarTelefono("abc12345678"))
    }
    /**
     * Qué comprueba: Inicia sesiones de ejecutivo y supervisor y consulta sus transiciones de estado.
     * Resultado esperado: El ejecutivo no confirma ni descarta; el supervisor puede confirmar y una
     * oportunidad cerrada no ofrece nuevas transiciones.
     */
    @Test fun ejecutivoNoConfirmaNiDescarta() {
        try {
            SesionActual.iniciar(cuentasIniciales().first { it.usuario == "ejecutivo1" }.copy(id = 2))
            EstadoOportunidad.entries.forEach { estado ->
                assertFalse(estadosPermitidos(estado).contains(EstadoOportunidad.CONFIRMADO))
                assertFalse(estadosPermitidos(estado).contains(EstadoOportunidad.DESCARTADO))
            }
            SesionActual.iniciar(cuentasIniciales().first { it.usuario == "admin" }.copy(id = 1))
            assertTrue(estadosPermitidos(EstadoOportunidad.EN_ESPERA).contains(EstadoOportunidad.CONFIRMADO))
            assertTrue(estadosPermitidos(EstadoOportunidad.CERRADO).isEmpty())
        } finally { SesionActual.cerrar() }
    }

    /**
     * Qué comprueba: Valida dos horarios sin fecha de término: uno invertido y otro creciente.
     * Resultado esperado: Se rechaza terminar antes de comenzar en el mismo día y se admite un
     * horario creciente.
     */
    @Test fun horarioSinFechaFinalSeValidaComoMismoDia() {
        val errores = validarOportunidad(minimo().copy(horario = "18:00 a 09:00"))
        assertTrue(errores.containsKey("horario"))
        assertFalse(validarOportunidad(minimo().copy(horario = "09:00 a 18:00")).containsKey("horario"))
    }

    /**
     * Qué comprueba: Valida una oportunidad con horario nocturno y fecha final al día siguiente.
     * Resultado esperado: Se acepta el cruce de medianoche cuando las fechas justifican ese orden de
     * horas.
     */
    @Test fun cruzarMedianocheRequiereUnaFechaPosterior() {
        val evento = minimo().copy(fechaTermino = "21/10/2026", horario = "23:00 a 01:00")
        assertTrue(validarOportunidad(evento).isEmpty())
    }
}
