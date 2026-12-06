package io.github.dwmrhnz.alight.audio

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AudioOutputMonitor(context: Context) : AudioOutputSource {

    private val appContext: Context = context.applicationContext
    private val audioManager: AudioManager? = appContext.getSystemService(AudioManager::class.java)

    private val lock = Any()
    private var isRegistered = false

    private val _outputStatus = MutableStateFlow(readStatus())
    override val outputStatus: StateFlow<AudioOutputStatus> = _outputStatus.asStateFlow()

    private val deviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            refresh()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            refresh()
        }
    }

    override fun start() {
        val manager = audioManager ?: return
        synchronized(lock) {
            if (isRegistered) return
            manager.registerAudioDeviceCallback(deviceCallback, Handler(Looper.getMainLooper()))
            isRegistered = true
        }
        refresh()
    }

    override fun stop() {
        val manager = audioManager ?: return
        synchronized(lock) {
            if (!isRegistered) return
            manager.unregisterAudioDeviceCallback(deviceCallback)
            isRegistered = false
        }
    }

    override fun refresh(): AudioOutputStatus {
        val status = readStatus()
        _outputStatus.value = status
        return status
    }

    private fun readStatus(): AudioOutputStatus {
        val manager = audioManager ?: return AudioOutputStatus()
        val descriptors = manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).map {
            OutputDeviceDescriptor(
                type = it.type,
                productName = it.productName?.toString(),
                isSink = it.isSink,
            )
        }
        return AudioOutputClassifier.classify(descriptors)
    }
}
