package com.vexo.studio.playback

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Playback-only room ambience, applied after the dry visualizer tap. Four damped
 * combs and two diffusers on each side produce stereo reflections without relying
 * on an OEM auxiliary effect, global mixer, or Android audio-session routing.
 * State is confined to the audio thread. Buffers are allocated only on format or
 * preset changes; bypass leaves every sample unchanged.
 */
internal class PcmReverb {
    private var network: StereoRoom? = null
    private var activePreset = 0
    private var sampleRate = 0
    private var channels = 0

    fun reset() {
        network = null
        activePreset = 0
    }

    fun process(buffer: ByteBuffer, rate: Int, channelCount: Int, floatingPoint: Boolean, preset: Int) {
        val nextPreset = preset.coerceIn(0, PRESETS.size)
        if (nextPreset == 0 || rate <= 0 || channelCount <= 0) {
            if (activePreset != 0) reset()
            return
        }
        if (nextPreset != activePreset || rate != sampleRate || channelCount != channels) {
            activePreset = nextPreset
            sampleRate = rate
            channels = channelCount
            network = StereoRoom(rate, PRESETS[nextPreset - 1])
        }

        val room = checkNotNull(network)
        val sampleBytes = if (floatingPoint) 4 else 2
        val frameBytes = sampleBytes * channelCount
        val stereo = channelCount > 1
        var offset = buffer.position()
        val last = buffer.limit() - frameBytes
        buffer.order(ByteOrder.LITTLE_ENDIAN)
        // Only the front channels are processed for multichannel sources. Preserve
        // the channel count/layout, all other channels and the PCM clock exactly.
        while (offset <= last) {
            val left = if (floatingPoint) clean(buffer.getFloat(offset)) else buffer.getShort(offset) / 32768f
            val right = if (!stereo) left
                else if (floatingPoint) clean(buffer.getFloat(offset + sampleBytes))
                else buffer.getShort(offset + sampleBytes) / 32768f
            room.tick(left, right, stereo)
            if (floatingPoint) {
                buffer.putFloat(offset, room.left)
                if (stereo) buffer.putFloat(offset + sampleBytes, room.right)
            } else {
                buffer.putShort(offset, toShort(room.left))
                if (stereo) buffer.putShort(offset + sampleBytes, toShort(room.right))
            }
            offset += frameBytes
        }
    }

    private fun clean(value: Float): Float = if (value.isFinite()) value.coerceIn(-1f, 1f) else 0f
    private fun toShort(value: Float): Short =
        (value * 32768f).roundToInt().coerceIn(-32768, 32767).toShort()

    private data class Preset(
        val size: Float,
        val decaySeconds: Float,
        val damping: Float,
        val wet: Float
    )

    private class StereoRoom(rate: Int, private val preset: Preset) {
        private val leftRoom = Side(rate, preset, 0f)
        private val rightRoom = Side(rate, preset, 2.1f)
        var left = 0f
            private set
        var right = 0f
            private set

        fun tick(dryLeft: Float, dryRight: Float, stereo: Boolean) {
            val mono = (dryLeft + dryRight) * .5f
            val wetL = leftRoom.tick(dryLeft * .65f + mono * .35f)
            val wetR = if (stereo) rightRoom.tick(dryRight * .65f + mono * .35f) else wetL
            left = mix(dryLeft, wetL)
            right = mix(dryRight, wetR)
        }

        private fun mix(dry: Float, wet: Float): Float =
            (dry * (1f - preset.wet * .28f) + wet * preset.wet).coerceIn(-1f, 1f)
    }

    private class Side(rate: Int, preset: Preset, offsetMs: Float) {
        private val combs = Array(COMB_MS.size) { i ->
            val ms = COMB_MS[i] * preset.size + offsetMs
            val frames = frames(rate, ms)
            // By definition a 60 dB amplitude fade is a gain of 0.001.
            val feedback = .001f.pow(frames / (rate * preset.decaySeconds)).coerceAtMost(.93f)
            Comb(frames, feedback, preset.damping)
        }
        private val diffuserA = Diffuser(frames(rate, 5.1f * preset.size + offsetMs * .24f))
        private val diffuserB = Diffuser(frames(rate, 2.8f * preset.size + offsetMs * .17f))

        fun tick(input: Float): Float {
            var tail = 0f
            for (i in combs.indices) tail += combs[i].tick(input)
            return diffuserB.tick(diffuserA.tick(tail * .25f))
        }
    }

    private class Comb(samples: Int, private val feedback: Float, private val damping: Float) {
        private val delay = FloatArray(samples)
        private var index = 0
        private var filtered = 0f

        fun tick(input: Float): Float {
            val output = delay[index]
            filtered = output * (1f - damping) + filtered * damping
            // Truncate inaudible tails to avoid denormal floating-point work.
            delay[index] = input + if (filtered > 1e-7f || filtered < -1e-7f) filtered * feedback else 0f
            if (++index == delay.size) index = 0
            return output
        }
    }

    private class Diffuser(samples: Int) {
        private val delay = FloatArray(samples)
        private var index = 0

        fun tick(input: Float): Float {
            val delayed = delay[index]
            val output = delayed - input * .5f
            delay[index] = input + output * .5f
            if (++index == delay.size) index = 0
            return output
        }
    }

    private companion object {
        val COMB_MS = floatArrayOf(26.7f, 31.1f, 34.9f, 40.7f)
        // Stable values correspond to the existing FX selector and stored preference.
        val PRESETS = arrayOf(
            Preset(.45f, .36f, .53f, .20f), // Small room
            Preset(.63f, .62f, .50f, .25f), // Medium room
            Preset(.81f, .91f, .46f, .29f), // Large room
            Preset(1f, 1.28f, .42f, .32f), // Medium hall
            Preset(1.32f, 1.85f, .39f, .37f), // Large hall
            Preset(.72f, 1.38f, .23f, .34f) // Plate
        )

        fun frames(rate: Int, ms: Float): Int = (rate * ms / 1000f).roundToInt().coerceAtLeast(1)
    }
}
