package io.github.dwmrhnz.alight.domain

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object DistanceCalculator {

    private const val EARTH_RADIUS_METERS = 6_371_000.0

    fun distanceMeters(
        startLat: Double,
        startLon: Double,
        endLat: Double,
        endLon: Double,
    ): Double {
        if (startLat == endLat && startLon == endLon) {
            return 0.0
        }

        val dLat = toRadians(endLat - startLat)
        val dLon = toRadians(endLon - startLon)
        val lat1 = toRadians(startLat)
        val lat2 = toRadians(endLat)

        val sinHalfLat = sin(dLat / 2.0)
        val sinHalfLon = sin(dLon / 2.0)

        val a = (sinHalfLat * sinHalfLat + cos(lat1) * cos(lat2) * sinHalfLon * sinHalfLon)
            .coerceIn(0.0, 1.0)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))

        return EARTH_RADIUS_METERS * c
    }

    private fun toRadians(degrees: Double): Double = degrees * (PI / 180.0)
}
