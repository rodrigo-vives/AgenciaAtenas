package com.agencia.atenas.ui.ubicaciones

import com.agencia.atenas.data.ubicaciones.RegionDto

data class UbicacionesUiState(
    val regiones: List<RegionDto> = emptyList(),
    val cargando: Boolean = true,
    val error: String = ""
)
