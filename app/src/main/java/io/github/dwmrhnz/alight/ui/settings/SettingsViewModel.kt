package io.github.dwmrhnz.alight.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.github.dwmrhnz.alight.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val note = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(settingsRepository.settingsFlow, note) { s, n ->
        SettingsUiState(s.stage1RadiusMeters, s.stage2RadiusMeters, n)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun onStage1RadiusChange(meters: Int) {
        val current = uiState.value
        val stage1 = meters.coerceIn(STAGE1_MIN, STAGE1_MAX)
        var stage2 = current.stage2RadiusMeters
        var adjusted = false
        if (stage1 - stage2 < MIN_GAP) {
            stage2 = (stage1 - MIN_GAP).coerceAtLeast(STAGE2_MIN)
            adjusted = true
        }
        persist(stage1, stage2, if (adjusted) "Stage 2 adjusted to $stage2 m (Stage 1 must stay $MIN_GAP m larger)" else null)
    }

    fun onStage2RadiusChange(meters: Int) {
        val current = uiState.value
        val stage2 = meters.coerceIn(STAGE2_MIN, STAGE2_MAX)
        var stage1 = current.stage1RadiusMeters
        var adjusted = false
        if (stage1 - stage2 < MIN_GAP) {
            stage1 = stage2 + MIN_GAP
            adjusted = true
        }
        persist(stage1, stage2, if (adjusted) "Stage 1 adjusted to $stage1 m (must stay $MIN_GAP m larger than Stage 2)" else null)
    }

    private fun persist(stage1: Int, stage2: Int, adjustedNote: String?) {
        note.value = adjustedNote
        viewModelScope.launch { settingsRepository.updateRadius(stage1, stage2) }
    }

    companion object {
        const val MIN_GAP = 200
        const val STAGE1_MIN = 500
        const val STAGE1_MAX = 3000
        const val STAGE2_MIN = 200
        const val STAGE2_MAX = 1500

        fun factory(settingsRepository: SettingsRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    SettingsViewModel(settingsRepository) as T
            }
    }
}
