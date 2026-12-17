package com.morsecode.translator

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

class MorseAudioPlayer {

    companion object {
        private const val SAMPLE_RATE = 44100
        private const val FREQUENCY_HZ = 650.0
    }

    suspend fun playMorse(
        morseCode: String,
        wpm: Int = 15,
        onSignalState: (active: Boolean, index: Int) -> Unit = { _, _ -> },
        onFlashPulse: (active: Boolean) -> Unit = {}
    ) = withContext(Dispatchers.Default) {
        val unitMs = (1200 / wpm.coerceIn(5, 30)).toLong()
        val dotSamples = generateToneSamples(unitMs)
        val dashSamples = generateToneSamples(unitMs * 3)

        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(dashSamples.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            for ((index, ch) in morseCode.withIndex()) {
                if (!isActive) break
                when (ch) {
                    '.' -> {
                        onSignalState(true, index)
                        onFlashPulse(true)
                        playBuffer(audioTrack, dotSamples, unitMs)
                        onSignalState(false, index)
                        onFlashPulse(false)
                        delay(unitMs)
                    }
                    '-' -> {
                        onSignalState(true, index)
                        onFlashPulse(true)
                        playBuffer(audioTrack, dashSamples, unitMs * 3)
                        onSignalState(false, index)
                        onFlashPulse(false)
                        delay(unitMs)
                    }
                    ' ' -> {
                        onSignalState(false, index)
                        delay(unitMs * 2)
                    }
                    '/' -> {
                        onSignalState(false, index)
                        delay(unitMs * 4)
                    }
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } finally {
            onSignalState(false, -1)
            onFlashPulse(false)
            runCatching {
                audioTrack.stop()
                audioTrack.release()
            }
        }
    }

    private suspend fun playBuffer(track: AudioTrack, samples: ShortArray, durationMs: Long) {
        track.pause()
        track.flush()
        track.write(samples, 0, samples.size)
        track.reloadStaticData()
        track.play()
        delay(durationMs)
    }

    private fun generateToneSamples(durationMs: Long): ShortArray {
        val count = ((SAMPLE_RATE * durationMs) / 1000).toInt().coerceAtLeast(1)
        val fadeSamples = (SAMPLE_RATE * 0.005).toInt().coerceAtMost(count / 4)
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val angle = 2.0 * PI * i * FREQUENCY_HZ / SAMPLE_RATE
            val envelope = when {
                i < fadeSamples -> i.toDouble() / fadeSamples
                i > count - fadeSamples -> (count - i).toDouble() / fadeSamples
                else -> 1.0
            }
            samples[i] = (sin(angle) * envelope * Short.MAX_VALUE * 0.65).toInt().toShort()
        }
        return samples
    }
}
