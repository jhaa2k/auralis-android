package com.vexo.studio
import com.vexo.studio.engine.scene.*
import com.vexo.studio.engine.gl.VexoShaders
import com.vexo.studio.data.NativeVexCodec
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test

class Phase98EffectMaskTest{
    @Test fun maskModesAndNeutralDefaults(){
        assertEquals(.5f,EffectMaskMath.coverage(.5f,.5f,.5f,.5f,MaskMode.TRANSPARENCY),.0001f)
        assertEquals(0f,EffectMaskMath.coverage(0f,0f,0f,1f,MaskMode.TRANSPARENCY_AND_BLACKS),.0001f)
        assertEquals(1f,EffectMaskMath.coverage(0f,0f,0f,1f,MaskMode.TRANSPARENCY_AND_WHITES),.0001f)
        assertEquals(.75f,EffectMaskMath.coverage(0f,0f,0f,.25f,MaskMode.INVERTED_TRANSPARENCY),.0001f)
        assertEquals(1f,EffectMaskMath.coverage(0f,0f,0f,0f,MaskMode.TRANSPARENCY,0f),.0001f)
        assertEquals(0f,EffectMaskMath.coverage(0f,0f,0f,.25f,MaskMode.TRANSPARENCY,1f,4f),.0001f)
    }
    @Test fun saturatedColorsCanProduceBloom(){
        assertEquals(.0722f,EffectMaskMath.brightness(0f,0f,1f,1f,BloomExtraction.LUMINANCE),.0001f)
        assertEquals(1f,EffectMaskMath.brightness(0f,0f,1f,1f,BloomExtraction.MAX_CHANNEL),.0001f)
        assertTrue(VexoShaders.BLUR_FRAGMENT.contains("uBloomExtraction==1"))
        assertTrue(VexoShaders.IMAGE_FRAGMENT.contains("uMaskControls"))
    }
    @Test fun resetAndSerializationPreserveRouting(){
        val cfg=LayerConfig.BlurEffect(sourceCompositionIndex=3,maskImage="composition:4",maskMode=MaskMode.INVERTED_TRANSPARENCY,maskContrast=3f,bloomExtraction=BloomExtraction.MAX_CHANNEL,maskOriginalContent=true)
        val reset=EffectPropertyTools.resetMask(cfg)
        assertEquals(cfg.maskImage,reset.maskImage);assertEquals(3,reset.sourceCompositionIndex)
        assertEquals(BloomExtraction.MAX_CHANNEL,reset.bloomExtraction)
        assertFalse(reset.maskOriginalContent)
        val layer=LayerNode(LayerType.BLUR_EFFECT,LayerCommon(),cfg)
        val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(layer))))
        assertEquals(p,NativeVexCodec.decode(NativeVexCodec.encode(p)))
    }
}
