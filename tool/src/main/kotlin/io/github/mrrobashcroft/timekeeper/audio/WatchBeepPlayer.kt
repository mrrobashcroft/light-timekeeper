package io.github.mrrobashcroft.timekeeper.audio

import com.thelightphone.sdk.LightVibrator
import com.thelightphone.sdk.audio.LightAudio
import com.thelightphone.sdk.audio.LightAudioUsage
import com.thelightphone.sdk.audio.LightAudioVoice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds

class WatchBeepPlayer(
    private val vibrator: LightVibrator,
    private val lightAudio: LightAudio? = null,
) {
    private var voice: LightAudioVoice? = null

    init {
        runCatching {
            lightAudio?.let {
                val rate = it.capabilities.sampleRate
                voice = it.newVoice(usage = LightAudioUsage.Alarm, sampleRate = rate)
            }
        }
    }

    private fun generateBeepPcm(sampleRate: Int = 44100, freqHz: Double = 2400.0, durationMs: Int = 80): ShortArray {
        val frames = (sampleRate.toLong() * durationMs / 1000L).toInt()
        val envelopeFrames = min(frames / 2, sampleRate * 5 / 1000)
        return ShortArray(frames) { frame ->
            val attack = if (envelopeFrames == 0) 1.0 else min(1.0, frame.toDouble() / envelopeFrames)
            val release = if (envelopeFrames == 0) 1.0 else min(1.0, (frames - 1 - frame).toDouble() / envelopeFrames)
            val envelope = min(attack, release)
            (sin(2.0 * PI * freqHz * frame / sampleRate) * envelope * (Short.MAX_VALUE * 0.7)).toInt().toShort()
        }
    }

    fun playClick() {
        vibrator.click()
    }

    fun playHourlyChime() {
        CoroutineScope(Dispatchers.Default).launch {
            vibrator.click()
            val sampleRate = lightAudio?.capabilities?.sampleRate ?: 44100
            val pcm = generateBeepPcm(sampleRate, 2400.0, 70)
            voice?.play(pcm)
            delay(120)
            vibrator.click()
            voice?.play(pcm)
        }
    }

    fun playPhaseBeep(isFinal: Boolean = false) {
        CoroutineScope(Dispatchers.Default).launch {
            val sampleRate = lightAudio?.capabilities?.sampleRate ?: 44100
            if (isFinal) {
                val pcm = generateBeepPcm(sampleRate, 2800.0, 150)
                repeat(3) {
                    vibrator.vibrate(120.milliseconds)
                    voice?.play(pcm)
                    delay(220)
                }
            } else {
                val pcm = generateBeepPcm(sampleRate, 2200.0, 100)
                vibrator.vibrate(80.milliseconds)
                voice?.play(pcm)
            }
        }
    }

    fun release() {
        voice = null
    }
}
