package io.github.dwmrhnz.alight.data.model

import kotlinx.serialization.Serializable

@Serializable
data class StationCatalog(
    val lines: List<TransitLine>,
    val stations: List<Station>,
)
