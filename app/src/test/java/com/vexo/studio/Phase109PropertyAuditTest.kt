package com.vexo.studio
import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test
class Phase109PropertyAuditTest{
    @Test fun newTracksInterpolateAndPreserveOtherProperties(){
        val cases=listOf(
            LayerNode(LayerType.BARS,LayerCommon(),LayerConfig.Bars()) to listOf("bars.reactiveHeight","bars.amplitude","bars.spacing","bars.tension","bars.ribbon","bars.waveGap","bars.dashCoverage","bars.reactiveStroke","bars.reactiveColor"),
            LayerNode(LayerType.PARTICLES,LayerCommon(),LayerConfig.Particles()) to listOf("particles.emitterX","particles.emitterY","particles.emitterWidth","particles.emitterHeight","particles.speed","particles.gravityX","particles.gravityY","particles.drag","particles.turbulence","particles.centerForce","particles.reactiveEmission","particles.spin","particles.aspect","particles.lifetimeVariation","particles.restitution","particles.vortexX","particles.vortexY","particles.vortexStrength")
        )
        for((layer,keys) in cases)for(key in keys){
            assertTrue(key,key in LayerPropertyAnimation.keys(layer))
            val low=LayerPropertyAnimation.clamp(key,-10000f)
            val high=LayerPropertyAnimation.clamp(key,10000f)
            assertTrue(key,low<high)
            val track=KeyframeTrack(layer.common.id,LayerPropertyAnimation.trackKey(key),listOf(Keyframe(0,low),Keyframe(1000,high)))
            val result=layer.copy(config=LayerPropertyAnimation.evaluate(layer,listOf(track),500))
            assertEquals(key,(low+high)*.5f,LayerPropertyAnimation.value(result,key),.001f)
            assertEquals(layer.config,LayerPropertyAnimation.evaluate(layer,emptyList(),500))
        }
    }
    @Test fun rangesMatchRegisteredSliders(){
        assertEquals(-10f,LayerPropertyAnimation.clamp("bars.height",-100f),0f)
        assertEquals(10f,LayerPropertyAnimation.clamp("bars.height",100f),0f)
        assertEquals(.5f,LayerPropertyAnimation.clamp("blur.multiplier",0f),0f)
        assertEquals(10f,LayerPropertyAnimation.clamp("rgb.multiplier",100f),0f)
    }
    @Test fun animatedTensionEnablesCurveSubdivision(){
        val layer=LayerNode(LayerType.BARS,LayerCommon(),LayerConfig.Bars(curveSubdivisions=1))
        val t=KeyframeTrack(layer.common.id,LayerPropertyAnimation.trackKey("bars.tension"),listOf(Keyframe(0,.8f)))
        val c=LayerPropertyAnimation.evaluate(layer,listOf(t),0) as LayerConfig.Bars
        assertEquals(.8f,c.waveCurveTension,0f)
        assertTrue(c.curveSubdivisions>=2)
    }
}
