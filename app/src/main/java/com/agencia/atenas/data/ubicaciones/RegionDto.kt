package com.agencia.atenas.data.ubicaciones

import com.google.gson.annotations.SerializedName
import java.text.Normalizer
import java.util.Locale

/** Forma de la respuesta pública de MINVU; no son tablas ni datos del backend propio. */
data class RespuestaUbicacionesDto(
    val features: List<ComunaExternaDto>? = null,
    val error: ErrorUbicacionesDto? = null,
    val exceededTransferLimit: Boolean = false
)
data class ComunaExternaDto(val attributes: AtributosComunaDto?)
data class AtributosComunaDto(
    @SerializedName("CUT_REG") val codigoRegion: String?,
    @SerializedName("REGION") val region: String?,
    @SerializedName("CUT_COM") val codigoComuna: String?,
    @SerializedName("COMUNA") val comuna: String?
)
data class ErrorUbicacionesDto(val code: Int?, val message: String?)

/** Modelo sencillo que reciben los selectores, una vez agrupada la respuesta. */
data class RegionDto(val codigo: String, val nombre: String, val comunas: List<String>)

fun claveNombreUbicacion(valor: String): String = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
    .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")

/** Reconoce nombres anteriores como Metropolitana sin reescribir los valores guardados. */
fun claveRegion(valor: String): String {
    val nombre = claveNombreUbicacion(valor).removePrefix("region ").removePrefix("de ")
    return when {
        nombre.contains("metropolitana") -> "metropolitana"
        nombre.contains("higgins") -> "ohiggins"
        nombre.startsWith("aysen") || nombre.startsWith("aisen") -> "aysen"
        nombre.startsWith("magallanes") -> "magallanes"
        else -> nombre.removePrefix("la ")
    }
}

fun mismaRegion(anterior: String, nueva: String): Boolean = claveRegion(anterior) == claveRegion(nueva)
fun buscarRegion(regiones: List<RegionDto>, nombre: String): RegionDto? =
    regiones.firstOrNull { mismaRegion(it.nombre, nombre) }

/** Se usa solo cuando el usuario cambia la región; nunca al cargar una edición. */
fun comunaAlCambiarRegion(anterior: String, nueva: String, comuna: String): String =
    if (mismaRegion(anterior, nueva)) comuna else ""
