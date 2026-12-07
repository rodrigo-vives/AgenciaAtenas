package com.agencia.atenas.utils.validacion

import com.agencia.atenas.ui.catalogos.CatalogoUiState
import com.agencia.atenas.utils.validacion.validarCatalogo
import org.junit.Assert.*
import org.junit.Test

class ValidarCatalogoTest {
    /**
     * Qué comprueba: Valida una organización con nombre, otra sin él y otra con rubro excesivo.
     * Resultado esperado: El nombre basta para el mínimo válido, su ausencia se marca y los textos
     * tienen límites.
     */
    @Test fun organizacionSoloExigeNombreYLimitaLongitudes() {
        assertTrue(validarCatalogo(CatalogoUiState(nombre = "Organización ficticia"), false).isEmpty())
        assertTrue(validarCatalogo(CatalogoUiState(), false).containsKey("nombre"))
        assertTrue(validarCatalogo(CatalogoUiState(nombre = "A", rubro = "x".repeat(121)), false).containsKey("rubro"))
    }

    /**
     * Qué comprueba: Valida contactos con ID de organización negativo y positivo.
     * Resultado esperado: La relación inválida se marca y la organización válida permite superar esa
     * validación.
     */
    @Test fun contactoRequiereOrganizacionValida() {
        assertTrue(validarCatalogo(CatalogoUiState(nombre = "Contacto", organizacionId = -1), true).containsKey("organizacion"))
        assertTrue(validarCatalogo(CatalogoUiState(nombre = "Contacto", organizacionId = 1), true).isEmpty())
    }

    /**
     * Qué comprueba: Introduce correo y teléfono incorrectos en un contacto.
     * Resultado esperado: El mapa de errores identifica ambos campos por separado.
     */
    @Test fun contactoNoAceptaCorreoNiTelefonoConFormatoInvalido() {
        val errores = validarCatalogo(CatalogoUiState(nombre = "Contacto", organizacionId = 1,
            correo = "no-es-correo", telefono = "abc"), true)
        assertTrue(errores.containsKey("correo"))
        assertTrue(errores.containsKey("telefono"))
    }

    /**
     * Qué comprueba: Ejecuta validaciones sobre un contacto incompleto con correo incorrecto.
     * Resultado esperado: Nombre y correo escritos permanecen intactos: validar no modifica el
     * borrador.
     */
    @Test fun validarNoBorraLosDatosDelBorrador() {
        val borrador = CatalogoUiState(nombre = "Contacto", correo = "incorrecto")
        validarCatalogo(borrador, true)
        assertEquals("Contacto", borrador.nombre)
        assertEquals("incorrecto", borrador.correo)
    }

    /**
     * Qué comprueba: Prueba una URL HTTPS válida, un esquema javascript y observaciones demasiado
     * largas.
     * Resultado esperado: Se admite la URL válida y se marcan el sitio no permitido y el exceso de
     * observaciones.
     */
    @Test fun validaSitioWebYTextosComplementarios() {
        val correcto = CatalogoUiState(nombre = "Organización", sitioWeb = "https://example.invalid")
        assertTrue(validarCatalogo(correcto, false).isEmpty())
        assertTrue(validarCatalogo(correcto.copy(sitioWeb = "javascript:alert(1)"), false).containsKey("sitioWeb"))
        assertTrue(validarCatalogo(correcto.copy(observaciones = "x".repeat(2001)), false).containsKey("observaciones"))
    }
}
