package io.github.dwmrhnz.alight.service

import android.location.LocationManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationFixSelectorTest {

    private fun fix(
        accuracy: Float = 15f,
        provider: String = LocationManager.GPS_PROVIDER,
        timeMs: Long = 100_000L,
    ) = LocationFix(
        latitude = -6.360431,
        longitude = 106.831782,
        accuracyMeters = accuracy,
        provider = provider,
        timeMs = timeMs,
    )

    @Test
    fun firstFixIsAlwaysAccepted() {
        assertTrue(LocationFixSelector.isBetterLocation(fix(), currentBest = null))
    }

    @Test
    fun significantlyNewerFixReplacesOldFixEvenIfLessAccurate() {
        val current = fix(accuracy = 10f, timeMs = 100_000L)
        val candidate = fix(accuracy = 80f, timeMs = 130_001L)
        assertTrue(LocationFixSelector.isBetterLocation(candidate, current))
    }

    @Test
    fun significantlyOlderFixIsRejectedEvenIfMoreAccurate() {
        val current = fix(accuracy = 50f, timeMs = 100_000L)
        val candidate = fix(accuracy = 5f, timeMs = 69_999L)
        assertFalse(LocationFixSelector.isBetterLocation(candidate, current))
    }

    @Test
    fun moreAccurateFixWithinWindowIsAccepted() {
        val current = fix(accuracy = 30f, timeMs = 100_000L)
        val candidate = fix(accuracy = 12f, timeMs = 95_000L)
        assertTrue(LocationFixSelector.isBetterLocation(candidate, current))
    }

    @Test
    fun newerFixWithEqualAccuracyIsAccepted() {
        val current = fix(accuracy = 20f, provider = LocationManager.GPS_PROVIDER, timeMs = 100_000L)
        val candidate = fix(accuracy = 20f, provider = LocationManager.NETWORK_PROVIDER, timeMs = 105_000L)
        assertTrue(LocationFixSelector.isBetterLocation(candidate, current))
    }

    @Test
    fun muchWorseAccuracyWithinWindowIsRejected() {
        val current = fix(accuracy = 15f, timeMs = 100_000L)
        val candidate = fix(accuracy = 66f, timeMs = 105_000L)
        assertFalse(LocationFixSelector.isBetterLocation(candidate, current))
    }

    @Test
    fun slightlyWorseNewerFixFromSameOrGpsProviderIsAccepted() {
        val current = fix(accuracy = 15f, provider = LocationManager.GPS_PROVIDER, timeMs = 100_000L)
        val sameProvider = fix(accuracy = 40f, provider = LocationManager.GPS_PROVIDER, timeMs = 105_000L)
        assertTrue(LocationFixSelector.isBetterLocation(sameProvider, current))

        val currentNetwork = fix(accuracy = 15f, provider = LocationManager.NETWORK_PROVIDER, timeMs = 100_000L)
        val gpsUpgrade = fix(accuracy = 45f, provider = LocationManager.GPS_PROVIDER, timeMs = 105_000L)
        assertTrue(LocationFixSelector.isBetterLocation(gpsUpgrade, currentNetwork))

        val networkDowngrade = fix(accuracy = 40f, provider = LocationManager.NETWORK_PROVIDER, timeMs = 105_000L)
        assertFalse(LocationFixSelector.isBetterLocation(networkDowngrade, current))
    }
}
