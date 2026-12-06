package io.github.dwmrhnz.alight.ui.home

import io.github.dwmrhnz.alight.data.model.Station
import io.github.dwmrhnz.alight.data.model.TransitLine

data class HomeUiState(
    val isLoading: Boolean = true,
    val lines: List<TransitLine> = emptyList(),
    val selectedLineId: String? = null,
    val searchQuery: String = "",
    val favoriteStations: List<Station> = emptyList(),
    val filteredStations: List<Station> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
)
