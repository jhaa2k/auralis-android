package com.vexo.studio.engine.scene

import com.vexo.studio.model.*

/** Render-only guards; imported project values are never overwritten. */
object ImageEffectTools {
    fun safe(c:CreativeImageConfig):CreativeImageConfig{
        fun f(v:Float,d:Float,lo:Float,hi:Float)=(v.takeIf{it.isFinite()}?:d).coerceIn(lo,hi)
        return c.copy(
            gradientAngle=f(c.gradientAngle,0f,-360f,360f),gradientCenterX=f(c.gradientCenterX,.5f,0f,1f),gradientCenterY=f(c.gradientCenterY,.5f,0f,1f),
            gradientScale=f(c.gradientScale,1f,.05f,4f),gradientMix=f(c.gradientMix,1f,0f,1f),
            amount=f(c.amount,.15f,0f,1f),frequency=f(c.frequency,6f,2f,24f),speed=f(c.speed,1f,-4f,4f),
            brightness=f(c.brightness,0f,-1f,1f),contrast=f(c.contrast,1f,0f,3f),temperature=f(c.temperature,0f,-1f,1f),hue=f(c.hue,0f,-180f,180f),
            vignette=f(c.vignette,0f,0f,1f),scanlines=f(c.scanlines,0f,0f,1f),grain=f(c.grain,0f,0f,1f),
            patternDensity=f(c.patternDensity,8f,1f,48f),patternIntensity=f(c.patternIntensity,.5f,0f,1f),patternSpeed=f(c.patternSpeed,.25f,-4f,4f),
            apertureSize=f(c.apertureSize,.75f,.01f,2f),apertureFeather=f(c.apertureFeather,.05f,.001f,.5f),
            apertureX=f(c.apertureX,.5f,0f,1f),apertureY=f(c.apertureY,.5f,0f,1f),
            apertureAspect=f(c.apertureAspect,1f,.1f,4f),apertureRotation=f(c.apertureRotation,0f,-180f,180f))
    }
    fun resetAperture(c:CreativeImageConfig)=c.copy(aperture=Aperture.NONE,apertureSize=.75f,apertureFeather=.05f,apertureX=.5f,apertureY=.5f,apertureInvert=false,apertureAspect=1f,apertureRotation=0f)
    fun resetDistortion(c:CreativeImageConfig)=c.copy(distortion=CreativeDistortion.NONE,amount=.15f,frequency=6f,speed=1f)
    fun resetGrading(c:CreativeImageConfig)=c.copy(brightness=0f,contrast=1f,temperature=0f,hue=0f,vignette=0f,scanlines=0f,grain=0f)
}
enum class ImageGradeStyle(val label:String){
    WARM_FILM("WARM FILM"), COOL_NOIR("COOL NOIR"), SOFT_MATTE("SOFT MATTE"), VIVID("VIVID"), VHS("VHS");
    fun apply(c:CreativeImageConfig):CreativeImageConfig{
        val b=ImageEffectTools.resetGrading(c)
        return when(this){
            WARM_FILM->b.copy(temperature=.65f,contrast=1.12f,grain=.18f,vignette=.3f)
            COOL_NOIR->b.copy(temperature=-.5f,contrast=1.45f,brightness=-.08f,vignette=.5f)
            SOFT_MATTE->b.copy(contrast=.78f,brightness=.06f,grain=.12f)
            VIVID->b.copy(contrast=1.55f,brightness=.04f,temperature=.12f)
            VHS->b.copy(contrast=1.2f,temperature=.2f,scanlines=.45f,grain=.3f,vignette=.25f)
        }
    }
}
enum class ImageMotionStyle(val label:String){
    RIPPLE("RIPPLE"), PRISM("PRISM"), PIXEL("PIXEL"), ZOOM("ZOOM"), REVERSE_WAVE("REVERSE WAVE");
    fun apply(c:CreativeImageConfig):CreativeImageConfig{
        val b=ImageEffectTools.resetDistortion(c)
        return when(this){
            RIPPLE->b.copy(distortion=CreativeDistortion.WAVE,amount=.3f,frequency=4f,speed=.65f)
            PRISM->b.copy(distortion=CreativeDistortion.KALEIDOSCOPE,amount=.85f,frequency=8f,speed=.15f)
            PIXEL->b.copy(distortion=CreativeDistortion.PIXELATE,amount=.6f,frequency=6f,speed=0f)
            ZOOM->b.copy(distortion=CreativeDistortion.ZOOM_PULSE,amount=.3f,frequency=6f,speed=1f)
            REVERSE_WAVE->b.copy(distortion=CreativeDistortion.WAVE,amount=.45f,frequency=9f,speed=-1f)
        }
    }
}
