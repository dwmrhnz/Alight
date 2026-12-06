package io.github.dwmrhnz.alight

import android.app.Application
import android.content.Context
import io.github.dwmrhnz.alight.data.local.SettingsDataStore
import io.github.dwmrhnz.alight.data.local.StationJsonLoader
import io.github.dwmrhnz.alight.data.repository.SettingsRepository
import io.github.dwmrhnz.alight.data.repository.StationRepository

class AppContainer(private val context: Context) {
    val stationJsonLoader: StationJsonLoader by lazy { StationJsonLoader(context.assets) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(context) }
    val stationRepository: StationRepository by lazy { StationRepository(stationJsonLoader) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(settingsDataStore) }
}

class AlightApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(applicationContext)
    }
}
