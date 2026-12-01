package com.example.util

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

class ViolationAlertPlayer {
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
            val sampleRate = 22050
            val beepSamples = generateBeepSamples(sampleRate, freqHz = 960.0, durationMs = 220)
            val highBeepSamples = generateBeepSamples(sampleRate, freqHz = 1280.0, durationMs = 260)
            val bufferSize = maxOf(
                AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ),
                highBeepSamples.size * 2
            )

            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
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
            repeat(3) { index ->
                val samples = if (index % 2 == 0) highBeepSamples else beepSamples
                audioTrack.write(samples, 0, samples.size)
                delay(90)
            }
            delay(200)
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
            toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            repeat(3) {
                toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 220)
                delay(300)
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
        val fadeSamples = (sampleRate * 12) / 1000
        return ShortArray(totalSamples) { i ->
            val envelope = when {
                i < fadeSamples -> i.toDouble() / fadeSamples
                i > totalSamples - fadeSamples -> (totalSamples - i).toDouble() / fadeSamples
                else -> 1.0
            }.coerceIn(0.0, 1.0)
            val angle = 2.0 * PI * freqHz * i / sampleRate
            (sin(angle) * Short.MAX_VALUE * 0.85 * envelope).toInt().toShort()
        }
    }

    fun release() {
        playJob?.cancel()
        playJob = null
    }
}
