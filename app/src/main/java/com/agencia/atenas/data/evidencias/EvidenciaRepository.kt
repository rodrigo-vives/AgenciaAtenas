package com.agencia.atenas.data.evidencias

import android.content.Context
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.agencia.atenas.data.base.AppDatabase
import com.agencia.atenas.data.oportunidades.OportunidadLocalRepository
import com.agencia.atenas.data.oportunidades.OportunidadRepository

/**
 * Las fotos son archivos, no texto ni bitmaps dentro de SQLite.
 * filesDir es almacenamiento privado persistente: cerrar la app no borra las fotos.
 * Cada carpeta usa el ID de una oportunidad; no depende de nombres que se pueden repetir.
 * Consultamos Room antes de cada operación para aplicar los mismos permisos del detalle.
 */
class EvidenciaRepository(
    context: Context,
    db: AppDatabase? = null,
    private val raiz: File = File(context.filesDir, if (db == null) "evidencias_backend" else "evidencias")
) {
    // Los valores por defecto son los de la app. Las pruebas pueden usar su propia
    // base y carpeta para comprobar persistencia sin tocar las fotos del usuario.
    // Los IDs remotos pueden coincidir con IDs locales de otra oportunidad.
    // La carpeta nueva conserva las fotos antiguas sin mezclarlas con el servidor.
    private val comprobarAcceso: suspend (Int) -> Unit = if (db == null) {
        { id -> OportunidadRepository().obtener(id); Unit }
    } else {
        { id -> OportunidadLocalRepository(db).obtener(id); Unit }
    }

    private fun carpeta(id: Int) = File(raiz, id.toString())

    suspend fun listar(id: Int): List<String> = withContext(Dispatchers.IO) {
        comprobarAcceso(id)
        // Solo se muestran capturas confirmadas. Una cámara cancelada no deja evidencia.
        carpeta(id).listFiles().orEmpty()
            .filter { it.extension == "jpg" && it.length() > 0 }
            .sortedByDescending { it.lastModified() }.map { it.absolutePath }
    }

    suspend fun preparar(id: Int): String = withContext(Dispatchers.IO) {
        comprobarAcceso(id)
        val directorio = carpeta(id)
        check(directorio.isDirectory || directorio.mkdirs()) { "No se pudo crear la carpeta de fotos" }
        // UUID evita sobrescribir una foto anterior. pending indica captura aún sin confirmar.
        File(directorio, "${UUID.randomUUID()}.pending").apply {
            check(createNewFile()) { "No se pudo preparar la fotografía" }
        }.absolutePath
    }

    suspend fun finalizar(id: Int, ruta: String, capturada: Boolean) = withContext(Dispatchers.IO) {
        val archivo = File(ruta)
        // El callback solo puede operar dentro de la carpeta que corresponde a este ID.
        require(archivo.canonicalFile.parentFile == carpeta(id).canonicalFile && archivo.extension == "pending")
        if (!capturada) {
            archivo.delete()
            return@withContext
        }
        try {
            comprobarAcceso(id)
            check(archivo.length() > 0) { "La cámara no entregó una fotografía" }
            check(archivo.renameTo(File(archivo.parentFile, "${archivo.nameWithoutExtension}.jpg"))) {
                "No se pudo conservar la fotografía"
            }
        } catch (e: Exception) {
            archivo.delete()
            throw e
        }
    }
}
