package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class ChimeTone {
    SOFT_BELL,
    WATER_DROP,
    LOTUS_CHORD,
    KIIRTANA_SPARKLE,
    REBIRTH_STARS
}

/**
 * Synthesizes gentle, warm bell & pentatonic chimes using Android AudioTrack without external media assets.
 */
object ChimeSynthesizer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private const val SAMPLE_RATE = 22050

    fun play(tone: ChimeTone, enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            try {
                val notes = when (tone) {
                    ChimeTone.SOFT_BELL -> listOf(528.0 to 220)
                    ChimeTone.WATER_DROP -> listOf(587.33 to 110, 880.0 to 150)
                    ChimeTone.LOTUS_CHORD -> listOf(432.0 to 160, 540.0 to 180, 648.0 to 260)
                    ChimeTone.KIIRTANA_SPARKLE -> listOf(523.25 to 110, 659.25 to 110, 783.99 to 130, 1046.5 to 220)
                    ChimeTone.REBIRTH_STARS -> listOf(396.0 to 180, 528.0 to 200, 639.0 to 280)
                }
                val totalSamples = notes.sumOf { (SAMPLE_RATE * it.second) / 1000 }
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (SAMPLE_RATE * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / SAMPLE_RATE
                        val attack = (i.toDouble() / (SAMPLE_RATE * 0.012)).coerceAtMost(1.0)
                        val decay = exp(-t * 6.5)
                        val fundamental = sin(2.0 * PI * freq * t)
                        val harmonic = 0.28 * sin(2.0 * PI * freq * 2.0 * t)
                        val sample = (fundamental + harmonic) * attack * decay * 0.28
                        pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(
                            Short.MIN_VALUE.toInt(),
                            Short.MAX_VALUE.toInt()
                        ).toShort()
                    }
                    offset += count
                }

                val bufferSize = (pcm.size * 2).coerceAtLeast(
                    AudioTrack.getMinBufferSize(
                        SAMPLE_RATE,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                    )
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (totalSamples * 1000L) / SAMPLE_RATE + 60L
                kotlinx.coroutines.delay(durationMs)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Gracefully ignore audio errors on headless/muted devices
            }
        }
    }
}
