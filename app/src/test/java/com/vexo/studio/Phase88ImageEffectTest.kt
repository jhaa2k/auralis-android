package com.vexo.studio
import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import com.vexo.studio.data.NativeVexCodec
import org.junit.Assert.*
import org.junit.Test
class Phase88ImageEffectTest{
    @Test fun gradeAndMotionRecipesPreserveOtherGroups(){
        val c=CreativeImageConfig(gradient=CreativeGradient.RADIAL,aperture=Aperture.DIAMOND,apertureAspect=2f,audio=MeasureConfig(MeasureWhat.BASS,.4f,.4f,8))
        val grades=ImageGradeStyle.entries.map{it.apply(c)}
        val motions=ImageMotionStyle.entries.map{it.apply(c)}
        assertEquals(5,grades.distinct().size);assertEquals(5,motions.distinct().size)
        assertTrue((grades+motions).all{it.gradient==c.gradient&&it.apertureAspect==2f&&it.aperture==c.aperture&&it.audio==c.audio})
        assertEquals(c,ImageEffectTools.resetGrading(grades.first()))
        assertEquals(c,ImageEffectTools.resetDistortion(motions.first()))
    }
    @Test fun invalidGpuValuesUseSafeDefaults(){
        val c=ImageEffectTools.safe(CreativeImageConfig(brightness=Float.NaN,contrast=Float.POSITIVE_INFINITY,apertureAspect=0f,apertureRotation=Float.NaN,speed=Float.NaN))
        assertEquals(0f,c.brightness,0f);assertEquals(1f,c.contrast,0f)
        assertEquals(.1f,c.apertureAspect,0f);assertEquals(0f,c.apertureRotation,0f);assertEquals(1f,c.speed,0f)
    }
    @Test fun apertureResetAndNativeRoundTrip(){
        val c=CreativeImageConfig(aperture=Aperture.CIRCLE,apertureAspect=2f,apertureRotation=65f,brightness=.25f)
        val reset=ImageEffectTools.resetAperture(c)
        assertEquals(Aperture.NONE,reset.aperture);assertEquals(1f,reset.apertureAspect,0f);assertEquals(.25f,reset.brightness,0f)
        val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(LayerNode(LayerType.IMAGE,LayerCommon(),LayerConfig.Image(creative=c))))))
        assertEquals(p,NativeVexCodec.decode(NativeVexCodec.encode(p)))
    }
}
