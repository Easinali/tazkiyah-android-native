package app.tazkiyah.prayer.notifications

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates and plays a calm melodic Adhan chime (C5 -> E5 -> G5 -> C6) offline using AudioTrack,
 * mirroring the chime in Salah_Timer/src/utils/prayerTimes.js.
 */
object AdhanPlayer {

    @Volatile
    private var activeTrack: AudioTrack? = null

    fun playAdhanChime() {
        stop()
        thread(start = true, isDaemon = true) {
            try {
                val sampleRate = 22050
                val durationSec = 2.0
                val numSamples = (sampleRate * durationSec).toInt()
                val pcm = ShortArray(numSamples)

                // Melodic notes matching peaceful Adhan call tone: C5, E5, G5, C6
                val notes = listOf(
                    Triple(0.0, 0.45, 523.25),
                    Triple(0.45, 0.90, 659.25),
                    Triple(0.90, 1.35, 783.99),
                    Triple(1.35, 2.00, 1046.50)
                )

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    var sampleVal = 0.0
                    for ((start, end, freq) in notes) {
                        if (t in start..end) {
                            val localT = t - start
                            val len = end - start
                            val attack = (localT / 0.05).coerceAtMost(1.0)
                            val decay = exp(-3.2 * (localT / len))
                            val fundamental = sin(2.0 * PI * freq * localT)
                            val harmonic = 0.25 * sin(2.0 * PI * (freq * 2.0) * localT)
                            sampleVal += (fundamental + harmonic) * attack * decay * 0.45
                        }
                    }
                    pcm[i] = (sampleVal * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * 2)
                    .build()

                activeTrack = track
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep((durationSec * 1000).toLong() + 150L)
                if (activeTrack == track) {
                    track.release()
                    activeTrack = null
                }
            } catch (_: Exception) {
            }
        }
    }

    fun stop() {
        try {
            activeTrack?.let {
                if (it.playState == AudioTrack.PLAYSTATE_PLAYING) it.stop()
                it.release()
            }
        } catch (_: Exception) {
        } finally {
            activeTrack = null
        }
    }
}
