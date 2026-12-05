package com.vexo.studio

import com.vexo.studio.engine.scene.EffectPropertyTools
import com.vexo.studio.model.LayerConfig
import com.vexo.studio.model.MotionSource
import org.junit.Assert.*
import org.junit.Test

class Phase123EffectSamplingTest {
    @Test fun diagonalBlurUsesScreenOrientationOnBothTextureTypes() {
        val image = EffectPropertyTools.textureStep(.6f,.8f,200,100,false)
        val fbo = EffectPropertyTools.textureStep(.6f,.8f,200,100,true)
        assertEquals(.003f,image.first,.00001f)
        assertEquals(.008f,image.second,.00001f)
        assertEquals(image.first,fbo.first,0f)
        assertEquals(-image.second,fbo.second,0f)
    }

    @Test fun invalidTextureStepIsFinite() {
        val step = EffectPropertyTools.textureStep(Float.NaN,Float.POSITIVE_INFINITY,0,0,true)
        assertEquals(0f,step.first,0f)
        assertEquals(0f,step.second,0f)
    }

    @Test fun manualMotionEditsResetHistoryButReactiveGainDoesNot() {
        val c = LayerConfig.MotionBlurEffect(motionSource=MotionSource.MANUAL)
        val key = EffectPropertyTools.motionHistorySignature(c)
        assertNotEquals(key,EffectPropertyTools.motionHistorySignature(c.copy(manualMotionX=.15f)))
        assertNotEquals(key,EffectPropertyTools.motionHistorySignature(c.copy(motionPivotY=.2f)))
        assertNotEquals(key,EffectPropertyTools.motionHistorySignature(c.copy(shutterAngle=90f)))
        assertEquals(key,EffectPropertyTools.motionHistorySignature(c.copy(blurAmountMultiplier=.3f)))
    }

    @Test fun inactiveManualControlsDoNotResetTransformMotion() {
        val c = LayerConfig.MotionBlurEffect(motionSource=MotionSource.EFFECT_TRANSFORM)
        assertEquals(EffectPropertyTools.motionHistorySignature(c),
            EffectPropertyTools.motionHistorySignature(c.copy(manualMotionX=.15f)))
    }
}
