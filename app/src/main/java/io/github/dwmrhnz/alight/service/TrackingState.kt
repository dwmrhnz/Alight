package io.github.dwmrhnz.alight.service

import io.github.dwmrhnz.alight.audio.AudioOutputStatus
import io.github.dwmrhnz.alight.domain.AlertStage
import io.github.dwmrhnz.alight.domain.PollingTier

data class TrackingState(
    val isTracking: Boolean = false,
    val stationId: String? = null,
    val stationName: String? = null,
    val stationCode: String? = null,
    val stage1RadiusMeters: Int = 0,
    val stage2RadiusMeters: Int = 0,
    val distanceMeters: Double? = null,
    val accuracyMeters: Float? = null,
    val provider: String? = null,
    val lastUpdateTimeMs: Long? = null,
    val isLocationProviderEnabled: Boolean = true,
    val pollingTier: PollingTier = PollingTier.ACQUIRING,
    val alertStage: AlertStage = AlertStage.IDLE,
    val isAlertActive: Boolean = false,
    val isMuted: Boolean = false,
    val audioOutputStatus: AudioOutputStatus = AudioOutputStatus(),
)
