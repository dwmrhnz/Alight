package io.github.dwmrhnz.alight.audio

import android.media.AudioDeviceInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioOutputClassifierTest {

    private fun device(type: Int, name: String? = null, isSink: Boolean = true) =
        OutputDeviceDescriptor(type = type, productName = name, isSink = isSink)

    private fun assertNone(status: AudioOutputStatus) {
        assertEquals(AudioOutputRoute.NONE, status.route)
        assertNull(status.deviceName)
        assertFalse(status.isPrivateOutputConnected)
    }

    @Test
    fun emptyListIsNone() {
        assertNone(AudioOutputClassifier.classify(emptyList()))
    }

    @Test
    fun builtinSpeakerOnlyIsNone() {
        assertNone(AudioOutputClassifier.classify(listOf(device(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, "Speaker"))))
    }

    @Test
    fun usbDeviceDacIsUsbDacWithTrimmedName() {
        val status = AudioOutputClassifier.classify(
            listOf(
                device(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER),
                device(AudioDeviceInfo.TYPE_USB_DEVICE, "  JCALLY JM12  "),
            )
        )
        assertEquals(AudioOutputRoute.USB_DAC, status.route)
        assertTrue(status.isPrivateOutputConnected)
        assertEquals("JCALLY JM12", status.deviceName)
    }

    @Test
    fun usbHeadsetIsUsbDac() {
        val status = AudioOutputClassifier.classify(listOf(device(AudioDeviceInfo.TYPE_USB_HEADSET, "USB Headset")))
        assertEquals(AudioOutputRoute.USB_DAC, status.route)
        assertTrue(status.isPrivateOutputConnected)
    }

    @Test
    fun wiredTypesAreWiredHeadset() {
        listOf(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_WIRED_HEADSET).forEach { type ->
            val status = AudioOutputClassifier.classify(listOf(device(type)))
            assertEquals("type=$type", AudioOutputRoute.WIRED_HEADSET, status.route)
            assertTrue(status.isPrivateOutputConnected)
        }
    }

    @Test
    fun bluetoothTypesAreBluetooth() {
        listOf(
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
            AudioDeviceInfo.TYPE_BLE_HEADSET,
            AudioDeviceInfo.TYPE_HEARING_AID,
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
        ).forEach { type ->
            val status = AudioOutputClassifier.classify(listOf(device(type, "Buds")))
            assertEquals("type=$type", AudioOutputRoute.BLUETOOTH, status.route)
            assertTrue(status.isPrivateOutputConnected)
        }
    }

    @Test
    fun speakerLikeOutputsNeverCountAsPrivate() {
        val leaky = listOf(
            AudioDeviceInfo.TYPE_BLE_SPEAKER,
            AudioDeviceInfo.TYPE_HDMI,
            AudioDeviceInfo.TYPE_BUILTIN_EARPIECE,
            AudioDeviceInfo.TYPE_LINE_ANALOG,
            AudioDeviceInfo.TYPE_LINE_DIGITAL,
            AudioDeviceInfo.TYPE_BUS,
            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER,
            AudioDeviceInfo.TYPE_UNKNOWN,
            9_999,
        )
        leaky.forEach { type -> assertNone(AudioOutputClassifier.classify(listOf(device(type, "Leaky")))) }
        assertNone(AudioOutputClassifier.classify(leaky.map { device(it, "Leaky") }))
    }

    @Test
    fun nonSinkDevicesAreIgnored() {
        assertNone(
            AudioOutputClassifier.classify(
                listOf(
                    device(AudioDeviceInfo.TYPE_USB_DEVICE, "USB Mic", isSink = false),
                    device(AudioDeviceInfo.TYPE_BLUETOOTH_SCO, "BT Mic", isSink = false),
                )
            )
        )
    }

    @Test
    fun usbDacWinsOverBluetooth() {
        val status = AudioOutputClassifier.classify(
            listOf(
                device(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, "Buds"),
                device(AudioDeviceInfo.TYPE_USB_DEVICE, "JCALLY JM12"),
            )
        )
        assertEquals(AudioOutputRoute.USB_DAC, status.route)
        assertEquals("JCALLY JM12", status.deviceName)
    }

    @Test
    fun wiredWinsOverBluetooth() {
        val status = AudioOutputClassifier.classify(
            listOf(
                device(AudioDeviceInfo.TYPE_BLE_HEADSET, "Buds"),
                device(AudioDeviceInfo.TYPE_WIRED_HEADSET, "Wired"),
            )
        )
        assertEquals(AudioOutputRoute.WIRED_HEADSET, status.route)
        assertEquals("Wired", status.deviceName)
    }

    @Test
    fun blankProductNameBecomesNull() {
        val blank = AudioOutputClassifier.classify(listOf(device(AudioDeviceInfo.TYPE_USB_DEVICE, "   ")))
        assertEquals(AudioOutputRoute.USB_DAC, blank.route)
        assertNull(blank.deviceName)

        val missing = AudioOutputClassifier.classify(listOf(device(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, null)))
        assertNull(missing.deviceName)
    }
}
