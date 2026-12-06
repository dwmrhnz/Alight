package io.github.dwmrhnz.alight.service

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import io.github.dwmrhnz.alight.domain.PollingConfig

data class LocationFix(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val provider: String,
    val timeMs: Long,
)

internal object LocationFixSelector {

    private const val SIGNIFICANT_TIME_DELTA_MS = 30_000L
    private const val MAX_ACCEPTABLE_ACCURACY_DEGRADATION_METERS = 50f

    fun isBetterLocation(candidate: LocationFix, currentBest: LocationFix?): Boolean {
        if (currentBest == null) return true

        val timeDelta = candidate.timeMs - currentBest.timeMs
        if (timeDelta > SIGNIFICANT_TIME_DELTA_MS) return true
        if (timeDelta < -SIGNIFICANT_TIME_DELTA_MS) return false

        val isNewer = timeDelta > 0L
        val accuracyDelta = candidate.accuracyMeters - currentBest.accuracyMeters
        val isMoreAccurate = accuracyDelta < 0f
        val isNotLessAccurate = accuracyDelta <= 0f
        val isNotSignificantlyWorse = accuracyDelta <= MAX_ACCEPTABLE_ACCURACY_DEGRADATION_METERS
        val isSameOrGpsProvider = candidate.provider == currentBest.provider ||
            candidate.provider == LocationManager.GPS_PROVIDER

        return when {
            isMoreAccurate -> true
            isNewer && isNotLessAccurate -> true
            isNewer && isNotSignificantlyWorse && isSameOrGpsProvider -> true
            else -> false
        }
    }
}

class LocationTracker(context: Context) {

    private val locationManager =
        context.applicationContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private var isTracking = false
    private var currentConfig: PollingConfig? = null
    private var lastBestFix: LocationFix? = null
    private var onFixCallback: ((LocationFix) -> Unit)? = null
    private var onProviderChangedCallback: ((Boolean) -> Unit)? = null

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            val candidate = location.toLocationFix()
            if (LocationFixSelector.isBetterLocation(candidate, lastBestFix)) {
                lastBestFix = candidate
                onFixCallback?.invoke(candidate)
            }
        }

        override fun onProviderEnabled(provider: String) {
            onProviderChangedCallback?.invoke(isLocationProviderEnabled())
        }

        override fun onProviderDisabled(provider: String) {
            onProviderChangedCallback?.invoke(isLocationProviderEnabled())
        }
    }

    @SuppressLint("MissingPermission")
    fun start(
        config: PollingConfig,
        onLocationFix: (LocationFix) -> Unit,
        onProviderAvailabilityChanged: (Boolean) -> Unit = {},
    ) {
        if (isTracking) {
            stop()
        }

        onFixCallback = onLocationFix
        onProviderChangedCallback = onProviderAvailabilityChanged
        currentConfig = config
        isTracking = true

        val providers = availableTrackedProviders()
        if (providers.isEmpty()) {
            onProviderAvailabilityChanged(false)
            return
        }

        try {
            val nowMs = System.currentTimeMillis()
            for (provider in providers) {
                val lastKnown = locationManager.getLastKnownLocation(provider)
                if (lastKnown != null && (nowMs - lastKnown.time) <= LAST_KNOWN_MAX_AGE_MS) {
                    val candidate = lastKnown.toLocationFix()
                    if (LocationFixSelector.isBetterLocation(candidate, lastBestFix)) {
                        lastBestFix = candidate
                    }
                }
            }

            registerListeners(providers, config)
            lastBestFix?.let { onFixCallback?.invoke(it) }
        } catch (_: SecurityException) {
            stop()
        }
    }

    @SuppressLint("MissingPermission")
    fun updatePollingConfig(newConfig: PollingConfig) {
        if (!isTracking) return
        val existing = currentConfig
        if (existing != null &&
            existing.minTimeMs == newConfig.minTimeMs &&
            existing.minDistanceMeters == newConfig.minDistanceMeters
        ) {
            return
        }

        currentConfig = newConfig
        val providers = availableTrackedProviders()
        if (providers.isEmpty()) return

        try {
            locationManager.removeUpdates(locationListener)
            registerListeners(providers, newConfig)
        } catch (_: SecurityException) {
            stop()
        }
    }

    fun stop() {
        try {
            locationManager.removeUpdates(locationListener)
        } catch (_: SecurityException) {
            // Ignored when location permission was revoked while tracking.
        }
        isTracking = false
        lastBestFix = null
        currentConfig = null
        onFixCallback = null
        onProviderChangedCallback = null
    }

    fun isLocationProviderEnabled(): Boolean {
        val available = availableTrackedProviders()
        return available.any { provider ->
            runCatching { locationManager.isProviderEnabled(provider) }.getOrDefault(false)
        }
    }

    private fun availableTrackedProviders(): List<String> {
        val allProviders = locationManager.allProviders.toSet()
        return TRACKED_PROVIDERS.filter { it in allProviders }
    }

    @SuppressLint("MissingPermission")
    private fun registerListeners(providers: List<String>, config: PollingConfig) {
        for (provider in providers) {
            locationManager.requestLocationUpdates(
                provider,
                config.minTimeMs,
                config.minDistanceMeters,
                locationListener,
                Looper.getMainLooper(),
            )
        }
    }

    private fun Location.toLocationFix(): LocationFix = LocationFix(
        latitude = latitude,
        longitude = longitude,
        accuracyMeters = accuracy,
        provider = provider ?: UNKNOWN_PROVIDER,
        timeMs = time,
    )

    companion object {
        private const val LAST_KNOWN_MAX_AGE_MS = 120_000L
        private const val UNKNOWN_PROVIDER = "unknown"
        private val TRACKED_PROVIDERS = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
        )
    }
}
