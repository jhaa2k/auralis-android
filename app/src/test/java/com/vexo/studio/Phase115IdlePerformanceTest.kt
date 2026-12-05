package com.vexo.studio
import com.vexo.studio.engine.audio.AudioProviderEngine
import com.vexo.studio.model.AudioProviderConfig
import com.vexo.studio.playback.PlaybackClock
import org.junit.Assert.*
import org.junit.Test
class Phase115IdlePerformanceTest{
    @Test fun freezeReusesSnapshotButGenerationAndConfigInvalidateIt(){
        val c=AudioProviderConfig(sampleOutCount=64)
        val e=AudioProviderEngine(c)
        fun idle(g:Int)=e.process(null,44100,16f,g,false,true)
        val a=idle(1)
        assertSame(a,idle(1))
        val b=idle(2)
        assertNotSame(a,b)
        e.updateConfig(c.copy(sampleOutCount=96))
        val d=idle(2)
        assertEquals(96,d.bars.size)
        assertNotSame(b,d)
        assertSame(d,idle(2))
        val active=e.process(FloatArray(1024){.1f},44100,16f,2,true,false)
        assertNotSame(d,active)
    }
    @Test fun disabledProviderReusesSilentSnapshot(){
        val e=AudioProviderEngine(AudioProviderConfig(enabled=false))
        val a=e.process(null,44100,16f,1,true,false)
        val b=e.process(null,44100,16f,1,true,false)
        assertSame(a,b)
        assertTrue(b.bars.all{it==0f})
    }
    @Test fun idleClockReducesWakeupsWithoutSlowingPlayingClock(){
        assertEquals(32L,PlaybackClock.pollIntervalMs(true,false))
        assertEquals(32L,PlaybackClock.pollIntervalMs(true,true))
        assertEquals(250L,PlaybackClock.pollIntervalMs(false,false))
    }
}
