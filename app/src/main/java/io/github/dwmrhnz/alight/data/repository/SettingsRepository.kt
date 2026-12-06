package io.github.dwmrhnz.alight.data.repository

import io.github.dwmrhnz.alight.data.local.SettingsDataStore
import io.github.dwmrhnz.alight.data.model.UserSettings
import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val dataStore: SettingsDataStore) {

    val settingsFlow: Flow<UserSettings> = dataStore.settings

    suspend fun toggleFavorite(stationId: String) = dataStore.toggleFavorite(stationId)

    suspend fun updateRadius(stage1Meters: Int, stage2Meters: Int) =
        dataStore.updateRadius(stage1Meters, stage2Meters)
}
