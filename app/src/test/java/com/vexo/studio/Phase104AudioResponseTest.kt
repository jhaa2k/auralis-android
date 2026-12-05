package com.vexo.studio
import com.vexo.studio.engine.audio.*
import com.vexo.studio.model.*
import com.vexo.studio.data.NativeVexCodec
import org.junit.Assert.*
import org.junit.Test
class Phase104AudioResponseTest{
    @Test fun frequencyGainsAreLocalizedAndNeutral(){
        val c=AudioProviderConfig()
        for(hz in listOf(40f,200f,1000f,4000f,12000f))assertEquals(1f,AudioResponseTools.frequencyGain(hz,c),.0001f)
        val eq=c.copy(bassBoost=2f,midBoost=1.5f,trebleBoost=.5f)
        assertEquals(2f,AudioResponseTools.frequencyGain(50f,eq),.0001f)
        assertEquals(1.5f,AudioResponseTools.frequencyGain(1000f,eq),.0001f)
        assertEquals(.5f,AudioResponseTools.frequencyGain(10000f,eq),.0001f)
    }
    @Test fun bandAttackAndReleaseAreIndependent(){
        val c=AudioProviderConfig(bandAttackMs=5f,bandReleaseMs=200f)
        assertTrue(AudioResponseTools.followBand(0f,1f,16f,c)>.9f)
        assertTrue(AudioResponseTools.followBand(1f,0f,16f,c)>.9f)
        val neutral=AudioProviderConfig()
        assertEquals(.6f,AudioResponseTools.followBand(0f,1f,16.6667f,neutral),.0001f)
    }
    @Test fun settingsRoundTripAndRecipesReset(){
        val c=AudioProviderConfig(index=8,midBoost=2f,trebleBoost=.6f,onsetBaselineMs=700f,onsetThresholdRatio=3f,bandAttackMs=15f,bandReleaseMs=100f)
        val p=VexoProject(audioProviders=listOf(c))
        assertEquals(p,NativeVexCodec.decode(NativeVexCodec.encode(p)))
        val reset=AudioResponseStyle.BALANCED.apply(c)
        assertEquals(8,reset.index)
        assertEquals(1f,reset.midBoost,0f)
        assertEquals(320f,reset.onsetBaselineMs,0f)
    }
}
