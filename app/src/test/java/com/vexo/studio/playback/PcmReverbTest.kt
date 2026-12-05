package com.vexo.studio.playback

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

class PcmReverbTest {
    @Test fun bypassIsBitExactAndNeverChangesBufferBounds() {
        val pcm = buffer(9)
        pcm.position(2)
        pcm.limit(7)
        pcm.putShort(2, Short.MIN_VALUE)
        pcm.putShort(4, Short.MAX_VALUE)
        val dry = pcm.array().clone()
        PcmReverb().process(pcm, 48_000, 2, false, 0)
        assertArrayEquals(dry, pcm.array())
        assertEquals(2, pcm.position())
        assertEquals(7, pcm.limit())
    }

    @Test fun allSixOptionsProduceDifferentStereoTailsWithDrySignalIntact() {
        val processed = (1..6).map { preset ->
            val pcm = impulse(48_000 / 2, 2, 26_000)
            PcmReverb().process(pcm, 48_000, 2, false, preset)
            assertTrue(pcm.getShort(0) > 22_000)
            assertEquals(0, pcm.getShort(2).toInt())
            val peak = (1 until 24_000).maxOf { f ->
                maxOf(abs(pcm.getShort(f * 4).toInt()), abs(pcm.getShort(f * 4 + 2).toInt()))
            }
            assertTrue("Reverb preset $preset produced no useful wet signal", peak > 500)
            assertTrue((1 until 24_000).any { f -> pcm.getShort(f * 4) != pcm.getShort(f * 4 + 2) })
            pcm.array()
        }
        for (i in processed.indices) for (j in 0 until i) {
            assertFalse("Presets ${i + 1} and ${j + 1} rendered identically", processed[i].contentEquals(processed[j]))
        }
    }

    @Test fun splittingPcmBuffersDoesNotChangeReverbOutput() {
        val whole = impulse(16_384, 2, 23_000)
        val split = whole.array().clone()
        val kernel = PcmReverb()
        PcmReverb().process(whole, 44_100, 2, false, 4)
        for (offset in split.indices step 1_028) {
            val range = ByteBuffer.wrap(split)
            range.position(offset)
            range.limit(minOf(offset + 1_028, split.size))
            kernel.process(range, 44_100, 2, false, 4)
            assertEquals(offset, range.position())
        }
        assertArrayEquals(whole.array(), split)
    }

    @Test fun bypassOrSeekResetDropsOldTail() {
        val reverb = PcmReverb()
        reverb.process(impulse(512, 2, 30_000), 48_000, 2, false, 5)
        val disabled = buffer(8_000 * 4)
        reverb.process(disabled, 48_000, 2, false, 0)
        assertTrue(disabled.array().all { it == 0.toByte() })
        val reenabled = buffer(8_000 * 4)
        reverb.process(reenabled, 48_000, 2, false, 5)
        assertTrue(reenabled.array().all { it == 0.toByte() })

        reverb.process(impulse(512, 2, 30_000), 48_000, 2, false, 5)
        reverb.reset()
        val afterSeek = buffer(8_000 * 4)
        reverb.process(afterSeek, 48_000, 2, false, 5)
        assertTrue(afterSeek.array().all { it == 0.toByte() })
    }

    @Test fun monoFloatRemainsFiniteAndOtherMultichannelPcmIsPreserved() {
        val mono = buffer(8_000 * 4)
        mono.putFloat(0, .9f)
        mono.putFloat(4, Float.NaN)
        PcmReverb().process(mono, 48_000, 1, true, 6)
        assertTrue((0 until 8_000).all { mono.getFloat(it * 4).isFinite() })
        assertTrue((2 until 8_000).any { abs(mono.getFloat(it * 4)) > 0.01f })

        val surround = impulse(8_000, 6, 24_000)
        val frameSize = 6 * 2
        for (f in 0 until 8_000) surround.putShort(f * frameSize + 4, (f + 200).toShort())
        PcmReverb().process(surround, 48_000, 6, false, 6)
        assertTrue((0 until 8_000).all { surround.getShort(it * frameSize + 4) == (it + 200).toShort() })
    }

    private fun buffer(size: Int): ByteBuffer = ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN)
    private fun impulse(frames: Int, channels: Int, amplitude: Short): ByteBuffer =
        buffer(frames * channels * 2).apply { putShort(0, amplitude) }
}
