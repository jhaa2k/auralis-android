package com.vexo.studio
import com.vexo.studio.engine.scene.*
import com.vexo.studio.engine.audio.AudioProviderSnapshot
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test
class Phase105SpectrumResponseTest{
    @Test fun downsamplingRetainsNarrowPeaks(){
        val input=floatArrayOf(0f,1f,0f,0f,0f,0f,2f,0f)
        assertArrayEquals(floatArrayOf(1f,2f),SpectrumCreativeControls.resampleSpectrum(input,2,SpectrumSampling.PEAK),.0001f)
        assertArrayEquals(floatArrayOf(.5f,1f),SpectrumCreativeControls.resampleSpectrum(input,2,SpectrumSampling.RMS),.0001f)
        assertArrayEquals(floatArrayOf(0f,0f),SpectrumCreativeControls.resampleSpectrum(input,2,SpectrumSampling.LINEAR),.0001f)
        assertEquals(16,SpectrumCreativeControls.resampleSpectrum(input,16,SpectrumSampling.PEAK).size)
    }
    @Test fun reactiveHeightRetainsDirectionAndNeutralDefaults(){
        val a=AudioProviderSnapshot(FloatArray(1),FloatArray(1),1f,.5f,1f,0f,0f,0f,0f)
        val c=LayerConfig.Bars(heightScale=-2f,reactiveHeight=1f,reactiveSource=SpectrumReactiveSource.BEAT)
        assertEquals(-3f,DynamicSpectrum.evaluate(c,a,0).heightScale,.0001f)
        assertEquals(c.heightScale,DynamicSpectrum.evaluate(c,null,0).heightScale,.0001f)
        val neutral=c.copy(reactiveHeight=0f)
        assertEquals(neutral,DynamicSpectrum.evaluate(neutral,a,0))
    }
    @Test fun curveLimitAndIndependentResets(){
        assertEquals(2f,SpectrumCreativeControls.limitCurve(3f,1f,2f,true),0f)
        assertEquals(3f,SpectrumCreativeControls.limitCurve(3f,1f,2f,false),0f)
        val c=LayerConfig.Bars(limitWaveOvershoot=true,reactiveHeight=2f,spectrumSampling=SpectrumSampling.PEAK)
        assertFalse(SpectrumCreativeControls.resetWave(c).limitWaveOvershoot)
        assertEquals(2f,SpectrumCreativeControls.resetWave(c).reactiveHeight,0f)
        assertEquals(SpectrumSampling.LINEAR,SpectrumCreativeControls.resetDynamics(c).spectrumSampling)
    }
}
