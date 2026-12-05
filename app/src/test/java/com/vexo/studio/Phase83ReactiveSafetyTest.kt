package com.vexo.studio

import com.vexo.studio.engine.audio.*
import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test

class Phase83ReactiveSafetyTest {
    @Test fun invalidImportedProviderSettingsCannotPoisonPlaybackOrDecay(){
        val invalid=AudioProviderConfig(fftSize=256,sampleOutCount=32,smooth=Float.NaN,preSmooth=Float.POSITIVE_INFINITY,
            releaseMs=Float.NaN,filterStrength=Float.NaN,lowerHz=Float.NaN,beatSmooth=Float.NaN,
            beatSensitivity=Float.POSITIVE_INFINITY,outputMultiplier=Float.NaN)
        val engine=AudioProviderEngine(invalid)
        val samples=FloatArray(256){if(it%4<2).8f else -.8f}
        fun verify(s:AudioProviderSnapshot){
            assertTrue(s.bars.all{it.isFinite()})
            assertTrue(s.waveform.all{it.isFinite()})
            assertTrue(s.peakBars.all{it.isFinite()})
            assertTrue(listOf(s.beat,s.beatPulse,s.bass,s.mid,s.treble,s.rms,s.peak).all{it.isFinite()})
        }
        repeat(6){verify(engine.process(samples,44100,16f,1,true,false))}
        repeat(6){verify(engine.process(null,44100,16f,1,false,false))}
        engine.updateConfig(invalid.copy(attackMs=Float.NaN,higherHz=Float.NaN))
        verify(engine.process(samples,44100,16f,1,true,false))
    }
    @Test fun smoothingOppositeExtremeValuesStaysFinite(){
        val filter=ReactiveMeasureFilter()
        val cfg=MeasureConfig(measureWhat=MeasureWhat.BEAT,smoothing=1f)
        filter.apply("layer","scale",cfg,EvaluatedPair(Float.MAX_VALUE,-Float.MAX_VALUE),.016f)
        val result=filter.apply("layer","scale",cfg,EvaluatedPair(-Float.MAX_VALUE,Float.MAX_VALUE),.016f)
        assertTrue(result.x.isFinite())
        assertTrue(result.y.isFinite())
        assertTrue(result.x<Float.MAX_VALUE)
        assertTrue(result.y> -Float.MAX_VALUE)
    }
}
