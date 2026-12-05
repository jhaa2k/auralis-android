package com.vexo.studio

import com.vexo.studio.engine.scene.PreparedLayerTracks
import com.vexo.studio.engine.scene.TransformAnimation
import com.vexo.studio.model.Keyframe
import com.vexo.studio.model.KeyframeTrack
import com.vexo.studio.model.InterpolationType
import org.junit.Assert.*
import org.junit.Test

class Phase124AnimationSafetyTest {
    @Test fun invalidTransformValuesCannotPoisonRenderer() {
        assertEquals(.5f,TransformAnimation.safeAlignment(Float.NaN),0f)
        assertEquals(1f,TransformAnimation.safeScale(Float.POSITIVE_INFINITY),0f)
        assertEquals(.5f,TransformAnimation.safePosition(Float.NaN,Float.NaN),0f)
        assertTrue(TransformAnimation.safePosition(Float.MAX_VALUE,Float.MAX_VALUE).isFinite())
        assertEquals(1f,TransformAnimation.safeOpacity(.8f,.5f),0f)
        assertEquals(0f,TransformAnimation.safeOpacity(.2f,-1f),0f)
    }

    @Test fun validMirroringAndOffCanvasMotionRemainAvailable() {
        assertEquals(-1.5f,TransformAnimation.safeScale(-1f,-.5f),0f)
        assertEquals(1.5f,TransformAnimation.safePosition(1f,.5f),0f)
        assertEquals(720f,TransformAnimation.safeRotation(360f,360f),0f)
    }

    @Test fun emptyOrInvalidTrackDoesNotOverrideBaseProperty() {
        val tracks=PreparedLayerTracks.create(listOf(
            KeyframeTrack("layer","property.bars.width",listOf(Keyframe(0,Float.NaN,InterpolationType.LINEAR)))
        ))
        assertFalse(tracks.hasProperties)
        assertFalse(tracks.contains("property.bars.width"))
        assertEquals(.8f,tracks.evaluate("property.bars.width",0,.8f),0f)
    }

    @Test fun validDuplicateTrackSurvivesEmptyFirstTrack() {
        val tracks=PreparedLayerTracks.create(listOf(
            KeyframeTrack("layer","transform.posX",emptyList()),
            KeyframeTrack("layer","transform.posX",listOf(Keyframe(0,.2f,InterpolationType.LINEAR),Keyframe(1000,.8f,InterpolationType.LINEAR)))
        ))
        assertEquals(.5f,tracks.evaluate("transform.posX",500,0f),.0001f)
    }
}
