package io.github.dwmrhnz.alight.domain

data class PollingConfig(
    val minTimeMs: Long,
    val minDistanceMeters: Float,
    val tier: PollingTier,
)

enum class PollingTier {
    ACQUIRING,
    FAR,
    APPROACHING,
    CRITICAL,
}

object PollingPolicy {

    private const val CRITICAL_BUFFER_METERS = 500.0
    private const val APPROACHING_BUFFER_METERS = 3_000.0

    fun resolve(distanceMeters: Double?, stage1RadiusMeters: Int): PollingConfig {
        return when {
            distanceMeters == null || !distanceMeters.isFinite() -> PollingConfig(
                minTimeMs = 1_000L,
                minDistanceMeters = 0f,
                tier = PollingTier.ACQUIRING,
            )

            distanceMeters <= stage1RadiusMeters + CRITICAL_BUFFER_METERS -> PollingConfig(
                minTimeMs = 2_000L,
                minDistanceMeters = 5f,
                tier = PollingTier.CRITICAL,
            )

            distanceMeters <= stage1RadiusMeters + APPROACHING_BUFFER_METERS -> PollingConfig(
                minTimeMs = 5_000L,
                minDistanceMeters = 25f,
                tier = PollingTier.APPROACHING,
            )

            else -> PollingConfig(
                minTimeMs = 15_000L,
                minDistanceMeters = 100f,
                tier = PollingTier.FAR,
            )
        }
    }
}
