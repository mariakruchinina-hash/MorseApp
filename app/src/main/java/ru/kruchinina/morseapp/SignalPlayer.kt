package ru.kruchinina.morseapp

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.VibrationEffect
import android.os.Vibrator
import kotlin.math.PI
import kotlin.math.sin

class SignalPlayer(context: Context) {
    private val vibrator = context.getSystemService(Vibrator::class.java)
    private var track: AudioTrack? = null

    fun playSound(code: String) {
        stop()
        val samples = makeSamples(makeTimings(code))
        val newTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(samples.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        newTrack.write(samples, 0, samples.size)
        newTrack.play()
        track = newTrack
    }

    fun vibrate(code: String) {
        stop()
        vibrator.vibrate(VibrationEffect.createWaveform(makeTimings(code), -1))
    }

    fun hasVibrator(): Boolean = vibrator.hasVibrator()

    fun stop() {
        track?.release()
        track = null
        vibrator.cancel()
    }

    private fun makeSamples(timings: LongArray): ShortArray {
        val samples = ShortArray((timings.sum() * SAMPLE_RATE / 1000).toInt())
        var position = 0
        for (i in timings.indices) {
            val count = (timings[i] * SAMPLE_RATE / 1000).toInt()
            if (i % 2 == 1) {
                for (n in 0 until count) {
                    val wave = sin(2 * PI * TONE * n / SAMPLE_RATE)
                    samples[position + n] = (wave * VOLUME).toInt().toShort()
                }
            }
            position += count
        }
        return samples
    }

    companion object {
        const val SAMPLE_RATE = 8000
        const val TONE = 700
        const val VOLUME = 16000
    }
}
