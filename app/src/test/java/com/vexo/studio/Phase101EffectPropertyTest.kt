package com.vexo.studio
import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test
class Phase101EffectPropertyTest{
    @Test fun allNewPropertiesReadWriteInterpolateAndClamp(){
        val cases=listOf(
            LayerNode(LayerType.BLUR_EFFECT,LayerCommon(),LayerConfig.BlurEffect()) to listOf("blur.angle","blur.cross","blur.centerX","blur.centerY","blur.knee","blur.maskStrength","blur.maskContrast"),
            LayerNode(LayerType.MOTION_BLUR_EFFECT,LayerCommon(),LayerConfig.MotionBlurEffect()) to listOf("motion.spin","motion.zoom","motion.shutter","motion.pivotX","motion.pivotY"),
            LayerNode(LayerType.RGB_SPLIT_EFFECT,LayerCommon(),LayerConfig.RgbSplitEffect()) to listOf("rgb.centerX","rgb.centerY","rgb.red","rgb.green","rgb.blue"),
            LayerNode(LayerType.MIRROR_EFFECT,LayerCommon(),LayerConfig.MirrorEffect()) to listOf("mirror.repeat")
        )
        for((layer,keys) in cases)for(key in keys){
            assertTrue(key,key in LayerPropertyAnimation.keys(layer))
            val low=LayerPropertyAnimation.clamp(key,-10000f)
            val high=LayerPropertyAnimation.clamp(key,10000f)
            assertTrue(key,low<high)
            val a=KeyframeTrack(layer.common.id,LayerPropertyAnimation.trackKey(key),listOf(Keyframe(0,low),Keyframe(1000,high)))
            val result=layer.copy(config=LayerPropertyAnimation.evaluate(layer,listOf(a),500))
            val expected=if(key=="mirror.repeat")7f else (low+high)*.5f
            assertEquals(key,expected,LayerPropertyAnimation.value(result,key),.001f)
            assertEquals(layer.config,LayerPropertyAnimation.evaluate(layer,emptyList(),500))
        }
    }
    @Test fun fontAndGlowLimitsMatchEditor(){
        assertEquals(10f,LayerPropertyAnimation.clamp("text.size",0f),0f)
        assertEquals(120f,LayerPropertyAnimation.clamp("text.size",200f),0f)
        assertEquals(4f,LayerPropertyAnimation.clamp("blur.glow1",4f),0f)
    }
}
