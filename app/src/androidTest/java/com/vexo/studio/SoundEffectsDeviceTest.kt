package com.vexo.studio

import android.content.Context
import android.content.ContextWrapper
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vexo.studio.engine.audio.PcmRingBuffer
import com.vexo.studio.playback.PcmTapAudioProcessor
import com.vexo.studio.playback.SoundEffects
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.nio.ByteBuffer
import java.nio.ByteOrder

@UnstableApi
@RunWith(AndroidJUnit4::class)
class SoundEffectsDeviceTest {
    @Test fun reverbControlsApplyToLivePcmWithoutADeviceEffectSession() {
        val prefsName = "reverb_smoke_test"
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        app.deleteSharedPreferences(prefsName)
        val isolated = object : ContextWrapper(app) {
            override fun getSharedPreferences(name: String, mode: Int) =
                app.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        }
        val ring = PcmRingBuffer()
        val processor = PcmTapAudioProcessor(ring)
        val frames = 12_000
        fun pcm(withImpulse: Boolean): ByteBuffer =
            ByteBuffer.allocateDirect(frames * 4).order(ByteOrder.LITTLE_ENDIAN).apply {
                if (withImpulse) putShort(0, 30_000)
            }

        processor.configure(AudioProcessor.AudioFormat(48_000, 2, C.ENCODING_PCM_16BIT))
        processor.flush()
        try {
            SoundEffects(isolated) { processor.reverbPreset = it }.use { effects ->
                effects.attach(0)
                assertTrue(effects.state.value.reverbSupported)
                effects.reverb(5) // Large Hall
                processor.queueInput(pcm(true))
                val dry = processor.output.order(ByteOrder.LITTLE_ENDIAN)
                assertEquals(30_000, dry.getShort(0).toInt())
                assertTrue((1 until frames).all { dry.getInt(it * 4) == 0 })

                effects.enable(true)
                assertEquals(5, effects.state.value.reverb)
                processor.queueInput(pcm(true))
                val wet = processor.output.order(ByteOrder.LITTLE_ENDIAN)
                assertEquals(frames * 4, wet.remaining())
                assertTrue((1 until frames).any { wet.getInt(it * 4) != 0 })
                val dryLeft = FloatArray(frames)
                val dryRight = FloatArray(frames)
                assertTrue(ring.readStereoWindows(null, dryLeft, dryRight, ring.currentGeneration(), frames))
                assertEquals(30_000 / 32768f, dryLeft[0], 1e-6f)
                assertTrue((1 until frames).all { dryLeft[it] == 0f && dryRight[it] == 0f })

                effects.reverb(0)
                processor.queueInput(pcm(false))
                val silent = processor.output.order(ByteOrder.LITTLE_ENDIAN)
                assertTrue((0 until frames).all { silent.getInt(it * 4) == 0 })
            }
        } finally {
            processor.reset()
            app.deleteSharedPreferences(prefsName)
        }
    }
}
