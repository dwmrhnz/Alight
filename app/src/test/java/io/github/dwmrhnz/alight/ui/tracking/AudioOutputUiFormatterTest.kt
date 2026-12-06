package io.github.dwmrhnz.alight.ui.tracking

import io.github.dwmrhnz.alight.audio.AudioOutputRoute
import io.github.dwmrhnz.alight.audio.AudioOutputStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioOutputUiFormatterTest {

    @Test
    fun usbDacFormatsWithAndWithoutDeviceName() {
        assertEquals(
            "Audio: USB-C DAC (JCALLY JM12)",
            AudioOutputUiFormatter.formatStatusLabel(
                AudioOutputStatus(AudioOutputRoute.USB_DAC, "JCALLY JM12"),
            ),
        )
        assertEquals(
            "Audio: USB-C DAC",
            AudioOutputUiFormatter.formatStatusLabel(
                AudioOutputStatus(AudioOutputRoute.USB_DAC, null),
            ),
        )
    }

    @Test
    fun wiredHeadsetFormatsWithAndWithoutDeviceName() {
        assertEquals(
            "Audio: Wired Headset (Moondrop Chu II)",
            AudioOutputUiFormatter.formatStatusLabel(
                AudioOutputStatus(AudioOutputRoute.WIRED_HEADSET, "Moondrop Chu II"),
            ),
        )
        assertEquals(
            "Audio: Wired Headset",
            AudioOutputUiFormatter.formatStatusLabel(
                AudioOutputStatus(AudioOutputRoute.WIRED_HEADSET, null),
            ),
        )
    }

    @Test
    fun bluetoothFormatsWithAndWithoutDeviceName() {
        assertEquals(
            "Audio: Bluetooth (Galaxy Buds2 Pro)",
            AudioOutputUiFormatter.formatStatusLabel(
                AudioOutputStatus(AudioOutputRoute.BLUETOOTH, "Galaxy Buds2 Pro"),
            ),
        )
        assertEquals(
            "Audio: Bluetooth",
            AudioOutputUiFormatter.formatStatusLabel(
                AudioOutputStatus(AudioOutputRoute.BLUETOOTH, null),
            ),
        )
    }

    @Test
    fun blankDeviceNameFallsBackToRouteWithoutParentheses() {
        assertEquals(
            "Audio: USB-C DAC",
            AudioOutputUiFormatter.formatStatusLabel(
                AudioOutputStatus(AudioOutputRoute.USB_DAC, "   "),
            ),
        )
    }

    @Test
    fun noneRouteFormatsAsVibrateOnlyNoHeadset() {
        assertEquals(
            "Vibrate Only \u2014 No Headset",
            AudioOutputUiFormatter.formatStatusLabel(AudioOutputStatus(AudioOutputRoute.NONE, null)),
        )
        assertEquals(
            "Vibrate Only \u2014 No Headset",
            AudioOutputUiFormatter.formatStatusLabel(AudioOutputStatus()),
        )
    }

    @Test
    fun testButtonLabelReflectsPrivateOutputConnection() {
        assertEquals(
            "Test Alert",
            AudioOutputUiFormatter.testButtonLabel(
                AudioOutputStatus(AudioOutputRoute.USB_DAC, "JCALLY JM12"),
            ),
        )
        assertEquals(
            "Test Alert",
            AudioOutputUiFormatter.testButtonLabel(
                AudioOutputStatus(AudioOutputRoute.WIRED_HEADSET, null),
            ),
        )
        assertEquals(
            "Test Alert",
            AudioOutputUiFormatter.testButtonLabel(
                AudioOutputStatus(AudioOutputRoute.BLUETOOTH, "Buds"),
            ),
        )
        assertEquals(
            "Test Vibration",
            AudioOutputUiFormatter.testButtonLabel(
                AudioOutputStatus(AudioOutputRoute.NONE, null),
            ),
        )
    }
}
