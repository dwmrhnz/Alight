package io.github.dwmrhnz.alight.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DistanceCalculatorTest {

    @Test
    fun identicalCoordinatesReturnZero() {
        val distance = DistanceCalculator.distanceMeters(
            startLat = -6.360431,
            startLon = 106.831782,
            endLat = -6.360431,
            endLon = 106.831782,
        )
        assertEquals(0.0, distance, 0.0)
    }

    @Test
    fun bogorToCilebutMatchesRealWorldDistance() {
        // Bogor (-6.5957, 106.7905) -> Cilebut (-6.5305, 106.8005), ~7.33 km
        val distance = DistanceCalculator.distanceMeters(
            startLat = -6.5957,
            startLon = 106.7905,
            endLat = -6.5305,
            endLon = 106.8005,
        )
        assertEquals(7_333.0, distance, 150.0)
    }

    @Test
    fun shortRangeDistanceMatchesExpectedMeters() {
        // Universitas Indonesia (-6.360431, 106.831782) -> Pondok Cina (-6.369059, 106.832084), ~960 m
        val uiToPoc = DistanceCalculator.distanceMeters(
            startLat = -6.360431,
            startLon = 106.831782,
            endLat = -6.369059,
            endLon = 106.832084,
        )
        assertTrue("Expected ~960 m, got $uiToPoc", uiToPoc in 900.0..1_020.0)

        // ~500 m north-south shift (approx 0.0045 deg latitude)
        val halfKm = DistanceCalculator.distanceMeters(
            startLat = -6.2100,
            startLon = 106.8500,
            endLat = -6.2055,
            endLon = 106.8500,
        )
        assertEquals(500.4, halfKm, 15.0)
    }

    @Test
    fun distanceIsSymmetric() {
        val ab = DistanceCalculator.distanceMeters(-6.5957, 106.7905, -6.21017, 106.849935)
        val ba = DistanceCalculator.distanceMeters(-6.21017, 106.849935, -6.5957, 106.7905)
        assertEquals(ab, ba, 1e-6)
    }
}
