package com.vexo.studio

import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test

class Phase84EffectPropertyTest {
    @Test fun blurStylesDoNotInheritPreviousGlowOrRadius(){
        val a=LayerConfig.BlurEffect(sourceCompositionIndex=7,maskImage="composition:4")
        val b=a.copy(layer1AxisRatio=.2f,layer2AxisRatio=1.8f,layer3AxisRatio=.5f,layer2ColorArgb=0,layer3ColorArgb=0,blurRadius=23f,blurMultiplier=7f)
        for(style in BlurStyle.entries)assertEquals(style.name,style.apply(a),style.apply(b))
    }
    @Test fun resetGroupsRetainRoutingAndAudioBindings(){
        val m=MeasureConfig(measureWhat=MeasureWhat.BASS,providerIndex=9,amountA=.7f)
        val b=LayerConfig.BlurEffect(sourceCompositionIndex=8,maskImage="composition:6",measureBlur=m,layer2Scale=2f,bloomIntensity=2f)
        assertEquals(b.copy(layer2Scale=0f),EffectPropertyTools.resetGlow(b))
        assertEquals(b.copy(bloomIntensity=1f),EffectPropertyTools.resetBloom(b))
        val motion=LayerConfig.MotionBlurEffect(targetCompositionIndex=8,blurAmountMeasure=m,colorArgb=0xFF123456.toInt())
        assertEquals(7,MotionEffectStyle.entries.size)
        assertEquals(MotionEffectStyle.entries.size,MotionEffectStyle.entries.map{it.apply(motion)}.distinct().size)
        assertTrue(MotionEffectStyle.entries.all{it.apply(motion).targetCompositionIndex==8&&it.apply(motion).blurAmountMeasure==m&&it.apply(motion).colorArgb==motion.colorArgb})
        val rgb=LayerConfig.RgbSplitEffect(targetCompositionIndex=8,splitMeasure=m,splitMultiplierMeasure=m)
        assertEquals(6,RgbEffectStyle.entries.size)
        assertEquals(RgbEffectStyle.entries.size,RgbEffectStyle.entries.map{it.apply(rgb)}.distinct().size)
        assertTrue(RgbEffectStyle.entries.all{it.apply(rgb).targetCompositionIndex==8&&it.apply(rgb).splitMeasure==m&&it.apply(rgb).splitMultiplierMeasure==m})
    }
    @Test fun gpuInputGuardAndCollapsedGlow(){
        assertEquals(.5f,EffectPropertyTools.finite(Float.NaN,.5f,0f,1f),0f)
        assertEquals(1f,EffectPropertyTools.finite(3f,.5f,0f,1f),0f)
        assertFalse(EffectPropertyTools.visibleGlow(1f,0f,-1))
        assertFalse(EffectPropertyTools.visibleGlow(1f,1f,0))
        assertTrue(EffectPropertyTools.visibleGlow(1f,1f,-1))
    }
}
