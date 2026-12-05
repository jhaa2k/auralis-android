package com.vexo.studio.playback

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import com.vexo.studio.engine.audio.PcmRingBuffer
import java.nio.ByteBuffer

/**
 * Taps original PCM into [PcmRingBuffer] before applying optional playback-only
 * reverb. The original input is not mutated and bypass is bit-exact.
 */
@UnstableApi
class PcmTapAudioProcessor(
    private val ringBuffer: PcmRingBuffer
) : BaseAudioProcessor() {

    private val reverb = PcmReverb()

    @Volatile
    internal var reverbPreset: Int = 0

    @Volatile
    var channelSelectMode: Int = 0 // 0=mix, 1=left, 2=right

    @Volatile
    var playbackClockUsProvider: () -> Long = { 0L }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding == C.ENCODING_PCM_16BIT ||
            inputAudioFormat.encoding == C.ENCODING_PCM_FLOAT
        ) {
            ringBuffer.resetGeneration(inputAudioFormat.sampleRate, inputAudioFormat.channelCount)
            return inputAudioFormat
        }
        return AudioProcessor.AudioFormat.NOT_SET
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining <= 0) return

        when (inputAudioFormat.encoding) {
            C.ENCODING_PCM_FLOAT -> ringBuffer.writePcmFloat(
                buffer = inputBuffer,
                channels = inputAudioFormat.channelCount,
                sampleRateHz = inputAudioFormat.sampleRate,
                mediaTimestampUs = playbackClockUsProvider(),
                channelSelect = 0
            )
            else -> ringBuffer.writePcm16(
                buffer = inputBuffer,
                channels = inputAudioFormat.channelCount,
                sampleRateHz = inputAudioFormat.sampleRate,
                mediaTimestampUs = playbackClockUsProvider(),
                channelSelect = 0
            )
        }

        val out = replaceOutputBuffer(remaining)
        out.put(inputBuffer)
        out.flip()
        reverb.process(out, inputAudioFormat.sampleRate, inputAudioFormat.channelCount,
            inputAudioFormat.encoding == C.ENCODING_PCM_FLOAT, reverbPreset)
    }

    override fun onFlush() {
        reverb.reset()
        ringBuffer.resetGeneration(inputAudioFormat.sampleRate, inputAudioFormat.channelCount)
    }

    override fun onReset() {
        reverb.reset()
        ringBuffer.resetGeneration()
    }
}
