package com.vexo.studio
import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test
class Phase92KeyframeEditingTest{
    private val frames=listOf(Keyframe(100,0f,InterpolationType.EASE_IN),Keyframe(300,1f))
    @Test fun pastePreservesSpacingAndRejectsCollisions(){
        val result=checkNotNull(KeyframeTrackEdits.paste(frames,frames,500,"opacity"))
        assertEquals(listOf(100L,300L,500L,700L),result.map{it.timeMs})
        assertNull(KeyframeTrackEdits.paste(frames,frames,300,"opacity"))
        assertNull(KeyframeTrackEdits.paste(frames,frames,86400000,"opacity"))
    }
    @Test fun reverseAndRetimePreserveValues(){
        val reverse=KeyframeTrackEdits.reverse(frames)
        assertEquals(listOf(1f,0f),reverse.map{it.value})
        assertEquals(InterpolationType.EASE_OUT,reverse.first().interpolation)
        assertEquals(listOf(100L,200L),checkNotNull(KeyframeTrackEdits.retime(frames,.5f)).map{it.timeMs})
    }
    @Test fun newPropertiesAnimateWithoutMutatingBase(){
        fun animated(l:LayerNode,key:String,a:Float,b:Float):LayerConfig{
            assertTrue(key in LayerPropertyAnimation.keys(l))
            val track=KeyframeTrack(l.common.id,LayerPropertyAnimation.trackKey(key),listOf(Keyframe(0,a),Keyframe(1000,b)))
            return LayerPropertyAnimation.evaluate(l,listOf(track),500)
        }
        val s=LayerNode(LayerType.SHAPE,LayerCommon(),LayerConfig.Shape())
        assertEquals(1.5f,(animated(s,"shape.aspect",1f,2f) as LayerConfig.Shape).aspect,.001f)
        val i=LayerNode(LayerType.IMAGE,LayerCommon(),LayerConfig.Image())
        assertEquals(45f,(animated(i,"image.apertureRotation",0f,90f) as LayerConfig.Image).creative.apertureRotation,.001f)
        val t=LayerNode(LayerType.TEXT,LayerCommon(),LayerConfig.Text())
        assertEquals(.5f,(animated(t,"text.fill",0f,1f) as LayerConfig.Text).fillOpacity,.001f)
        val p=LayerNode(LayerType.PARTICLES,LayerCommon(),LayerConfig.Particles())
        assertEquals(30f,(animated(p,"particles.angle",0f,60f) as LayerConfig.Particles).emitterAngle,.001f)
        val bars=LayerNode(LayerType.BARS,LayerCommon(),LayerConfig.Bars())
        assertEquals(.5f,(animated(bars,"bars.dashPhase",0f,1f) as LayerConfig.Bars).waveDashPhase,.001f)
    }
}
