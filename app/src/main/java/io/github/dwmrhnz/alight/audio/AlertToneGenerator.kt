package io.github.dwmrhnz.alight.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Synthesizes alert tones as 16-bit mono PCM. Kept free of android.* so it runs on the plain JVM.
 *
 * Every note gets a raised-cosine fade-in/fade-out so the waveform starts and ends at exactly zero;
 * a hard edge is audible as a click on sensitive IEMs.
 */
object AlertToneGenerator {

    const val SAMPLE_RATE_HZ = 44_100

    private const val FADE_MS = 18

    private const val PEAK_GENTLE = 0.35
    private const val PEAK_URGENT = 0.55

    private const val C5 = 523.25
    private const val E5 = 659.25
    private const val G5 = 783.99
    private const val A5 = 880.0
    private const val C6 = 1046.5

    /** A note when [frequencyHz] is set, silence otherwise. */
    private class Segment(val durationMs: Int, val frequencyHz: Double? = null)

    private fun note(frequencyHz: Double, durationMs: Int) = Segment(durationMs, frequencyHz)
    private fun rest(durationMs: Int) = Segment(durationMs)

    private val STAGE_1_SEGMENTS = listOf(
        note(C5, 180), rest(120), note(E5, 220), rest(1400),
    )

    private val STAGE_2_SEGMENTS = listOf(
        note(A5, 150), rest(90), note(A5, 150), rest(90), note(C6, 220), rest(650),
    )

    private val TEST_CHIME_SEGMENTS = listOf(
        note(E5, 140), rest(80), note(G5, 180), rest(100),
    )

    fun generatePcm(profile: AlertToneProfile): ShortArray {
        val segments = segmentsFor(profile)
        val peak = if (profile == AlertToneProfile.STAGE_2_URGENT) PEAK_URGENT else PEAK_GENTLE

        val totalSamples = segments.sumOf { samplesFor(it.durationMs) }
        val pcm = ShortArray(totalSamples)
        var offset = 0
        for (segment in segments) {
            val count = samplesFor(segment.durationMs)
            segment.frequencyHz?.let { writeTone(pcm, offset, count, it, peak) }
            offset += count
        }
        return pcm
    }

    /** Duration of one cycle (or the whole one-shot) in milliseconds. */
    fun durationMs(profile: AlertToneProfile): Long =
        segmentsFor(profile).sumOf { it.durationMs.toLong() }

    private fun segmentsFor(profile: AlertToneProfile): List<Segment> = when (profile) {
        AlertToneProfile.STAGE_1_GENTLE -> STAGE_1_SEGMENTS
        AlertToneProfile.STAGE_2_URGENT -> STAGE_2_SEGMENTS
        AlertToneProfile.TEST_CHIME -> TEST_CHIME_SEGMENTS
    }

    private fun samplesFor(durationMs: Int): Int = durationMs * SAMPLE_RATE_HZ / 1000

    private fun writeTone(
        target: ShortArray,
        offset: Int,
        count: Int,
        frequencyHz: Double,
        peak: Double,
    ) {
        val fadeSamples = min(samplesFor(FADE_MS), count / 2).coerceAtLeast(1)
        val amplitude = peak * Short.MAX_VALUE
        val phaseStep = 2.0 * PI * frequencyHz / SAMPLE_RATE_HZ
        for (i in 0 until count) {
            val edgeDistance = min(i, count - 1 - i)
            val envelope = if (edgeDistance >= fadeSamples) {
                1.0
            } else {
                0.5 * (1.0 - cos(PI * edgeDistance / fadeSamples))
            }
            target[offset + i] = (amplitude * envelope * sin(phaseStep * i)).roundToInt().toShort()
        }
    }
}
