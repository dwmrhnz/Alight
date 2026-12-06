package io.github.dwmrhnz.alight.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.dwmrhnz.alight.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.alightDataStore: DataStore<Preferences> by preferencesDataStore(name = "alight_settings")

class SettingsDataStore(context: Context) {
    private val dataStore = context.applicationContext.alightDataStore

    val settings: Flow<UserSettings> = dataStore.data.map { prefs ->
        val defaults = UserSettings()
        var stage1 = prefs[STAGE1_KEY] ?: defaults.stage1RadiusMeters
        var stage2 = prefs[STAGE2_KEY] ?: defaults.stage2RadiusMeters
        if (stage1 <= stage2 || stage2 <= 0) {
            stage1 = defaults.stage1RadiusMeters
            stage2 = defaults.stage2RadiusMeters
        }
        UserSettings(
            favoriteStationIds = prefs[FAVORITES_KEY] ?: emptySet(),
            stage1RadiusMeters = stage1,
            stage2RadiusMeters = stage2,
        )
    }

    suspend fun toggleFavorite(stationId: String) {
        dataStore.edit { prefs ->
            val current = prefs[FAVORITES_KEY] ?: emptySet()
            prefs[FAVORITES_KEY] = if (stationId in current) current - stationId else current + stationId
        }
    }

    /** Rejects invalid values: stage2 must be positive and strictly smaller than stage1. */
    suspend fun updateRadius(stage1Meters: Int, stage2Meters: Int) {
        require(stage2Meters > 0) { "stage2Meters must be > 0" }
        require(stage1Meters > stage2Meters) { "stage1Meters must be greater than stage2Meters" }
        dataStore.edit { prefs ->
            prefs[STAGE1_KEY] = stage1Meters
            prefs[STAGE2_KEY] = stage2Meters
        }
    }

    private companion object {
        val FAVORITES_KEY = stringSetPreferencesKey("favorite_station_ids")
        val STAGE1_KEY = intPreferencesKey("stage1_radius_meters")
        val STAGE2_KEY = intPreferencesKey("stage2_radius_meters")
    }
}
