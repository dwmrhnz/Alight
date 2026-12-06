package io.github.dwmrhnz.alight.audio

enum class AudioOutputRoute {
    USB_DAC,
    WIRED_HEADSET,
    BLUETOOTH,
    NONE,
}

data class AudioOutputStatus(
    val route: AudioOutputRoute = AudioOutputRoute.NONE,
    val deviceName: String? = null,
) {
    val isPrivateOutputConnected: Boolean
        get() = route != AudioOutputRoute.NONE
}

/** Pure-Kotlin snapshot of an `AudioDeviceInfo`, so classification can be unit tested on the JVM. */
data class OutputDeviceDescriptor(
    val type: Int,
    val productName: String? = null,
    val isSink: Boolean = true,
)
