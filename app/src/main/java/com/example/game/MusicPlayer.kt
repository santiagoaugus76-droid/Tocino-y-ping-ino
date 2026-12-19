package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Distinct adrenaline-boosting procedural tracks for every level & world mood.
 * Uses pure math synthesis over AudioTrack (MODE_STREAM) — zero external MP3 assets,
 * 100% offline, instant switch, punchy drums + driving bass + catchy lead riffs.
 */
enum class MusicTrack(
    val bpm: Int,
    val volume: Float,
    val bassMidi: IntArray,
    val leadMidi: IntArray,
    val kickPattern: Int,
    val snarePattern: Int,
    val hatPattern: Int,
    val style: TrackStyle
) {
    WORLD_DAY(
        bpm = 112,
        volume = 0.20f,
        bassMidi = intArrayOf(48, 48, 52, 55, 53, 53, 55, 50),
        leadMidi = intArrayOf(72, -1, 76, 79, 76, -1, 74, 72, 69, -1, 72, 74, 76, 74, 72, -1),
        kickPattern = 0b10001000_10001000,
        snarePattern = 0b00001000_00001000,
        hatPattern = 0b10101010_10101010,
        style = TrackStyle.GROOVE
    ),
    WORLD_NIGHT(
        bpm = 104,
        volume = 0.21f,
        bassMidi = intArrayOf(45, 45, 48, 45, 41, 41, 43, 40),
        leadMidi = intArrayOf(69, -1, 72, -1, 71, 69, -1, 64, 65, -1, 69, -1, 68, -1, 64, -1),
        kickPattern = 0b10000010_10000000,
        snarePattern = 0b00001000_00001000,
        hatPattern = 0b01010101_01010110,
        style = TrackStyle.GOTHIC
    ),
    TAQUEROS(
        bpm = 138,
        volume = 0.24f,
        bassMidi = intArrayOf(45, 48, 50, 52, 45, 48, 52, 55),
        leadMidi = intArrayOf(69, 72, 76, 72, 74, 76, 79, 76, 72, 69, 72, 74, 76, -1, 74, 72),
        kickPattern = 0b10100010_10010010,
        snarePattern = 0b00001000_00101000,
        hatPattern = 0b11101110_11101111,
        style = TrackStyle.ARCADE_ROCK
    ),
    MAMA_TOPE(
        bpm = 144,
        volume = 0.24f,
        bassMidi = intArrayOf(48, 55, 50, 57, 53, 60, 55, 52),
        leadMidi = intArrayOf(72, 74, 76, 79, 81, 79, 76, 74, 72, 76, 79, 84, 79, 76, 74, -1),
        kickPattern = 0b10011000_10011010,
        snarePattern = 0b00001001_00001000,
        hatPattern = 0b11111011_11111011,
        style = TrackStyle.GROOVE
    ),
    CHATALIXIS(
        bpm = 158,
        volume = 0.25f,
        bassMidi = intArrayOf(40, 40, 43, 45, 40, 40, 47, 45),
        leadMidi = intArrayOf(76, 79, 83, 79, 76, 74, 76, -1, 79, 81, 83, 86, 83, 79, 76, 74),
        kickPattern = 0b10000100_10100000,
        snarePattern = 0b00001000_00001010,
        hatPattern = 0b11111111_11111111,
        style = TrackStyle.CHASE_DNB
    ),
    PIROTECNIA(
        bpm = 148,
        volume = 0.24f,
        bassMidi = intArrayOf(50, 50, 54, 57, 55, 55, 57, 52),
        leadMidi = intArrayOf(74, 78, 81, 78, 83, 81, 78, 74, 76, 79, 81, 83, 81, 79, 78, 74),
        kickPattern = 0b10010010_10010010,
        snarePattern = 0b00001000_00001010,
        hatPattern = 0b10111011_10111111,
        style = TrackStyle.FESTIVAL
    ),
    TIENDITA(
        bpm = 156,
        volume = 0.26f,
        bassMidi = intArrayOf(43, 43, 46, 48, 43, 43, 50, 46),
        leadMidi = intArrayOf(67, 70, 74, 79, 77, 74, 70, 74, 75, 74, 72, 70, 74, 77, 79, -1),
        kickPattern = 0b10101000_10101010,
        snarePattern = 0b00001001_00001001,
        hatPattern = 0b11111110_11111111,
        style = TrackStyle.ARCADE_ROCK
    ),
    HORMIGAS(
        bpm = 152,
        volume = 0.25f,
        bassMidi = intArrayOf(42, 42, 45, 42, 47, 45, 44, 42),
        leadMidi = intArrayOf(78, 73, 76, 78, 81, 78, 76, 73, 74, 76, 78, 81, 80, 78, 76, 73),
        kickPattern = 0b10011010_10011010,
        snarePattern = 0b00001000_00101000,
        hatPattern = 0b11111111_11101111,
        style = TrackStyle.ARCADE_ROCK
    ),
    LA_LLORONA(
        bpm = 132,
        volume = 0.26f,
        bassMidi = intArrayOf(40, 40, 43, 47, 45, 43, 42, 47),
        leadMidi = intArrayOf(76, 79, 80, 79, 76, -1, 75, 76, 83, 80, 79, 76, 75, -1, 71, 75),
        kickPattern = 0b10010010_10001010,
        snarePattern = 0b00001000_00001000,
        hatPattern = 0b10101110_10101110,
        style = TrackStyle.GOTHIC
    ),
    CHARRO_NEGRO(
        bpm = 150,
        volume = 0.27f,
        bassMidi = intArrayOf(38, 38, 41, 45, 43, 41, 40, 45),
        leadMidi = intArrayOf(62, 65, 69, 73, 74, 73, 69, 65, 67, 70, 74, 76, 74, 73, 69, 64),
        kickPattern = 0b10100101_10100110,
        snarePattern = 0b00001000_00101000,
        hatPattern = 0b11111111_11111111,
        style = TrackStyle.MARIACHI_METAL
    ),
    CLUB_MAMITAS(
        bpm = 128,
        volume = 0.24f,
        bassMidi = intArrayOf(45, -1, 45, 48, 43, -1, 43, 47),
        leadMidi = intArrayOf(69, -1, 72, 76, -1, 79, 76, 72, 67, -1, 71, 74, -1, 76, 74, 71),
        kickPattern = 0b10001000_10001000,
        snarePattern = 0b00001000_00001000,
        hatPattern = 0b00100010_00100110,
        style = TrackStyle.CLUB_STEALTH
    ),
    ABUELITA_MALICE(
        bpm = 162,
        volume = 0.25f,
        bassMidi = intArrayOf(48, 55, 48, 55, 53, 60, 55, 50),
        leadMidi = intArrayOf(72, 76, 79, 76, 84, 79, 76, 72, 77, 81, 79, 76, 74, 76, 74, 71),
        kickPattern = 0b10101010_10101010,
        snarePattern = 0b01010101_01010110,
        hatPattern = 0b11111111_11111111,
        style = TrackStyle.POLKA_CHASE
    ),
    DUELO_SEPTIEMBRE(
        bpm = 156,
        volume = 0.27f,
        bassMidi = intArrayOf(43, 43, 47, 50, 48, 48, 50, 45),
        leadMidi = intArrayOf(67, 71, 74, 79, 78, 74, 71, 74, 72, 76, 79, 83, 81, 79, 76, 74),
        kickPattern = 0b10100101_10101001,
        snarePattern = 0b00001000_00101010,
        hatPattern = 0b11111111_11111111,
        style = TrackStyle.MARIACHI_METAL
    )
}

