package io.github.dwmrhnz.alight.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class AlertToneGeneratorTest {

    private val profiles = AlertToneProfile.entries

    private fun ShortArray.peak(): Int = maxOf { abs(it.toInt()) }

    @Test
    fun everyProfileProducesPcmMatchingItsDuration() {
        val expectedMs = mapOf(
            AlertToneProfile.STAGE_1_GENTLE to 1920L,
            AlertToneProfile.STAGE_2_URGENT to 1350L,
            AlertToneProfile.TEST_CHIME to 500L,
        )
        for (profile in profiles) {
            val pcm = AlertToneGenerator.generatePcm(profile)
            val expectedSamples = expectedMs.getValue(profile) * AlertToneGenerator.SAMPLE_RATE_HZ / 1000
            assertTrue("$profile is empty", pcm.isNotEmpty())
            assertEquals("$profile length", expectedSamples.toInt(), pcm.size)
            assertEquals(expectedMs.getValue(profile), AlertToneGenerator.durationMs(profile))
        }
    }

    @Test
    fun noSampleExceedsSafeHeadroom() {
        val limit = (Short.MAX_VALUE * 0.7).toInt()
        for (profile in profiles) {
            val pcm = AlertToneGenerator.generatePcm(profile)
            assertTrue("$profile clips: peak ${pcm.peak()}", pcm.all { abs(it.toInt()) <= limit })
        }
    }

    @Test
    fun everyProfileContainsToneAndSilence() {
        for (profile in profiles) {
            val pcm = AlertToneGenerator.generatePcm(profile)
            assertTrue("$profile has no signal", pcm.any { it.toInt() != 0 })
            assertTrue("$profile has no silence", pcm.any { it.toInt() == 0 })
        }
    }

    @Test
    fun waveformStartsAndEndsAtZero() {
        for (profile in profiles) {
            val pcm = AlertToneGenerator.generatePcm(profile)
            assertEquals("$profile first sample", 0, pcm.first().toInt())
            assertEquals("$profile last sample", 0, pcm.last().toInt())
        }
    }

    @Test
    fun urgentProfileIsLouderThanGentle() {
        val gentle = AlertToneGenerator.generatePcm(AlertToneProfile.STAGE_1_GENTLE).peak()
        val urgent = AlertToneGenerator.generatePcm(AlertToneProfile.STAGE_2_URGENT).peak()
        assertTrue("urgent $urgent should exceed gentle $gentle", urgent > gentle)
    }
}
