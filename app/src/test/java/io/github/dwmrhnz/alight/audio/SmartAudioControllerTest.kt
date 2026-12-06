package io.github.dwmrhnz.alight.audio

import io.github.dwmrhnz.alight.domain.AlertStage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SmartAudioControllerTest {

    private class FakeOutputSource(initial: AudioOutputStatus) : AudioOutputSource {
        private val _status = MutableStateFlow(initial)
        override val outputStatus: StateFlow<AudioOutputStatus> = _status.asStateFlow()

        /** What the next [refresh] reads from the "hardware". */
        var hardwareStatus: AudioOutputStatus = initial
        var startCount = 0
        var stopCount = 0

        override fun start() {
            startCount++
        }

        override fun stop() {
            stopCount++
        }

        override fun refresh(): AudioOutputStatus {
            _status.value = hardwareStatus
            return hardwareStatus
        }

        /** Simulates the AudioDeviceCallback firing after a hot-plug / hot-unplug. */
        fun emit(status: AudioOutputStatus) {
            hardwareStatus = status
            _status.value = status
        }
    }

    private class FakeTonePlayer : TonePlayback {
        val played = mutableListOf<AlertToneProfile>()
        var stopCount = 0
        var current: AlertToneProfile? = null

        override fun play(profile: AlertToneProfile) {
            played += profile
            current = profile
        }

        override fun stop() {
            stopCount++
            current = null
        }
    }

    private class FakeHaptics : HapticFeedback {
        val calls = mutableListOf<String>()
        var stopCount = 0

        override fun startStage1() {
            calls += STAGE_1
        }

        override fun startStage2() {
            calls += STAGE_2
        }

        override fun playTestPulse() {
            calls += TEST
        }

        override fun stop() {
            stopCount++
        }
    }

    private lateinit var scope: CoroutineScope
    private lateinit var output: FakeOutputSource
    private lateinit var tone: FakeTonePlayer
    private lateinit var haptics: FakeHaptics
    private lateinit var controller: SmartAudioController

    @Before
    fun setUp() {
        scope = CoroutineScope(Job() + Dispatchers.Unconfined)
        tone = FakeTonePlayer()
        haptics = FakeHaptics()
    }

    @After
    fun tearDown() {
        scope.cancel()
    }

    private fun build(initial: AudioOutputStatus) {
        output = FakeOutputSource(initial)
        controller = SmartAudioController(output, tone, haptics, scope)
    }

    // --- Stage alerts with a private output ---

    @Test
    fun stage1WithUsbDacPlaysGentleToneAndHaptics() {
        build(DAC)
        controller.applyAlertStage(AlertStage.STAGE_1_EARLY_WARNING)

        assertEquals(listOf(STAGE_1), haptics.calls)
        assertEquals(listOf(AlertToneProfile.STAGE_1_GENTLE), tone.played)
    }

    @Test
    fun stage2WithUsbDacPlaysUrgentToneAndHaptics() {
        build(DAC)
        controller.applyAlertStage(AlertStage.STAGE_2_FINAL_ALARM)

        assertEquals(listOf(STAGE_2), haptics.calls)
        assertEquals(listOf(AlertToneProfile.STAGE_2_URGENT), tone.played)
    }

    // --- Anti speaker leak ---

    @Test
    fun stage1WithSpeakerOnlyVibratesWithoutTone() {
        build(SPEAKER)
        controller.applyAlertStage(AlertStage.STAGE_1_EARLY_WARNING)

        assertEquals(listOf(STAGE_1), haptics.calls)
        assertTrue(tone.played.isEmpty())
    }

    @Test
    fun stage2WithSpeakerOnlyVibratesWithoutTone() {
        build(SPEAKER)
        controller.applyAlertStage(AlertStage.STAGE_2_FINAL_ALARM)

        assertEquals(listOf(STAGE_2), haptics.calls)
        assertTrue(tone.played.isEmpty())
    }

    @Test
    fun staleConnectedStatusIsIgnoredWhenFreshRefreshSaysSpeaker() {
        build(DAC)
        output.hardwareStatus = SPEAKER // unplugged, callback not delivered yet
        controller.applyAlertStage(AlertStage.STAGE_2_FINAL_ALARM)

        assertTrue(tone.played.isEmpty())
        assertEquals(listOf(STAGE_2), haptics.calls)
    }

    // --- Hot unplug / hot plug ---

    @Test
    fun hotUnplugDuringAlarmStopsToneButKeepsHaptics() {
        build(DAC)
        controller.applyAlertStage(AlertStage.STAGE_2_FINAL_ALARM)
        val stopsBefore = tone.stopCount

        controller.handleOutputStatusChange(SPEAKER)

        assertEquals(stopsBefore + 1, tone.stopCount)
        assertEquals(null, tone.current)
        assertEquals(0, haptics.stopCount)
    }

    @Test
    fun hotPlugDuringAlarmStartsStageTone() {
        build(SPEAKER)
        controller.applyAlertStage(AlertStage.STAGE_1_EARLY_WARNING)
        assertTrue(tone.played.isEmpty())

        controller.handleOutputStatusChange(DAC)

        assertEquals(listOf(AlertToneProfile.STAGE_1_GENTLE), tone.played)
    }

    @Test
    fun hotPlugAfterMuteDoesNotPlayTone() {
        build(SPEAKER)
        controller.applyAlertStage(AlertStage.STAGE_1_EARLY_WARNING)
        controller.stopAlert()

        controller.handleOutputStatusChange(DAC)

        assertTrue(tone.played.isEmpty())
        assertEquals(1, haptics.stopCount)
    }

    @Test
    fun collectorReactsToHotUnplugAndHotPlug() {
        build(DAC)
        controller.start()
        controller.applyAlertStage(AlertStage.STAGE_2_FINAL_ALARM)
        assertEquals(AlertToneProfile.STAGE_2_URGENT, tone.current)

        output.emit(SPEAKER)
        assertEquals(null, tone.current)
        assertEquals(0, haptics.stopCount)

        output.emit(BLUETOOTH)
        assertEquals(AlertToneProfile.STAGE_2_URGENT, tone.current)
    }

    @Test
    fun idleOrTrackingStageStopsEverything() {
        build(DAC)
        controller.applyAlertStage(AlertStage.STAGE_1_EARLY_WARNING)
        controller.applyAlertStage(AlertStage.TRACKING)

        assertEquals(null, tone.current)
        assertEquals(1, haptics.stopCount)

        controller.handleOutputStatusChange(DAC)
        assertEquals(listOf(AlertToneProfile.STAGE_1_GENTLE), tone.played)
    }

    // --- Test alert ---

    @Test
    fun testAlertWithUsbDacPlaysPulseAndChime() {
        build(DAC)
        controller.triggerTestAlert()

        assertEquals(listOf(TEST), haptics.calls)
        assertEquals(listOf(AlertToneProfile.TEST_CHIME), tone.played)
    }

    @Test
    fun testAlertWithSpeakerOnlyPlaysPulseWithoutSound() {
        build(SPEAKER)
        controller.triggerTestAlert()

        assertEquals(listOf(TEST), haptics.calls)
        assertTrue(tone.played.isEmpty())
    }

    @Test
    fun testAlertIsIgnoredWhileRealAlarmIsActive() {
        build(DAC)
        controller.applyAlertStage(AlertStage.STAGE_2_FINAL_ALARM)
        val stopsBefore = tone.stopCount

        controller.triggerTestAlert()

        assertEquals(listOf(STAGE_2), haptics.calls)
        assertEquals(listOf(AlertToneProfile.STAGE_2_URGENT), tone.played)
        assertEquals(stopsBefore, tone.stopCount)
        assertEquals(0, haptics.stopCount)
    }

    @Test
    fun hotUnplugDuringTestChimeStopsTone() {
        build(DAC)
        controller.triggerTestAlert()
        assertEquals(AlertToneProfile.TEST_CHIME, tone.current)

        controller.handleOutputStatusChange(SPEAKER)

        assertEquals(null, tone.current)
        controller.handleOutputStatusChange(DAC)
        assertEquals(listOf(AlertToneProfile.TEST_CHIME), tone.played)
    }

    // --- Lifecycle ---

    @Test
    fun startIsIdempotentAndReleaseStopsSource() {
        build(DAC)
        controller.start()
        controller.start()
        assertEquals(1, output.startCount)

        controller.applyAlertStage(AlertStage.STAGE_1_EARLY_WARNING)
        controller.release()

        assertEquals(1, output.stopCount)
        assertEquals(1, haptics.stopCount)
        assertEquals(null, tone.current)

        // Collector is cancelled: later route changes no longer reach the player.
        output.emit(BLUETOOTH)
        assertEquals(listOf(AlertToneProfile.STAGE_1_GENTLE), tone.played)
        assertFalse(tone.current != null)
    }

    private companion object {
        const val STAGE_1 = "stage1"
        const val STAGE_2 = "stage2"
        const val TEST = "test"

        val DAC = AudioOutputStatus(AudioOutputRoute.USB_DAC, "USB DAC")
        val BLUETOOTH = AudioOutputStatus(AudioOutputRoute.BLUETOOTH, "TWS")
        val SPEAKER = AudioOutputStatus(AudioOutputRoute.NONE)
    }
}