enum class TrackStyle {
    GROOVE,
    ARCADE_ROCK,
    CHASE_DNB,
    FESTIVAL,
    GOTHIC,
    MARIACHI_METAL,
    CLUB_STEALTH,
    POLKA_CHASE
}

class MusicPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    private var playJob: Job? = null

    @Volatile
    private var currentTrack: MusicTrack? = null

    @Volatile
    var enabled: Boolean = true
        set(value) {
            field = value
            if (!value) {
                stopLoop()
            } else {
                currentTrack?.let { startLoop(it) }
            }
        }

    fun play(track: MusicTrack) {
        if (currentTrack == track && playJob?.isActive == true) return
        currentTrack = track
        if (enabled) startLoop(track)
    }

    fun playForLevel(level: LevelId) {
        val track = when (level) {
            LevelId.TAQUEROS -> MusicTrack.TAQUEROS
            LevelId.MAMA_TOPE -> MusicTrack.MAMA_TOPE
            LevelId.CHATALIXIS -> MusicTrack.CHATALIXIS
            LevelId.PIROTECNIA -> MusicTrack.PIROTECNIA
            LevelId.TIENDITA -> MusicTrack.TIENDITA
            LevelId.HORMIGAS -> MusicTrack.HORMIGAS
            LevelId.LA_LLORONA -> MusicTrack.LA_LLORONA
            LevelId.CHARRO_NEGRO -> MusicTrack.CHARRO_NEGRO
            LevelId.CLUB_MAMITAS -> MusicTrack.CLUB_MAMITAS
            LevelId.ABUELITA_MALICE -> MusicTrack.ABUELITA_MALICE
            LevelId.DUELO_SEPTIEMBRE -> MusicTrack.DUELO_SEPTIEMBRE
        }
        play(track)
    }

    fun stop() {
        currentTrack = null
        stopLoop()
    }

    private fun stopLoop() {
        playJob?.cancel()
        playJob = null
    }

    private fun startLoop(track: MusicTrack) {
        stopLoop()
        playJob = scope.launch {
            var audioTrack: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)
                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                audioTrack.play()

                val stepSamples = ((sampleRate * 60.0) / (track.bpm * 4.0)).toInt().coerceAtLeast(512)
                val pcm = ShortArray(stepSamples)
                var step = 0
                var bassPhase = 0.0
                var leadPhase = 0.0
                var subPhase = 0.0
                var noiseLp = 0.0

                while (isActive && enabled) {
                    val idx16 = step % 16
                    val idx8 = (step / 2) % 8
                    val bitMask = 1 shl (15 - idx16)
                    val hasKick = (track.kickPattern and bitMask) != 0
                    val hasSnare = (track.snarePattern and bitMask) != 0
                    val hasHat = (track.hatPattern and bitMask) != 0

                    val bassNote = track.bassMidi[idx8]
                    val leadNote = track.leadMidi[idx16]
                    val bassFreq = if (bassNote > 0) midiToHz(bassNote) else 0.0
                    val leadFreq = if (leadNote > 0) midiToHz(leadNote) else 0.0
                    val isAccent = (idx16 % 4 == 0)

                    for (i in 0 until stepSamples) {
                        val t = i.toDouble() / stepSamples
                        var sample = 0.0

                        // 1. Punchy electronic/acoustic kick drum
                        if (hasKick) {
                            val kFreq = 46.0 + 135.0 * exp(-t * 16.0)
                            val kEnv = exp(-t * 8.5)
                            sample += sin(2.0 * PI * kFreq * (i.toDouble() / sampleRate)) * kEnv * 0.56
                        }

                        // 2. Crisp filtered snare / clap
                        if (hasSnare) {
                            val n = Random.nextDouble(-1.0, 1.0)
                            noiseLp = noiseLp * 0.55 + n * 0.45
                            val sEnv = exp(-t * 13.0)
                            val body = sin(2.0 * PI * 195.0 * (i.toDouble() / sampleRate)) * exp(-t * 18.0) * 0.25
                            sample += (noiseLp * 0.38 + body) * sEnv
                        }

                        // 3. Driving hi-hat pulse
                        if (hasHat) {
                            val n = Random.nextDouble(-1.0, 1.0)
                            val hEnv = exp(-t * if (isAccent) 22.0 else 32.0)
                            sample += (n - noiseLp * 0.8) * hEnv * 0.14
                        }

                        // 4. Driving bassline shaped by track style
                        if (bassFreq > 0.0) {
                            bassPhase += (2.0 * PI * bassFreq) / sampleRate
                            subPhase += (PI * bassFreq) / sampleRate
                            val env = exp(-t * if (track.style == TrackStyle.CLUB_STEALTH) 3.0 else 3.8)
                            val rawBass = when (track.style) {
                                TrackStyle.CLUB_STEALTH ->
                                    sin(bassPhase) * 0.8 + 0.45 * sin(subPhase) + 0.24 * sin(bassPhase * 2.0)
                                TrackStyle.MARIACHI_METAL, TrackStyle.ARCADE_ROCK ->
                                    (sin(bassPhase) * 0.72 + sin(bassPhase * 1.498) * 0.34 + sin(bassPhase * 2.0) * 0.36 + sin(bassPhase * 3.0) * 0.18).coerceIn(-0.95, 0.95) * 1.2
                                TrackStyle.GOTHIC ->
                                    sin(bassPhase) * 0.78 + 0.42 * sin(subPhase) + 0.28 * sin(bassPhase * 1.498)
                                TrackStyle.POLKA_CHASE -> sin(bassPhase) + 0.38 * sin(bassPhase * 2.0)
                                else -> sin(bassPhase) + 0.32 * sin(bassPhase * 2.0) + 0.2 * sin(subPhase)
                            }
                            sample += rawBass * env * 0.35
                        }

                        // 5. Catchy stylized epic lead synth/bell/brass voice
                        if (leadFreq > 0.0) {
                            leadPhase += (2.0 * PI * leadFreq) / sampleRate
                            val atk = (t / 0.04).coerceAtMost(1.0)
                            val env = atk * exp(-t * when (track.style) {
                                TrackStyle.GOTHIC -> 2.4
                                TrackStyle.FESTIVAL -> 4.2
                                else -> 3.2
                            })
                            val leadWave = when (track.style) {
                                TrackStyle.GOTHIC ->
                                    // Haunting bell/music-box timbre with subtle vibrato + choir fifth
                                    sin(leadPhase + sin(step * 0.8 + t * 5.0) * 0.12) * 0.75 +
                                        0.28 * sin(leadPhase * 1.498) +
                                        0.32 * sin(leadPhase * 3.0) * exp(-t * 6.0)
                                TrackStyle.MARIACHI_METAL ->
                                    // Bold brassy harmonic dual-lead (fifth above + octave)
                                    sin(leadPhase) * 0.65 + sin(leadPhase * 2.0) * 0.32 + sin(leadPhase * 1.498) * 0.28
                                TrackStyle.CLUB_STEALTH ->
                                    // Tense Little-Nightmares-meets-neon bass pulse & eerie pluck
                                    sin(leadPhase) * 0.72 + sin(leadPhase * 2.0) * 0.25 * exp(-t * 7.0) + sin(leadPhase * 0.5) * 0.28
                                TrackStyle.CHASE_DNB ->
                                    sin(leadPhase) * 0.68 + sin(leadPhase * 2.0) * 0.36 + sin(leadPhase * 1.498) * 0.22
                                TrackStyle.POLKA_CHASE ->
                                    sin(leadPhase) * 0.72 + sin(leadPhase * 2.0) * 0.24 + sin(leadPhase * 4.0) * 0.10
                                else ->
                                    sin(leadPhase) * 0.75 + sin(leadPhase * 2.0) * 0.26 + sin(leadPhase * 1.498) * 0.18
                            }
                            sample += leadWave * env * 0.27
                        }

                        val clamped = (sample * track.volume * 1.42).coerceIn(-0.94, 0.94)
                        pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
                    }
                    audioTrack.write(pcm, 0, pcm.size)
                    step++
                }
            } catch (_: Throwable) {
                // Audio unavailable on headless preview
            } finally {
                runCatching {
                    audioTrack?.stop()
                    audioTrack?.release()
                }
            }
        }
    }

    private fun midiToHz(midi: Int): Double = 440.0 * Math.pow(2.0, (midi - 69) / 12.0)

    fun release() {
        stop()
        scope.cancel()
    }
}
