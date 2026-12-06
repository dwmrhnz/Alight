package io.github.dwmrhnz.alight.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PollingPolicyTest {

    @Test
    fun nullDistanceResolvesToAcquiring() {
        val config = PollingPolicy.resolve(distanceMeters = null, stage1RadiusMeters = 1_500)
        assertEquals(PollingTier.ACQUIRING, config.tier)
        assertEquals(1_000L, config.minTimeMs)
        assertEquals(0f, config.minDistanceMeters, 0f)
    }

    @Test
    fun boundariesWithStage1Radius1000m() {
        val stage1 = 1_000

        // Critical boundary: <= 1500.0
        val criticalInside = PollingPolicy.resolve(0.0, stage1)
        assertEquals(PollingTier.CRITICAL, criticalInside.tier)
        assertEquals(2_000L, criticalInside.minTimeMs)
        assertEquals(5f, criticalInside.minDistanceMeters, 0f)

        val criticalExact = PollingPolicy.resolve(1_500.0, stage1)
        assertEquals(PollingTier.CRITICAL, criticalExact.tier)

        // Approaching boundary: (1500.0, 4000.0]
        val approachingJustAboveCritical = PollingPolicy.resolve(1_500.1, stage1)
        assertEquals(PollingTier.APPROACHING, approachingJustAboveCritical.tier)
        assertEquals(5_000L, approachingJustAboveCritical.minTimeMs)
        assertEquals(25f, approachingJustAboveCritical.minDistanceMeters, 0f)

        val approachingExact = PollingPolicy.resolve(4_000.0, stage1)
        assertEquals(PollingTier.APPROACHING, approachingExact.tier)

        // Far: > 4000.0
        val farJustAbove = PollingPolicy.resolve(4_000.1, stage1)
        assertEquals(PollingTier.FAR, farJustAbove.tier)
        assertEquals(15_000L, farJustAbove.minTimeMs)
        assertEquals(100f, farJustAbove.minDistanceMeters, 0f)
    }

    @Test
    fun boundariesWithStage1Radius3000m() {
        val stage1 = 3_000

        // Critical boundary: <= 3500.0
        assertEquals(PollingTier.CRITICAL, PollingPolicy.resolve(3_500.0, stage1).tier)

        // Approaching boundary: (3500.0, 6000.0]
        assertEquals(PollingTier.APPROACHING, PollingPolicy.resolve(3_500.1, stage1).tier)
        assertEquals(PollingTier.APPROACHING, PollingPolicy.resolve(6_000.0, stage1).tier)

        // Far: > 6000.0
        assertEquals(PollingTier.FAR, PollingPolicy.resolve(6_000.1, stage1).tier)
    }
}
