package com.example.game

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import com.example.R
import java.util.Collections
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class CrowdReactionType {
    RUN, FOUR, SIX, WICKET, VICTORY
}

enum class AmbientLevel {
    IDLE, LIVE
}

class StadiumAudioEngine(context: Context? = null) {
    private val sampleRate = 44100
    private val pinkNoise: FloatArray = generatePinkNoise(sampleRate * 3)
    private val voices = CopyOnWriteArrayList<AudioVoice>()

    // Android SoundPool for low-latency SFX (deliveries, wickets, bat cracks, crowd cheers)
    private val soundPool: SoundPool?
    private val loadedSampleIds: MutableSet<Int> = Collections.synchronizedSet(HashSet())
    private var sfxUiClick: Int = 0
    private var sfxBowlRelease: Int = 0
    private var sfxPitchBounce: Int = 0
    private var sfxBatWhoosh: Int = 0
    private var sfxBatCrack: Int = 0
    private var sfxWicketStumps: Int = 0
    private var sfxCrowdCheerFour: Int = 0
    private var sfxCrowdRoarSix: Int = 0
    private var sfxCrowdVictory: Int = 0

    @Volatile
    private var muted = false

    @Volatile
    private var ambientActive = false

    @Volatile
    private var ambientTargetGain = 0.045f

    private var ambientCurrentGain = 0.0f
    private var ambientReadIdx = 0
    private var ambientPhase = 0.0
    private var ambientBpZ1 = 0f
    private var ambientBpZ2 = 0f

    @Volatile
    private var running = false
    private var audioThread: Thread? = null
    private var audioTrack: AudioTrack? = null

