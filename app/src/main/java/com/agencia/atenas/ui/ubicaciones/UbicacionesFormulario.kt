package com.agencia.atenas.ui.ubicaciones

import com.agencia.atenas.data.ubicaciones.UbicacionesRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

/** Estado reutilizable que pertenece al scope del ViewModel de cada formulario.
 * Cargar la lista nunca cambia la región/comuna del borrador: editar conserva sus datos.
 */
class UbicacionesFormulario(private val scope: CoroutineScope,
    private val repository: UbicacionesRepository = UbicacionesRepository.compartido) {
    private val _estado = MutableStateFlow(UbicacionesUiState())
    val estado = _estado.asStateFlow()
    private var consulta: Job? = null

    init { cargar(false) }
    fun reintentar() = cargar(true)
    private fun cargar(forzar: Boolean) {
        consulta?.cancel()
        consulta = scope.launch {
            _estado.update { it.copy(cargando = true, error = "") }
            try {
                val regiones = repository.obtener(forzar)
                _estado.value = UbicacionesUiState(regiones = regiones, cargando = false)
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                _estado.update { it.copy(cargando = false,
                    error = "No se pudieron cargar las regiones y comunas. Puedes reintentar o escribirlas a mano.") }
            }
        }
    }
}
