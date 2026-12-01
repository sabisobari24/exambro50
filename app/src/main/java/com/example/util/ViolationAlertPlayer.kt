package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class ViolationAlertPlayer(private val context: Context) {
    private val scope = CoroutineScope(Dispatchers.Default)
    private var playJob: Job? = null
    @Volatile
    private var lastPlayedAtMs: Long = 0L

    fun playWarningSound() {
        val now = System.currentTimeMillis()
        if (now - lastPlayedAtMs < 1200L && playJob?.isActive == true) {
            return
        }
        lastPlayedAtMs = now
        playJob?.cancel()
        playJob = scope.launch {
            val playedViaTrack = playSirenAudioTrack()
            if (!playedViaTrack) {
                playFallbackToneGenerator()
            }
        }
    }

    private suspend fun playSirenAudioTrack(): Boolean {
        var audioTrack: AudioTrack? = null
        return try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val alarmVolume = audioManager?.getStreamVolume(AudioManager.STREAM_ALARM) ?: 0
            val musicVolume = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0

            val usage = if (alarmVolume > 0 || musicVolume == 0) {
                AudioAttributes.USAGE_ALARM
            } else {
                AudioAttributes.USAGE_MEDIA
            }

            val sampleRate = 22050
            val lowBeepSamples = generateBeepSamples(sampleRate, freqHz = 880.0, durationMs = 200)
            val highBeepSamples = generateBeepSamples(sampleRate, freqHz = 1240.0, durationMs = 220)
            val bufferSize = maxOf(
                AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ),
                highBeepSamples.size * 2
            )

            val attributes = AudioAttributes.Builder()
                .setUsage(usage)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val format = AudioFormat.Builder()
                .setSampleRate(sampleRate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            audioTrack = AudioTrack(
                attributes,
                format,
                bufferSize,
                AudioTrack.MODE_STREAM,
                AudioManager.AUDIO_SESSION_ID_GENERATE
            )

            if (audioTrack.state != AudioTrack.STATE_INITIALIZED) {
                return false
            }

            audioTrack.play()
            repeat(4) { index ->
                val samples = if (index % 2 == 0) highBeepSamples else lowBeepSamples
                audioTrack.write(samples, 0, samples.size)
                delay(70)
            }
            delay(180)
            true
        } catch (_: Throwable) {
            false
        } finally {
            try {
                audioTrack?.stop()
            } catch (_: Throwable) {
            }
            try {
                audioTrack?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private suspend fun playFallbackToneGenerator() {
        var toneGenerator: ToneGenerator? = null
        try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val alarmVolume = audioManager?.getStreamVolume(AudioManager.STREAM_ALARM) ?: 0
            val stream = if (alarmVolume > 0) AudioManager.STREAM_ALARM else AudioManager.STREAM_MUSIC
            toneGenerator = ToneGenerator(stream, 100)
            repeat(4) {
                toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 220)
                delay(280)
            }
        } catch (_: Throwable) {
            // Audio hardware unavailable in headless environment
        } finally {
            try {
                toneGenerator?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun generateBeepSamples(sampleRate: Int, freqHz: Double, durationMs: Int): ShortArray {
        val totalSamples = (sampleRate * durationMs) / 1000
        val fadeSamples = (sampleRate * 10) / 1000
        return ShortArray(totalSamples) { i ->
            val envelope = when {
                i < fadeSamples -> i.toDouble() / fadeSamples
                i > totalSamples - fadeSamples -> (totalSamples - i).toDouble() / fadeSamples
                else -> 1.0
            }.coerceIn(0.0, 1.0)
            val angle = 2.0 * PI * freqHz * i / sampleRate
            (sin(angle) * Short.MAX_VALUE * 0.92 * envelope).toInt().toShort()
        }
    }

    fun release() {
        playJob?.cancel()
        playJob = null
    }
}