    init {
        if (context != null) {
            val appCtx = context.applicationContext
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(10)
                .setAudioAttributes(attrs)
                .build()
            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    loadedSampleIds.add(sampleId)
                }
            }
            sfxUiClick = pool.load(appCtx, R.raw.sfx_ui_click, 1)
            sfxBowlRelease = pool.load(appCtx, R.raw.sfx_bowl_release, 1)
            sfxPitchBounce = pool.load(appCtx, R.raw.sfx_pitch_bounce, 1)
            sfxBatWhoosh = pool.load(appCtx, R.raw.sfx_bat_whoosh, 1)
            sfxBatCrack = pool.load(appCtx, R.raw.sfx_bat_crack, 1)
            sfxWicketStumps = pool.load(appCtx, R.raw.sfx_wicket_stumps, 1)
            sfxCrowdCheerFour = pool.load(appCtx, R.raw.sfx_crowd_cheer_four, 1)
            sfxCrowdRoarSix = pool.load(appCtx, R.raw.sfx_crowd_roar_six, 1)
            sfxCrowdVictory = pool.load(appCtx, R.raw.sfx_crowd_victory, 1)
            soundPool = pool
        } else {
            soundPool = null
        }
    }

    private fun playFromPool(
        sampleId: Int,
        volume: Float,
        rate: Float = 1.0f,
        priority: Int = 1
    ): Boolean {
        val pool = soundPool ?: return false
        if (sampleId == 0 || !loadedSampleIds.contains(sampleId)) return false
        val clampedVol = volume.coerceIn(0.05f, 1.0f)
        val clampedRate = rate.coerceIn(0.55f, 1.85f)
        return pool.play(sampleId, clampedVol, clampedVol, priority, 0, clampedRate) != 0
    }

    private interface AudioVoice {
        // Returns true while still alive
        fun mixInto(buffer: FloatArray, count: Int, sampleRate: Int, pinkNoise: FloatArray): Boolean
    }

    fun startIfNeeded() {
        if (running) return
        running = true
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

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
            .setBufferSizeInBytes(minBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack = track
        track.play()

        audioThread = Thread({
            val chunkSamples = 512
            val floatBuf = FloatArray(chunkSamples)
            val pcmBuf = ShortArray(chunkSamples)
            val twoPi = 2.0 * PI

            while (running) {
                floatBuf.fill(0f)

                if (ambientActive) {
                    ambientCurrentGain += (ambientTargetGain - ambientCurrentGain) * 0.015f
                    for (i in 0 until chunkSamples) {
                        val n = pinkNoise[ambientReadIdx]
                        ambientReadIdx = (ambientReadIdx + 1) % pinkNoise.size
                        // Simple 1-pole smoothed crowd murmur filter
                        ambientBpZ1 += 0.08f * (n - ambientBpZ1)
                        ambientBpZ2 += 0.28f * (ambientBpZ1 - ambientBpZ2)
                        val band = ambientBpZ1 - ambientBpZ2 * 0.55f
                        ambientPhase += twoPi * 0.18 / sampleRate
                        if (ambientPhase > twoPi) ambientPhase -= twoPi
                        val swell = 1.0f + 0.22f * sin(ambientPhase).toFloat()
                        floatBuf[i] += band * ambientCurrentGain * swell
                    }
                }

                val dead = mutableListOf<AudioVoice>()
                for (v in voices) {
                    if (!v.mixInto(floatBuf, chunkSamples, sampleRate, pinkNoise)) {
                        dead.add(v)
                    }
                }
                if (dead.isNotEmpty()) {
                    voices.removeAll(dead.toSet())
                }

                val master = if (muted) 0f else 0.85f
                for (i in 0 until chunkSamples) {
                    val sample = (floatBuf[i] * master).coerceIn(-0.98f, 0.98f)
                    pcmBuf[i] = (sample * 32767f).toInt().toShort()
                }

                try {
                    track.write(pcmBuf, 0, chunkSamples)
                } catch (_: Throwable) {
                    break
                }
            }
        }, "StadiumAudioMixer").apply {
            isDaemon = true
            start()
        }
    }

    fun setMuted(mute: Boolean) {
        muted = mute
        if (mute) {
            soundPool?.autoPause()
        } else {
            soundPool?.autoResume()
        }
    }

    fun isMuted(): Boolean = muted

    fun startAmbientCrowd() {
        startIfNeeded()
        ambientActive = true
    }

    fun setAmbientLevel(level: AmbientLevel) {
        ambientTargetGain = if (level == AmbientLevel.LIVE) 0.095f else 0.048f
    }

    fun playUiClick() {
        if (muted) return
        if (playFromPool(sfxUiClick, volume = 0.42f, rate = 1.0f, priority = 0)) return
        startIfNeeded()
        voices.add(
            SweepOscVoice(
                wave = WaveType.SINE,
                startFreq = 640f,
                endFreq = 420f,
                peakGain = 0.09f,
                durationSec = 0.045f,
                delaySec = 0f
            )
        )
    }

    fun playBowlReleaseLock(grade: TimingGrade) {
        if (muted) return
        val rate = when (grade) {
            TimingGrade.PERFECT -> 1.28f
            TimingGrade.GOOD -> 1.08f
            TimingGrade.EARLY -> 0.85f
            TimingGrade.LATE, TimingGrade.MISS -> 0.95f
        }
        val vol = if (grade == TimingGrade.PERFECT) 0.65f else 0.48f
        if (playFromPool(sfxUiClick, volume = vol, rate = rate, priority = 1)) return
        playUiClick()
    }

    fun playBowlingDelivery(spec: DeliverySpec) {
        if (muted) return
        val rate = when (spec.kind) {
            DeliveryKind.FAST_YORKER -> 1.18f
            DeliveryKind.BOUNCER -> 1.10f
            DeliveryKind.SEAM_GOOD -> 1.00f
            DeliveryKind.SLOW_CUTTER -> 0.86f
            DeliveryKind.OFF_SPIN -> 0.80f
        }
        val vol = ((spec.speedKmh - 80f) / 70f).coerceIn(0f, 1f) * 0.25f + 0.58f
        if (playFromPool(sfxBowlRelease, volume = vol, rate = rate, priority = 2)) return
        startIfNeeded()
        voices.add(
            NoiseBurstVoice(
                durationSec = 0.16f,
                attackSec = 0.03f,
                peakGain = 0.20f,
                startCutoff = 520f * rate,
                endCutoff = 1750f * rate,
                delaySec = 0f,
                highPass = false
            )
        )
    }

    fun playPitchBounce(kind: DeliveryKind = DeliveryKind.SEAM_GOOD) {
        if (muted) return
        val rate = when (kind) {
            DeliveryKind.OFF_SPIN -> 1.16f
            DeliveryKind.BOUNCER -> 1.08f
            DeliveryKind.SEAM_GOOD -> 1.00f
            DeliveryKind.FAST_YORKER -> 0.94f
            DeliveryKind.SLOW_CUTTER -> 0.90f
        }
        if (playFromPool(sfxPitchBounce, volume = 0.72f, rate = rate, priority = 2)) return
        startIfNeeded()
        voices.add(
            SweepOscVoice(
                wave = WaveType.TRIANGLE,
                startFreq = 165f * rate,
                endFreq = 58f,
                peakGain = 0.20f,
                durationSec = 0.08f,
                delaySec = 0f
            )
        )
    }

    fun playSwingWhoosh() {
        if (muted) return
        if (playFromPool(sfxBatWhoosh, volume = 0.55f, rate = 1.0f, priority = 1)) return
        startIfNeeded()
        voices.add(
            NoiseBurstVoice(
                durationSec = 0.14f,
                attackSec = 0.04f,
                peakGain = 0.15f,
                startCutoff = 420f,
                endCutoff = 1150f,
                delaySec = 0f,
                highPass = false
            )
        )
    }

    fun playBatImpact(grade: TimingGrade) {
        if (muted || grade == TimingGrade.MISS) return
        val isPerfect = grade == TimingGrade.PERFECT
        val isGood = grade == TimingGrade.GOOD
        val vol = if (isPerfect) 0.96f else if (isGood) 0.72f else 0.46f
        val rate = if (isPerfect) 1.0f else if (isGood) 0.95f else 1.16f
        if (playFromPool(sfxBatCrack, volume = vol, rate = rate, priority = 3)) return

        startIfNeeded()
        // Willow knock
        voices.add(
            SweepOscVoice(
                wave = if (isPerfect) WaveType.TRIANGLE else WaveType.SINE,
                startFreq = if (isPerfect) 340f else if (isGood) 280f else 420f,
                endFreq = if (isPerfect) 95f else 120f,
                peakGain = if (isPerfect) 0.60f else if (isGood) 0.42f else 0.26f,
                durationSec = 0.11f,
                delaySec = 0f
            )
        )

        // Leather-on-willow crack transient
        voices.add(
            NoiseBurstVoice(
                durationSec = if (isPerfect) 0.075f else 0.055f,
                attackSec = 0.004f,
                peakGain = if (isPerfect) 0.68f else if (isGood) 0.44f else 0.28f,
                startCutoff = if (isPerfect) 2100f else if (isGood) 1750f else 2800f,
                endCutoff = 1200f,
                delaySec = 0f,
                highPass = true
            )
        )
    }

    fun playWicket(dismissal: DismissalKind? = DismissalKind.BOWLED) {
        if (muted) return
        val playedStumps = if (dismissal == DismissalKind.CAUGHT) {
            playFromPool(sfxCrowdCheerFour, volume = 0.85f, rate = 1.08f, priority = 4)
        } else {
            val timber = playFromPool(sfxWicketStumps, volume = 0.96f, rate = 1.0f, priority = 5)
            val roar = playFromPool(sfxCrowdCheerFour, volume = 0.72f, rate = 1.06f, priority = 4)
            timber || roar
        }
        if (playedStumps) return
        playCrowdReactionFallback(CrowdReactionType.WICKET)
    }

    fun playCrowdReaction(type: CrowdReactionType) {
        if (muted) return
        val played = when (type) {
            CrowdReactionType.WICKET -> {
                val timber = playFromPool(sfxWicketStumps, volume = 0.95f, rate = 1.0f, priority = 5)
                val roar = playFromPool(sfxCrowdCheerFour, volume = 0.72f, rate = 1.06f, priority = 4)
                timber || roar
            }
            CrowdReactionType.VICTORY -> playFromPool(sfxCrowdVictory, volume = 0.98f, rate = 1.0f, priority = 5)
            CrowdReactionType.SIX -> playFromPool(sfxCrowdRoarSix, volume = 0.95f, rate = 1.0f, priority = 4)
            CrowdReactionType.FOUR -> playFromPool(sfxCrowdCheerFour, volume = 0.82f, rate = 1.02f, priority = 3)
            CrowdReactionType.RUN -> playFromPool(sfxCrowdCheerFour, volume = 0.40f, rate = 0.95f, priority = 2)
        }
        if (played) return
        playCrowdReactionFallback(type)
    }

    private fun playCrowdReactionFallback(type: CrowdReactionType) {
        startIfNeeded()

        if (type == CrowdReactionType.WICKET) {
            listOf(0f, 0.045f, 0.10f).forEachIndexed { idx, offset ->
                voices.add(
                    SweepOscVoice(
                        wave = WaveType.SQUARE,
                        startFreq = 680f + idx * 140f,
                        endFreq = 210f,
                        peakGain = 0.20f,
                        durationSec = 0.075f,
                        delaySec = offset
                    )
                )
            }
            voices.add(
                NoiseBurstVoice(
                    durationSec = 1.55f,
                    attackSec = 0.18f,
                    peakGain = 0.40f,
                    startCutoff = 920f,
                    endCutoff = 340f,
                    delaySec = 0.05f,
                    highPass = false
                )
            )
            return
        }

        val duration = when (type) {
            CrowdReactionType.VICTORY -> 2.8f
            CrowdReactionType.SIX -> 2.2f
            CrowdReactionType.FOUR -> 1.55f
            CrowdReactionType.RUN -> 0.85f
            else -> 0.85f
        }
        val peakGain = when (type) {
            CrowdReactionType.VICTORY -> 0.52f
            CrowdReactionType.SIX -> 0.48f
            CrowdReactionType.FOUR -> 0.34f
            CrowdReactionType.RUN -> 0.16f
            else -> 0.16f
        }
        val peakFreq = when (type) {
            CrowdReactionType.SIX, CrowdReactionType.VICTORY -> 1450f
            CrowdReactionType.FOUR -> 1180f
            else -> 760f
        }

        // Layer 1: Swelling crowd roar
        voices.add(
            NoiseBurstVoice(
                durationSec = duration,
                attackSec = 0.22f,
                peakGain = peakGain,
                startCutoff = 420f,
                endCutoff = peakFreq,
                delaySec = 0f,
                highPass = false
            )
        )

        // Layer 2: Applause shimmer
        if (type != CrowdReactionType.RUN) {
            voices.add(
                NoiseBurstVoice(
                    durationSec = duration * 0.9f,
                    attackSec = 0.22f,
                    peakGain = peakGain * 0.32f,
                    startCutoff = 1800f,
                    endCutoff = 1800f,
                    delaySec = 0.08f,
                    highPass = true
                )
            )
        }

        // Layer 3: Stadium brass chord for SIX & VICTORY
        if (type == CrowdReactionType.SIX || type == CrowdReactionType.VICTORY) {
            val freqs = if (type == CrowdReactionType.VICTORY) {
                listOf(261.63f, 329.63f, 392.0f, 523.25f)
            } else {
                listOf(293.66f, 440.0f)
            }
            freqs.forEachIndexed { idx, freq ->
                voices.add(
                    SweepOscVoice(
                        wave = WaveType.SAWTOOTH,
                        startFreq = freq,
                        endFreq = freq,
                        peakGain = 0.055f,
                        durationSec = if (type == CrowdReactionType.VICTORY) 1.0f else 0.55f,
                        delaySec = if (type == CrowdReactionType.VICTORY) idx * 0.09f else 0.12f
                    )
                )
            }
        }
    }

    fun release() {
        running = false
        try {
            soundPool?.release()
        } catch (_: Throwable) {
        }
        loadedSampleIds.clear()
        try {
            audioThread?.join(250)
        } catch (_: InterruptedException) {
        }
        audioThread = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Throwable) {
        }
        audioTrack = null
        voices.clear()
    }

    private enum class WaveType {
        SINE, TRIANGLE, SQUARE, SAWTOOTH
    }

    private class SweepOscVoice(
        private val wave: WaveType,
        private val startFreq: Float,
        private val endFreq: Float,
        private val peakGain: Float,
        private val durationSec: Float,
        private val delaySec: Float
    ) : AudioVoice {
        private var elapsed = -delaySec
        private var phase = 0f

        override fun mixInto(
            buffer: FloatArray,
            count: Int,
            sampleRate: Int,
            pinkNoise: FloatArray
        ): Boolean {
            val dt = 1f / sampleRate
            for (i in 0 until count) {
                elapsed += dt
                if (elapsed < 0f) continue
                if (elapsed >= durationSec) return false

                val p = (elapsed / durationSec).coerceIn(0f, 1f)
                val freq = startFreq + (endFreq - startFreq) * p
                phase += freq * dt
                if (phase >= 1f) phase -= 1f

                val raw = when (wave) {
                    WaveType.SINE -> sin(phase * 2f * PI.toFloat())
                    WaveType.TRIANGLE -> 1f - 4f * kotlin.math.abs(phase - 0.5f)
                    WaveType.SQUARE -> if (phase < 0.5f) 1f else -1f
                    WaveType.SAWTOOTH -> 2f * phase - 1f
                }

                val env = if (p < 0.08f) p / 0.08f else exp(-3.5f * ((p - 0.08f) / 0.92f))
                buffer[i] += raw * peakGain * env
            }
            return elapsed < durationSec
        }
    }

    private class NoiseBurstVoice(
        private val durationSec: Float,
        private val attackSec: Float,
        private val peakGain: Float,
        private val startCutoff: Float,
        private val endCutoff: Float,
        private val delaySec: Float,
        private val highPass: Boolean
    ) : AudioVoice {
        private var elapsed = -delaySec
        private var readIdx = Random.nextInt(44100)
        private var lpState = 0f
        private var hpPrev = 0f

        override fun mixInto(
            buffer: FloatArray,
            count: Int,
            sampleRate: Int,
            pinkNoise: FloatArray
        ): Boolean {
            val dt = 1f / sampleRate
            val nLen = pinkNoise.size
            for (i in 0 until count) {
                elapsed += dt
                if (elapsed < 0f) continue
                if (elapsed >= durationSec) return false

                val p = (elapsed / durationSec).coerceIn(0f, 1f)
                val n = pinkNoise[readIdx]
                readIdx = (readIdx + 1) % nLen

                val cutoff = startCutoff + (endCutoff - startCutoff) * p
                val alpha = ((2f * PI.toFloat() * cutoff * dt) / (1f + 2f * PI.toFloat() * cutoff * dt))
                    .coerceIn(0.01f, 0.95f)

                val filtered = if (highPass) {
                    val hp = n - lpState
                    lpState += alpha * (n - lpState)
                    val out = hp - hpPrev * 0.2f
                    hpPrev = hp
                    out
                } else {
                    lpState += alpha * (n - lpState)
                    lpState
                }

                val env = if (elapsed < attackSec) {
                    elapsed / attackSec.coerceAtLeast(0.001f)
                } else {
                    val rem = ((elapsed - attackSec) / (durationSec - attackSec).coerceAtLeast(0.001f))
                        .coerceIn(0f, 1f)
                    (1f - rem) * (1f - rem * 0.35f)
                }

                buffer[i] += filtered * peakGain * env
            }
            return elapsed < durationSec
        }
    }

    private fun generatePinkNoise(length: Int): FloatArray {
        val out = FloatArray(length)
        var b0 = 0f
        var b1 = 0f
        var b2 = 0f
        var b3 = 0f
        var b4 = 0f
        var b5 = 0f
        var b6 = 0f
        for (i in 0 until length) {
            val white = Random.nextFloat() * 2f - 1f
            b0 = 0.99886f * b0 + white * 0.0555179f
            b1 = 0.99332f * b1 + white * 0.0750759f
            b2 = 0.96900f * b2 + white * 0.1538520f
            b3 = 0.86650f * b3 + white * 0.3104856f
            b4 = 0.55000f * b4 + white * 0.5329522f
            b5 = -0.7616f * b5 - white * 0.0168980f
            out[i] = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362f) * 0.18f
            b6 = white * 0.115926f
        }
        return out
    }
}
