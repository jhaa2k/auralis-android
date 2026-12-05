package com.vexo.studio
import com.vexo.studio.engine.audio.*
import com.vexo.studio.model.*
import com.vexo.studio.data.NativeVexCodec
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.ln

class Phase93AudioResponseTest{
    @Test fun spectralOnsetsRejectSteadyAndRespectCooldown(){
        val c=AudioProviderConfig(onsetMode=AudioOnsetMode.SPECTRAL_FLUX,beatCooldownMs=100)
        val d=SpectralOnsetDetector()
        val quiet=FloatArray(512)
        val pulse=FloatArray(512){if(it in 2..5).6f else 0f}
        assertFalse(d.update(quiet,43f,16f,c))
        assertTrue(d.update(pulse,43f,16f,c))
        assertFalse(d.update(pulse,43f,16f,c))
        assertFalse(d.update(quiet,43f,16f,c))
        assertFalse(d.update(pulse,43f,16f,c))
        repeat(12){d.update(quiet,43f,16f,c)}
        assertTrue(d.update(pulse,43f,16f,c))
        d.reset()
        assertFalse(d.update(pulse,43f,16f,c))
    }
    @Test fun neutralControlsMatchLegacyAndBassBoostIsLocalized(){
        val c=AudioProviderConfig()
        assertEquals(ln(1.0+.4*12).toFloat()*4f,AudioResponseTools.mapAmplitude(.4f,100f,c),.0001f)
        val boost=c.copy(bassBoost=2f)
        assertTrue(AudioResponseTools.mapAmplitude(.4f,100f,boost)>AudioResponseTools.mapAmplitude(.4f,100f,c))
        assertEquals(AudioResponseTools.mapAmplitude(.4f,4000f,c),AudioResponseTools.mapAmplitude(.4f,4000f,boost),0f)
        assertEquals(0f,AudioResponseTools.mapAmplitude(.01f,100f,c.copy(spectrumNoiseFloor=.03f)),0f)
        assertTrue(AudioResponseTools.mapAmplitude(Float.NaN,Float.NaN,c).isFinite())
    }
    @Test fun responseRecipesPreserveProviderRoutingAndSerialize(){
        val c=AudioProviderConfig(index=7,tag="My provider",mirrorSamples=true,repeatSamples=3,fftSize=2048)
        val all=AudioResponseStyle.entries.map{it.apply(c)}
        assertEquals(6,AudioResponseStyle.entries.size)
        assertEquals(AudioResponseStyle.entries.size,all.distinct().size)
        assertTrue(all.all{it.id==c.id&&it.index==7&&it.tag==c.tag&&it.mirrorSamples&&it.repeatSamples==3&&it.fftSize==2048})
        assertTrue(AudioResponseStyle.LIVE.apply(c).continuousSpectrum)
        assertFalse(AudioResponseStyle.BALANCED.apply(c).continuousSpectrum)
        for(profile in all){
            val p=VexoProject(audioProviders=listOf(profile))
            assertEquals(p,NativeVexCodec.decode(NativeVexCodec.encode(p)))
        }
    }
}
