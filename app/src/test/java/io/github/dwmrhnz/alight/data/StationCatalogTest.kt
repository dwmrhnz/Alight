package io.github.dwmrhnz.alight.data

import io.github.dwmrhnz.alight.data.model.StationCatalog
import io.github.dwmrhnz.alight.domain.DistanceCalculator
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class StationCatalogTest {

    private val catalog: StationCatalog by lazy {
        val file = File("src/main/assets/krl_jabodetabek.json")
        Json.decodeFromString<StationCatalog>(file.readText(Charsets.UTF_8))
    }

    @Test
    fun hasExactlyFiveLines() {
        assertEquals(
            setOf("bogor", "cikarang", "rangkasbitung", "tangerang", "tanjung_priok"),
            catalog.lines.map { it.id }.toSet(),
        )
        assertEquals(5, catalog.lines.size)
    }

    @Test
    fun lineColorHexesAreValid() {
        val hexRegex = Regex("^#[0-9A-Fa-f]{6}$")
        catalog.lines.forEach { line ->
            assertTrue(
                "Line ${line.id} has invalid colorHex: ${line.colorHex}",
                hexRegex.matches(line.colorHex),
            )
        }
    }

    @Test
    fun idsCodesAndNamesAreValidAndUnique() {
        val codeRegex = Regex("^[A-Z0-9]{2,5}$")
        val ids = catalog.stations.map { it.id }
        val normalizedCodes = catalog.stations.map { it.code.uppercase() }

        catalog.stations.forEach { s ->
            assertTrue("Station id is blank for ${s.name}", s.id.isNotBlank())
            assertTrue("Station name is blank for ${s.id}", s.name.isNotBlank())
            assertTrue("Station code is blank for ${s.id}", s.code.isNotBlank())
            assertEquals("Station code must be uppercase for ${s.id}", s.code.uppercase(), s.code)
            assertTrue(
                "Station code '${s.code}' for ${s.name} must be 2-5 alphanumeric chars",
                codeRegex.matches(s.code),
            )
        }

        assertEquals("Duplicate station ids detected", ids.size, ids.toSet().size)
        assertEquals("Duplicate station codes (case-insensitive) detected", normalizedCodes.size, normalizedCodes.toSet().size)
    }

    @Test
    fun lineIdsAreValid() {
        val valid = catalog.lines.map { it.id }.toSet()
        catalog.stations.forEach { s ->
            assertTrue("${s.id} has no lines", s.lineIds.isNotEmpty())
            assertTrue("${s.id} has invalid line", valid.containsAll(s.lineIds))
            assertEquals("${s.id} has duplicate lineIds", s.lineIds.size, s.lineIds.toSet().size)
        }
    }

    @Test
    fun coordinatesInsideJabodetabekBox() {
        catalog.stations.forEach { s ->
            assertTrue("${s.id} lat out of Jabodetabek bounds: ${s.latitude}", s.latitude in -6.70..-6.05)
            assertTrue("${s.id} lon out of Jabodetabek bounds: ${s.longitude}", s.longitude in 106.15..107.25)
        }
    }

    @Test
    fun noDistinctStationsCloserThan250Meters() {
        val stations = catalog.stations
        for (i in stations.indices) {
            for (j in i + 1 until stations.size) {
                val a = stations[i]
                val b = stations[j]
                val distance = DistanceCalculator.distanceMeters(
                    startLat = a.latitude,
                    startLon = a.longitude,
                    endLat = b.latitude,
                    endLon = b.longitude,
                )
                assertTrue(
                    "Stations ${a.code} (${a.name}) and ${b.code} (${b.name}) are too close: ${distance}m",
                    distance >= 250.0,
                )
            }
        }
    }

    @Test
    fun importantStationsPresent() {
        val codes = catalog.stations.map { it.code }.toSet()
        listOf("MRI", "UI", "DP", "DPB", "BOO", "JAKK", "THB", "JTK").forEach {
            assertTrue("$it missing", it in codes)
        }
    }

    @Test
    fun depokUsesOfficialCodeDpNotDpk() {
        val codes = catalog.stations.map { it.code }.toSet()
        assertFalse("Legacy code DPK should not exist", "DPK" in codes)

        val depok = catalog.stations.find { it.name == "Depok" }
        assertNotNull("Depok station must exist", depok)
        assertEquals("DP", depok!!.code)
    }

    @Test
    fun karetStationPresentWithValidCoordinates() {
        val karet = catalog.stations.find { it.name == "Karet" }
        assertNotNull("Karet station must exist", karet)
        assertEquals("KAT", karet!!.code)
        assertTrue("Karet lat out of expected range", karet.latitude in -6.205..-6.195)
        assertTrue("Karet lon out of expected range", karet.longitude in 106.810..106.820)
    }

    @Test
    fun transitStationsHaveMultipleLines() {
        val byCode = catalog.stations.associateBy { it.code }
        listOf("MRI", "THB", "DU", "KPB", "JAKK").forEach {
            assertTrue("$it should be transit", byCode.getValue(it).lineIds.size > 1)
        }
    }
}
