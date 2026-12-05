package com.vexo.studio

import com.vexo.studio.engine.audio.PcmRingBuffer
import org.junit.Assert.*
import org.junit.Test

class Phase103AudioTimingTest {
    @Test fun windowFormatAndGenerationMatchCapturedSamples(){
        val ring=PcmRingBuffer(1024)
        ring.writeFloatSamples(floatArrayOf(.5f,-.25f,.25f,-.5f),48000,2)
        val mix=FloatArray(2);val left=FloatArray(2);val right=FloatArray(2)
        val a=ring.captureStereoWindow(mix,left,right,2)
        assertEquals(48000,a.sampleRate)
        assertEquals(2L,a.endFrame)
        assertEquals(ring.currentGeneration(),a.generation)
        assertArrayEquals(floatArrayOf(.5f,.25f),left,.0001f)
        assertArrayEquals(floatArrayOf(-.25f,-.5f),right,.0001f)
        assertArrayEquals(floatArrayOf(.125f,-.125f),mix,.0001f)
        ring.resetGeneration(44100,1)
        val b=ring.captureStereoWindow(mix,left,right,2)
        assertNotEquals(a.generation,b.generation)
        assertEquals(44100,b.sampleRate)
        assertEquals(-1L,b.endFrame)
    }
    @Test fun partialWindowIsPaddedAndMonoChannelsAgree(){
        val ring=PcmRingBuffer(1024)
        ring.writeFloatSamples(floatArrayOf(.25f),32000,1)
        val a=FloatArray(3);val b=FloatArray(3);val c=FloatArray(3)
        val stamp=ring.captureStereoWindow(a,b,c,3)
        assertEquals(1L,stamp.endFrame)
        assertEquals(32000,stamp.sampleRate)
        assertArrayEquals(floatArrayOf(0f,0f,.25f),a,.0001f)
        assertArrayEquals(a,b,.0001f);assertArrayEquals(a,c,.0001f)
    }
}
