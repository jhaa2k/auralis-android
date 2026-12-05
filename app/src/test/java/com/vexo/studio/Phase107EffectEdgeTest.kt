package com.vexo.studio
import com.vexo.studio.data.NativeVexCodec
import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test
class Phase107EffectEdgeTest{
    @Test fun blurEdgeModeRoundTripsAndResetPreservesRouting(){
        val c=LayerConfig.BlurEffect(sourceCompositionIndex=4,maskImage="composition:2",blurEdgeMode=EffectEdgeMode.TRANSPARENT)
        val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(LayerNode(LayerType.BLUR_EFFECT,LayerCommon(),c)))))
        assertEquals(p,NativeVexCodec.decode(NativeVexCodec.encode(p)))
        assertEquals(c.copy(blurEdgeMode=EffectEdgeMode.AUTO),EffectPropertyTools.resetBlur(c))
        assertEquals(EffectEdgeMode.TRANSPARENT,EffectPropertyTools.resetMask(c).blurEdgeMode)
        assertTrue(BlurStyle.entries.all{it.apply(c).blurEdgeMode==EffectEdgeMode.AUTO})
    }
}
