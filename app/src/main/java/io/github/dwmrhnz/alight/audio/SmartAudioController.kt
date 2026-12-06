package io.github.dwmrhnz.alight.audio

import android.content.Context
import io.github.dwmrhnz.alight.domain.AlertStage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Decides what the passenger hears and feels for each alert stage.
 *
 * Tones are only ever started while a private output (USB DAC, wired, Bluetooth) is connected, and
 * are stopped the moment it disappears, so a tone can never fall back to the loudspeaker. Haptics
 * run independently of the audio route and keep going after an unplug as the vibrate-only fallback.
 */
class SmartAudioController(
    private val outputSource: AudioOutputSource,
    private val tonePlayer: TonePlayback,
    private val hapticController: HapticFeedback,
    private val scope: CoroutineScope,
) {

    constructor(context: Context, scope: CoroutineScope) : this(
        outputSource = AudioOutputMonitor(context),
        tonePlayer = AlertTonePlayer(context),
        hapticController = HapticController(context),
        scope = scope,
    )

    private val lock = Any()
    private var collectorJob: Job? = null
    private var activeStage: AlertStage? = null

    val outputStatus: StateFlow<AudioOutputStatus>
        get() = outputSource.outputStatus

    fun start() {
        synchronized(lock) {
            if (collectorJob?.isActive == true) return
            outputSource.start()
            collectorJob = scope.launch {
                outputSource.outputStatus.collect { handleOutputStatusChange(it) }
            }
        }
    }

    internal fun handleOutputStatusChange(status: AudioOutputStatus) {
        synchronized(lock) {
            if (!status.isPrivateOutputConnected) {
                // Also covers a tone paused by transient focus loss, which must not resume on the speaker.
                tonePlayer.stop()
                return
            }
            val stage = activeStage ?: return
            tonePlayer.play(profileFor(stage))
        }
    }

    fun applyAlertStage(stage: AlertStage) {
        synchronized(lock) {
            when (stage) {
                AlertStage.STAGE_1_EARLY_WARNING -> {
                    activeStage = stage
                    hapticController.startStage1()
                }
                AlertStage.STAGE_2_FINAL_ALARM -> {
                    activeStage = stage
                    hapticController.startStage2()
                }
                AlertStage.IDLE, AlertStage.TRACKING -> {
                    stopAlert()
                    return
                }
            }
            playIfPrivate(profileFor(stage))
        }
    }

    fun triggerTestAlert() {
        synchronized(lock) {
            if (activeStage != null) return
            hapticController.playTestPulse()
            playIfPrivate(AlertToneProfile.TEST_CHIME)
        }
    }

    fun stopAlert() {
        synchronized(lock) {
            activeStage = null
            tonePlayer.stop()
            hapticController.stop()
        }
    }

    fun release() {
        synchronized(lock) {
            stopAlert()
            collectorJob?.cancel()
            collectorJob = null
            outputSource.stop()
        }
    }

    /** Re-reads the route right before playing so a stale status can never leak a tone. */
    private fun playIfPrivate(profile: AlertToneProfile) {
        if (outputSource.refresh().isPrivateOutputConnected) {
            tonePlayer.play(profile)
        } else {
            tonePlayer.stop()
        }
    }

    private fun profileFor(stage: AlertStage): AlertToneProfile = when (stage) {
        AlertStage.STAGE_2_FINAL_ALARM -> AlertToneProfile.STAGE_2_URGENT
        else -> AlertToneProfile.STAGE_1_GENTLE
    }
}
