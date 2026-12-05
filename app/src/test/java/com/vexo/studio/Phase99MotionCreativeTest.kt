package com.vexo.studio
import com.vexo.studio.engine.scene.*
import com.vexo.studio.engine.gl.VexoShaders
import com.vexo.studio.data.NativeVexCodec
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test

class Phase99MotionCreativeTest {
    @Test fun shutterScalesExposureWithoutChangingFrameRate(){
        val c=LayerConfig.MotionBlurEffect(motionSource=MotionSource.MANUAL,manualMotionX=.05f,blurAmountMultiplier=1f)
        val p=MotionPose(.5f,.5f,0f,1f,1f)
        assertEquals(.05f,MotionSampling.evaluate(c,p,null).x,.00001f)
        assertEquals(.1f,MotionSampling.evaluate(c.copy(shutterAngle=360f),p,null).x,.00001f)
        assertEquals(0f,MotionSampling.evaluate(c.copy(shutterAngle=0f),p,null).x,.00001f)
    }
    @Test fun newControlsRoundTripAndResetIndependently(){
        val m=LayerConfig.MotionBlurEffect(targetCompositionIndex=3,shutterAngle=270f,exposureMode=MotionExposure.CENTERED,sampleQuality=MotionSampleQuality.HIGH,motionPivotX=.2f,edgeMode=EffectEdgeMode.MIRROR)
        val r=LayerConfig.RgbSplitEffect(targetCompositionIndex=2,redDisplacement=1.5f,greenDisplacement=.5f,edgeMode=EffectEdgeMode.CLAMP)
        val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(LayerNode(LayerType.MOTION_BLUR_EFFECT,LayerCommon(),m),LayerNode(LayerType.RGB_SPLIT_EFFECT,LayerCommon(),r)))))
        assertEquals(p,NativeVexCodec.decode(NativeVexCodec.encode(p)))
        assertEquals(3,EffectPropertyTools.resetMotion(m).targetCompositionIndex)
        assertEquals(180f,EffectPropertyTools.resetMotion(m).shutterAngle,.0001f)
        assertEquals(2,EffectPropertyTools.resetRgb(r).targetCompositionIndex)
        assertEquals(0f,EffectPropertyTools.resetRgb(r).greenDisplacement,.0001f)
    }
    @Test fun shaderContractsAndSampleBounds(){
        assertEquals(listOf(7,13,25),MotionSampleQuality.entries.map{it.samples})
        assertTrue(VexoShaders.MOTION_FRAGMENT.contains("uMotionPivot"))
        assertTrue(VexoShaders.MOTION_FRAGMENT.contains("i>=uSampleCount"))
        assertTrue(VexoShaders.RGB_SPLIT_FRAGMENT.contains("mix(original,"))
        assertTrue(VexoShaders.RGB_SPLIT_FRAGMENT.contains("uChannelDisplacement"))
    }
}
