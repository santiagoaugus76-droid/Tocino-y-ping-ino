package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Modern clean layered PCM sound synthesizer (no harsh 8-bit square/saw waves!).
 * Produces crisp woody pops, glassy parry chimes, airy filtered swooshes,
 * warm punchy sub impacts, and silky harmonic chords.
 */
class RetroAudio {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 44100

    @Volatile
    var enabled: Boolean = true

    private var lastShootMs = 0L
    private var lastHitMs = 0L

    fun playShoot() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastShootMs < 80L) return
        lastShootMs = now
        // Modern clean soft punchy pop (fast sine pitch drop + subtle airy snap)
        playModernPop(startHz = 720.0, endHz = 210.0, durationMs = 58, volume = 0.14f, airMix = 0.08f)
    }

    fun playJump() = playIfEnabled {
        // Silky buoyant cartoon whoop
        playSmoothGlide(startHz = 260.0, endHz = 690.0, durationMs = 125, volume = 0.16f, harmonic = 0.25f)
    }

    fun playDash() = playIfEnabled {
        // Soft filtered airy swoosh
        playFilteredWhoosh(durationMs = 130, volume = 0.14f)
    }

    fun playParry() = playIfEnabled {
        // Glassy crystalline major-sixth bell shimmer
        playHarmonicChord(
            freqs = listOf(1046.5, 1318.5, 1568.0, 2093.0),
            durationMs = 260,
            volume = 0.20f,
            decay = 8.5
        )
    }

    fun playHitBoss() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastHitMs < 60L) return
        lastHitMs = now
        // Tight modern sub-thump tap
        playModernPop(startHz = 240.0, endHz = 82.0, durationMs = 46, volume = 0.10f, airMix = 0.04f)
    }

    fun playPlayerHurt() = playIfEnabled {
        // Warm low impact thud + soft descending tone
        playSmoothGlide(startHz = 280.0, endHz = 85.0, durationMs = 220, volume = 0.24f, harmonic = 0.35f)
    }

    fun playExSuper() = playIfEnabled {
        // Big modern glossy rising chord swell
        playChordSequence(
            listOf(
                listOf(392.0, 587.33) to 95,
                listOf(523.25, 783.99) to 95,
                listOf(659.25, 987.77, 1318.5) to 280
            ),
            volume = 0.22f
        )
    }

    fun playSwap() = playIfEnabled {
        playSmoothGlide(startHz = 440.0, endHz = 880.0, durationMs = 95, volume = 0.15f, harmonic = 0.3f)
    }

    fun playBark() = playIfEnabled {
        // Warm punchy double-envelope boxer "woof!" (no raspy saw wave)
        playModernPop(startHz = 310.0, endHz = 128.0, durationMs = 135, volume = 0.24f, airMix = 0.14f)
    }

    fun playBonk() = playIfEnabled {
        // Clean rubbery Tupperware/wood knock
        playModernPop(startHz = 420.0, endHz = 145.0, durationMs = 115, volume = 0.20f, airMix = 0.06f)
    }

    fun playIntroBell() = playIfEnabled {
        playChordSequence(
            listOf(
                listOf(523.25, 659.25) to 110,
                listOf(659.25, 783.99) to 110,
                listOf(783.99, 1046.5) to 220
            ),
            volume = 0.18f
        )
    }

    fun playVictory() = playIfEnabled {
        playChordSequence(
            listOf(
                listOf(523.25, 659.25) to 120,
                listOf(659.25, 783.99) to 120,
                listOf(783.99, 987.77) to 130,
                listOf(523.25, 659.25, 783.99, 1046.5) to 420
            ),
            volume = 0.22f
        )
    }

    fun playDefeat() = playIfEnabled {
        playChordSequence(
            listOf(
                listOf(392.0, 466.16) to 170,
                listOf(349.23, 415.30) to 170,
                listOf(293.66, 349.23) to 320
            ),
            volume = 0.19f
        )
    }

    fun playShieldBlock() = playIfEnabled {
        playHarmonicChord(
            freqs = listOf(880.0, 1174.66, 1760.0),
            durationMs = 150,
            volume = 0.16f,
            decay = 11.0
        )
    }

    fun playShieldBreak() = playIfEnabled {
        playSmoothGlide(startHz = 540.0, endHz = 120.0, durationMs = 240, volume = 0.22f, harmonic = 0.4f)
    }

    fun playFireworkPop() = playIfEnabled {
        playModernPop(startHz = 980.0, endHz = 260.0, durationMs = 95, volume = 0.16f, airMix = 0.36f)
    }

    fun playBossKo() = playIfEnabled {
        playChordSequence(
            listOf(
                listOf(261.63, 392.0, 523.25) to 140,
                listOf(329.63, 493.88, 659.25) to 150,
                listOf(523.25, 659.25, 783.99, 1046.5) to 460
            ),
            volume = 0.24f
        )
    }

    fun playMotoRev() = playIfEnabled {
        // Stylized modern warm motorcycle engine rev (smooth dual-harmonic sweep)
        playSmoothGlide(startHz = 92.0, endHz = 195.0, durationMs = 210, volume = 0.17f, harmonic = 0.65f)
    }

    fun playCoinJingle() = playIfEnabled {
        // Crisp modern coin chime
        playHarmonicChord(
            freqs = listOf(1318.5, 1975.5),
            durationMs = 160,
            volume = 0.17f,
            decay = 10.5
        )
    }

    fun playSodaFizz() = playIfEnabled {
        // Refreshing soft pop + airy carbonation fizz!
        playModernPop(startHz = 860.0, endHz = 280.0, durationMs = 75, volume = 0.15f, airMix = 0.5f)
        playFilteredWhoosh(durationMs = 260, volume = 0.12f)
    }

    fun release() {
        scope.cancel()
    }

    private inline fun playIfEnabled(block: () -> Unit) {
        if (enabled) block()
    }

    private fun playModernPop(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        volume: Float,
        airMix: Float
    ) {
        scope.launch {
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            var phase = 0.0
            var lp = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val freq = endHz + (startHz - endHz) * exp(-t * 6.5)
                phase += (2.0 * PI * freq) / sampleRate
                val tone = sin(phase) + 0.18 * sin(phase * 2.0)
                val noise = Random.nextDouble(-1.0, 1.0)
                lp = lp * 0.72 + noise * 0.28 // Smooth low-pass filtered air snap
                val env = (if (t < 0.06) t / 0.06 else 1.0) * exp(-t * 4.5)
                val sample = (tone * (1.0 - airMix) + lp * airMix) * env * volume
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
            writePcm(pcm)
        }
    }

    private fun playSmoothGlide(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        volume: Float,
        harmonic: Float
    ) {
        scope.launch {
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val curved = t * t * (3.0 - 2.0 * t) // Smoothstep pitch curve
                val freq = startHz + (endHz - startHz) * curved
                phase += (2.0 * PI * freq) / sampleRate
                val s = sin(phase) + harmonic * sin(phase * 2.0) * 0.45
                val attack = (t / 0.08).coerceAtMost(1.0)
                val release = ((1.0 - t) / 0.35).coerceIn(0.0, 1.0)
                val sample = s * attack * release * volume * 0.85
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
            writePcm(pcm)
        }
    }

    private fun playFilteredWhoosh(durationMs: Int, volume: Float) {
        scope.launch {
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            var lp = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val cutoff = 0.12 + 0.35 * sin(t * PI)
                val noise = Random.nextDouble(-1.0, 1.0)
                lp += (noise - lp) * cutoff
                val env = sin(t * PI)
                val sample = lp * env * volume * 1.4
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
            writePcm(pcm)
        }
    }

    private fun playHarmonicChord(freqs: List<Double>, durationMs: Int, volume: Float, decay: Double) {
        scope.launch {
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            val norm = 1.0 / freqs.size.coerceAtLeast(1)
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val env = (t / 0.03).coerceAtMost(1.0) * exp(-t * decay)
                var sum = 0.0
                for (f in freqs) {
                    val p = 2.0 * PI * f * i / sampleRate
                    sum += sin(p) + 0.2 * sin(p * 2.0) * exp(-t * 10.0)
                }
                val sample = sum * norm * env * volume
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
            writePcm(pcm)
        }
    }

    private fun playChordSequence(steps: List<Pair<List<Double>, Int>>, volume: Float) {
        scope.launch {
            val total = steps.sumOf { (sampleRate * it.second) / 1000 }
            val pcm = ShortArray(total)
            var offset = 0
            for ((freqs, durMs) in steps) {
                val count = (sampleRate * durMs) / 1000
                val norm = 1.0 / freqs.size.coerceAtLeast(1)
                for (i in 0 until count) {
                    val t = i.toDouble() / count
                    val env = (t / 0.05).coerceAtMost(1.0) * exp(-t * 3.6)
                    var sum = 0.0
                    for (f in freqs) {
                        val p = 2.0 * PI * f * i / sampleRate
                        sum += sin(p) + 0.22 * sin(p * 2.0)
                    }
                    val sample = sum * norm * env * volume
                    pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
                }
                offset += count
            }
            writePcm(pcm)
        }
    }

    private fun writePcm(pcm: ShortArray) {
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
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
                .setBufferSizeInBytes((pcm.size * 2).coerceAtLeast(4096))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            val waitMs = ((pcm.size * 1000L) / sampleRate) + 45L
            Thread.sleep(waitMs)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Audio unavailable in headless environments
        }
    }
}
