package io.github.dwmrhnz.alight.audio

import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Single owner of alert vibration. Calls are idempotent so the service can re-issue the current
 * stage on every GPS fix without restarting the pattern.
 */
class HapticController(context: Context) : HapticFeedback {

    private enum class Mode { IDLE, STAGE_1, STAGE_2 }

    private val vibrator: Vibrator? = resolveVibrator(context.applicationContext)

    private val lock = Any()
    private var mode = Mode.IDLE

    override fun startStage1() {
        synchronized(lock) {
            if (mode == Mode.STAGE_1) return
            if (vibrateSafely(STAGE_1_PATTERN, REPEAT_FROM_START)) mode = Mode.STAGE_1
        }
    }

    override fun startStage2() {
        synchronized(lock) {
            if (mode == Mode.STAGE_2) return
            // A new vibrate() call replaces the running Stage 1 waveform, no cancel gap needed.
            if (vibrateSafely(STAGE_2_PATTERN, REPEAT_FROM_START)) mode = Mode.STAGE_2
        }
    }

    /** One short pulse. Ignored while an alarm pattern is running so it never interrupts it. */
    override fun playTestPulse() {
        synchronized(lock) {
            if (mode != Mode.IDLE) return
            vibrateSafely(TEST_PATTERN, NO_REPEAT)
        }
    }

    override fun stop() {
        synchronized(lock) {
            mode = Mode.IDLE
            try {
                vibrator?.cancel()
            } catch (_: RuntimeException) {
                // Vibrator service gone; nothing left to cancel.
            }
        }
    }

    private fun vibrateSafely(pattern: LongArray, repeat: Int): Boolean {
        val target = vibrator?.takeIf { it.hasVibrator() } ?: return false
        return try {
            val effect = VibrationEffect.createWaveform(pattern, repeat)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                target.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
            } else {
                target.vibrate(effect)
            }
            true
        } catch (_: RuntimeException) {
            false
        }
    }

    private companion object {
        const val REPEAT_FROM_START = 0
        const val NO_REPEAT = -1

        /** Soft double tap, then a long calm gap. */
        val STAGE_1_PATTERN = longArrayOf(0L, 250L, 150L, 250L, 1400L)

        /** Long, insistent pulses with short gaps. */
        val STAGE_2_PATTERN = longArrayOf(0L, 600L, 250L, 600L, 250L)

        val TEST_PATTERN = longArrayOf(0L, 250L)

        fun resolveVibrator(context: Context): Vibrator? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                context.getSystemService(Vibrator::class.java)
            }
    }
}
