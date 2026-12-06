package io.github.dwmrhnz.alight.data.local

import android.content.res.AssetManager
import io.github.dwmrhnz.alight.data.model.StationCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class StationJsonLoader(
    private val assets: AssetManager,
    private val fileName: String = "krl_jabodetabek.json",
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()

    @Volatile
    private var cached: StationCatalog? = null

    suspend fun load(): StationCatalog {
        cached?.let { return it }
        return mutex.withLock {
            cached ?: withContext(Dispatchers.IO) {
                assets.open(fileName).bufferedReader(Charsets.UTF_8).use { reader ->
                    json.decodeFromString<StationCatalog>(reader.readText())
                }
            }.also { cached = it }
        }
    }
}
