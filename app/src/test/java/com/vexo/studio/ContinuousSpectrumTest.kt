package com.vexo.studio

import com.vexo.studio.data.NativeVexCodec
import com.vexo.studio.engine.audio.AudioProviderEngine
import com.vexo.studio.engine.audio.AudioResponseStyle
import com.vexo.studio.engine.audio.ContinuousSpectrum
import com.vexo.studio.model.*
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt
import org.junit.Assert.*
import org.junit.Test

class ContinuousSpectrumTest {
    @Test fun integratesFractionalBandsInsteadOfRepeatingIntegerBins(){
        val bins=floatArrayOf(0f,1f,2f,3f,4f)
        assertEquals(sqrt(7f/3f),ContinuousSpectrum.band(bins,1f,2f,true),.0001f)
        assertEquals(1.825f,ContinuousSpectrum.band(bins,1f,2f,false),.0001f)
        assertTrue(ContinuousSpectrum.band(bins,1.6f,1.9f,false)>
            ContinuousSpectrum.band(bins,1.1f,1.4f,false))
        assertEquals(2.5f,ContinuousSpectrum.band(bins,2.5f,2.5f,false),.0001f)
    }

    @Test fun oddMirrorAndRepeatRemainSymmetricAndBounded(){
        for(active in 1..67)for(repeat in 1..6){
            val unique=(active/(repeat*2)).coerceAtLeast(1)
            for(i in 0 until active){
                val index=ContinuousSpectrum.sourceIndex(i,active,unique,repeat,true)
                assertTrue(index in 0 until unique)
                assertEquals(index,ContinuousSpectrum.sourceIndex(active-1-i,active,unique,repeat,true))
            }
        }
    }

    @Test fun invalidMagnitudesAreSafe(){
        val bins=floatArrayOf(0f,Float.NaN,Float.POSITIVE_INFINITY,-1f)
        assertEquals(0f,ContinuousSpectrum.band(bins,1f,3f,true),0f)
        assertEquals(0f,ContinuousSpectrum.band(bins,Float.NaN,2f,false),0f)
    }

    @Test fun liveProfileKeepsProviderRoutingAndSurvivesNativeRoundTrip(){
        val old=AudioProviderConfig(index=7,tag="Bass",channelMode=ChannelMode.LEFT,
            lowerHz=25f,higherHz=220f,sampleOutCount=77,outputMultiplier=3f)
        val live=AudioResponseStyle.LIVE.apply(old)
        assertEquals(old.id,live.id)
        assertEquals(old.index,live.index)
        assertEquals(old.channelMode,live.channelMode)
        assertEquals(old.tag,live.tag)
        assertEquals(old.lowerHz,live.lowerHz,0f)
        assertEquals(old.higherHz,live.higherHz,0f)
        assertEquals(old.sampleOutCount,live.sampleOutCount)
        assertEquals(old.outputMultiplier,live.outputMultiplier,0f)
        assertTrue(live.continuousSpectrum)
        assertFalse(old.continuousSpectrum)
        val p=VexoProject(audioProviders=listOf(live))
        assertEquals(p,NativeVexCodec.decode(NativeVexCodec.encode(p)))
    }

    @Test fun liveEngineKeepsEdgeGapsSilentAndMirrorsActualPcm(){
        val cfg=AudioResponseStyle.LIVE.apply(AudioProviderConfig(sampleOutCount=21,
            mirrorSamples=true,repeatSamples=2,startAndEndGap=2,filterRadius=2))
        val engine=AudioProviderEngine(cfg)
        val pcm=FloatArray(4096){(.5*sin(2.0*PI*440*it/44100)).toFloat()}
        val output=engine.process(pcm,44100,16f,1,true,false).bars
        assertTrue(output.any{it>0f})
        assertEquals(0f,output.first(),0f)
        assertEquals(0f,output[1],0f)
        for(i in output.indices)assertEquals(output[i],output[output.lastIndex-i],.0001f)
    }
}
