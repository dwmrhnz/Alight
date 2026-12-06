package io.github.dwmrhnz.alight.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import java.util.EnumMap

/**
 * Plays synthesized alert tones as media so they follow the private output (IEM/DAC) and duck the
 * passenger's music instead of ringing through the loudspeaker like an alarm stream would.
 */
class AlertTonePlayer(context: Context) : TonePlayback {

    private val audioManager: AudioManager? =
        context.applicationContext.getSystemService(AudioManager::class.java)

    private val mainHandler = Handler(Looper.getMainLooper())
    private val lock = Any()

    private val audioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val focusRequest: AudioFocusRequest =
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(audioAttributes)
            .setOnAudioFocusChangeListener(::onAudioFocusChange, mainHandler)
            .build()

    private val pcmCache = EnumMap<AlertToneProfile, ShortArray>(AlertToneProfile::class.java)

    private val releaseAfterChime = Runnable { stop() }

    private var track: AudioTrack? = null
    private var activeProfile: AlertToneProfile? = null
    private var hasFocus = false
    private var pausedByTransientLoss = false

    val isPlaying: Boolean
        get() = synchronized(lock) { activeProfile != null }

    val currentProfile: AlertToneProfile?
        get() = synchronized(lock) { activeProfile }

    override fun play(profile: AlertToneProfile) {
        synchronized(lock) {
            if (profile.isLooping && profile == activeProfile) return
            if (activeProfile != null) stop()

            val manager = audioManager ?: return
            if (manager.requestAudioFocus(focusRequest) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                return
            }
            hasFocus = true

            val pcm = pcmCache.getOrPut(profile) { AlertToneGenerator.generatePcm(profile) }
            val newTrack = try {
                buildStaticTrack(pcm, profile.isLooping)
            } catch (_: RuntimeException) {
                null
            }
            if (newTrack == null) {
                abandonFocus()
                return
            }

            try {
                newTrack.play()
            } catch (_: RuntimeException) {
                releaseQuietly(newTrack)
                abandonFocus()
                return
            }

            track = newTrack
            activeProfile = profile
            if (!profile.isLooping) {
                val delayMs = pcm.size * 1000L / AlertToneGenerator.SAMPLE_RATE_HZ + CHIME_TAIL_MS
                mainHandler.postDelayed(releaseAfterChime, delayMs)
            }
        }
    }

    override fun stop() {
        synchronized(lock) {
            mainHandler.removeCallbacks(releaseAfterChime)
            track?.let(::releaseQuietly)
            track = null
            activeProfile = null
            pausedByTransientLoss = false
            abandonFocus()
        }
    }

    private fun buildStaticTrack(pcm: ShortArray, loop: Boolean): AudioTrack? {
        val newTrack = AudioTrack.Builder()
            .setAudioAttributes(audioAttributes)
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setSampleRate(AlertToneGenerator.SAMPLE_RATE_HZ)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(pcm.size * Short.SIZE_BYTES)
            .build()

        val written = newTrack.write(pcm, 0, pcm.size)
        val ready = written == pcm.size &&
            newTrack.state == AudioTrack.STATE_INITIALIZED &&
            (!loop || newTrack.setLoopPoints(0, pcm.size, -1) == AudioTrack.SUCCESS)
        if (!ready) {
            releaseQuietly(newTrack)
            return null
        }
        return newTrack
    }

    private fun onAudioFocusChange(focusChange: Int) {
        synchronized(lock) {
            val current = track ?: return
            when (focusChange) {
                AudioManager.AUDIOFOCUS_LOSS -> stop()
                // e.g. an incoming call: hold the tone and resume once focus comes back.
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                    runCatching { current.pause() }
                    pausedByTransientLoss = true
                }
                AudioManager.AUDIOFOCUS_GAIN -> if (pausedByTransientLoss) {
                    pausedByTransientLoss = false
                    runCatching { current.play() }
                }
            }
        }
    }

    private fun abandonFocus() {
        if (!hasFocus) return
        hasFocus = false
        runCatching { audioManager?.abandonAudioFocusRequest(focusRequest) }
    }

    private fun releaseQuietly(target: AudioTrack) {
        runCatching {
            if (target.playState != AudioTrack.PLAYSTATE_STOPPED) {
                target.pause()
                target.flush()
                target.stop()
            }
        }
        runCatching { target.release() }
    }

    private companion object {
        /** Small margin so the last samples drain before the track is released. */
        const val CHIME_TAIL_MS = 150L
    }
}
