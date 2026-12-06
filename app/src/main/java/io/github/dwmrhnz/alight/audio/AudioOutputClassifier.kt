package io.github.dwmrhnz.alight.audio

import android.media.AudioDeviceInfo

object AudioOutputClassifier {

    // Many USB-C DAC dongles (KT02H20, JCALLY JM12) report TYPE_USB_DEVICE, not TYPE_USB_HEADSET.
    private val usbDacTypes = setOf(
        AudioDeviceInfo.TYPE_USB_HEADSET,
        AudioDeviceInfo.TYPE_USB_DEVICE,
    )

    private val wiredHeadsetTypes = setOf(
        AudioDeviceInfo.TYPE_WIRED_HEADSET,
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
    )

    private val bluetoothTypes = setOf(
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
        AudioDeviceInfo.TYPE_BLE_HEADSET,
        AudioDeviceInfo.TYPE_HEARING_AID,
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
    )

    /**
     * Picks the highest-priority private output (USB DAC > wired > Bluetooth).
     * Anything not on the allowlist (speakers, earpiece, BLE speaker, HDMI, line out, bus, unknown)
     * is ignored so the alarm can never leak through a loudspeaker.
     */
    fun classify(devices: List<OutputDeviceDescriptor>): AudioOutputStatus {
        val sinks = devices.filter { it.isSink }
        val match = sinks.firstOrNull { it.type in usbDacTypes }?.let { it to AudioOutputRoute.USB_DAC }
            ?: sinks.firstOrNull { it.type in wiredHeadsetTypes }?.let { it to AudioOutputRoute.WIRED_HEADSET }
            ?: sinks.firstOrNull { it.type in bluetoothTypes }?.let { it to AudioOutputRoute.BLUETOOTH }
            ?: return AudioOutputStatus(route = AudioOutputRoute.NONE, deviceName = null)

        val (device, route) = match
        return AudioOutputStatus(
            route = route,
            deviceName = device.productName?.trim()?.takeIf { it.isNotEmpty() },
        )
    }
}
