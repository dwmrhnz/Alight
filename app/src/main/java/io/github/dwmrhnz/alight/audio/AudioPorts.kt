package io.github.dwmrhnz.alight.audio

import kotlinx.coroutines.flow.StateFlow

/** Seams over the Android-backed audio classes so [SmartAudioController] can be tested on the JVM. */
interface TonePlayback {
    fun play(profile: AlertToneProfile)
    fun stop()
}

interface HapticFeedback {
    fun startStage1()
    fun startStage2()
    fun playTestPulse()
    fun stop()
}

interface AudioOutputSource {
    val outputStatus: StateFlow<AudioOutputStatus>
    fun start()
    fun stop()
    fun refresh(): AudioOutputStatus
}
