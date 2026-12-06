package io.github.dwmrhnz.alight.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.github.dwmrhnz.alight.data.model.TransitLine
import io.github.dwmrhnz.alight.data.repository.SettingsRepository
import io.github.dwmrhnz.alight.data.repository.StationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val stationRepository: StationRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val lines = MutableStateFlow<List<TransitLine>?>(null)
    private val searchQuery = MutableStateFlow("")
    private val selectedLineId = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            lines.value = runCatching { stationRepository.getLines() }.getOrDefault(emptyList())
        }
    }

    val uiState: StateFlow<HomeUiState> = combine(
        lines,
        searchQuery,
        selectedLineId,
        settingsRepository.settingsFlow,
    ) { loadedLines, query, lineId, settings ->
        if (loadedLines == null) {
            HomeUiState()
        } else {
            val all = stationRepository.getAllStations()
            val favorites = all
                .filter { it.id in settings.favoriteStationIds }
                .sortedWith(compareBy({ it.name }, { it.code }))
            HomeUiState(
                isLoading = false,
                lines = loadedLines,
                selectedLineId = lineId,
                searchQuery = query,
                favoriteStations = favorites,
                filteredStations = stationRepository.searchStations(query, lineId),
                favoriteIds = settings.favoriteStationIds,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun onSearchQueryChange(query: String) = searchQuery.update { query }

    fun onLineSelected(lineId: String?) = selectedLineId.update { lineId }

    fun onToggleFavorite(stationId: String) {
        viewModelScope.launch { settingsRepository.toggleFavorite(stationId) }
    }

    companion object {
        fun factory(
            stationRepository: StationRepository,
            settingsRepository: SettingsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                HomeViewModel(stationRepository, settingsRepository) as T
        }
    }
}
