package io.github.dwmrhnz.alight.ui.settings

data class SettingsUiState(
    val stage1RadiusMeters: Int = 1500,
    val stage2RadiusMeters: Int = 500,
    val autoAdjustedNote: String? = null,
)
