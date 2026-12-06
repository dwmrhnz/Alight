package io.github.dwmrhnz.alight.ui.tracking

import io.github.dwmrhnz.alight.audio.AudioOutputRoute
import io.github.dwmrhnz.alight.audio.AudioOutputStatus

object AudioOutputUiFormatter {

    fun formatStatusLabel(status: AudioOutputStatus): String {
        val name = status.deviceName?.trim()?.takeIf { it.isNotEmpty() }
        return when (status.route) {
            AudioOutputRoute.USB_DAC -> formatNamedRoute("USB-C DAC", name)
            AudioOutputRoute.WIRED_HEADSET -> formatNamedRoute("Wired Headset", name)
            AudioOutputRoute.BLUETOOTH -> formatNamedRoute("Bluetooth", name)
            AudioOutputRoute.NONE -> "Vibrate Only \u2014 No Headset"
        }
    }

    fun testButtonLabel(status: AudioOutputStatus): String =
        if (status.isPrivateOutputConnected) "Test Alert" else "Test Vibration"

    private fun formatNamedRoute(routeTitle: String, deviceName: String?): String =
        if (deviceName != null) "Audio: $routeTitle ($deviceName)" else "Audio: $routeTitle"
}
