package com.vexo.studio.engine.scene

import com.vexo.studio.model.*

/** Reset only the selected effect group. Routing, masks and bindings are retained. */
object EffectPropertyTools {
    fun resetGlow(c:LayerConfig.BlurEffect)=c.copy(
        layer1Scale=1f,layer2Scale=0f,layer3Scale=0f,
        layer1AxisRatio=1f,layer2AxisRatio=1f,layer3AxisRatio=1f,
        layer1ColorArgb=-1,layer2ColorArgb=-1,layer3ColorArgb=-1)
    fun resetBlur(c:LayerConfig.BlurEffect)=c.copy(
        blurRadius=2f,blurMultiplier=3.5f,blurQuality=BlurQuality.BALANCED,
        filterMode=BlurFilterMode.GAUSSIAN,blurAngleDeg=0f,blurCrossAxis=1f,
        radialStrength=.12f,radialCenterX=.5f,radialCenterY=.5f,blurEdgeMode=EffectEdgeMode.AUTO)
    fun resetBloom(c:LayerConfig.BlurEffect)=c.copy(bloomThreshold=0f,bloomKnee=.1f,bloomIntensity=1f,bloomExtraction=BloomExtraction.LUMINANCE)
    fun resetMask(c:LayerConfig.BlurEffect)=c.copy(maskMode=MaskMode.TRANSPARENCY,maskStrength=1f,maskContrast=1f,maskOriginalContent=false,maskScreenSpace=false)
    fun resetMotion(c:LayerConfig.MotionBlurEffect)=c.copy(
        blurAmountMultiplier=.85f,motionSource=MotionSource.EFFECT_TRANSFORM,relativeMotionMode=true,
        manualMotionX=.025f,manualMotionY=0f,manualRotationDeg=0f,manualZoom=0f,
        includeRotationAndZoom=false,trailPersistence=.65f,shutterAngle=180f,exposureMode=MotionExposure.TRAILING,sampleQuality=MotionSampleQuality.BALANCED,motionPivotX=.5f,motionPivotY=.5f,edgeMode=EffectEdgeMode.AUTO)
    fun resetRgb(c:LayerConfig.RgbSplitEffect)=c.copy(
        splitAmountX=.015f,splitAmountY=.008f,splitMultiplier=3f,aberrationMode=AberrationMode.LEGACY,
        aberrationMix=1f,aberrationCenterX=.5f,aberrationCenterY=.5f,redDisplacement=1f,greenDisplacement=0f,blueDisplacement=-1f,edgeMode=EffectEdgeMode.AUTO)
    fun resetRgbColors(c:LayerConfig.RgbSplitEffect)=c.copy(
        splitColor0Argb=0xFFFF0000.toInt(),splitColor1Argb=0xFF00FF00.toInt(),splitColor2Argb=0xFF0000FF.toInt())
    fun resetMirror(c:LayerConfig.MirrorEffect)=c.copy(mirrorMode=MirrorMode.HORIZONTAL,repeatCount=1,flipMirror=false)

    fun finite(value:Float,default:Float,min:Float,max:Float)=
        (value.takeIf{it.isFinite()}?:default).coerceIn(min,max)
    /** Convert screen-down movement to the input texture's UV orientation. */
    fun textureStep(x:Float,y:Float,width:Int,height:Int,sourceIsFbo:Boolean):Pair<Float,Float> =
        finite(x,0f,-1f,1f)/width.coerceAtLeast(1) to
            finite(y,0f,-1f,1f)/height.coerceAtLeast(1)*(if(sourceIsFbo)-1f else 1f)

    /** Only fixed sampling changes invalidate the history; animated gain is excluded. */
    fun motionHistorySignature(c:LayerConfig.MotionBlurEffect):List<Any> = listOf(
        c.targetCompositionIndex,c.motionSource,c.relativeMotionMode,c.includeRotationAndZoom,
        c.exposureMode,c.sampleQuality,c.edgeMode,
        finite(c.shutterAngle,180f,0f,360f),
        finite(c.motionPivotX,.5f,0f,1f),finite(c.motionPivotY,.5f,0f,1f)
    ) + if(c.motionSource==MotionSource.MANUAL)listOf(
        finite(c.manualMotionX,0f,-1f,1f),finite(c.manualMotionY,0f,-1f,1f),
        finite(c.manualRotationDeg,0f,-360f,360f),finite(c.manualZoom,0f,-2f,2f)
    )else emptyList()
    /** A collapsed or transparent glow cannot contribute to the framebuffer. */
    fun visibleGlow(scale:Float,ratio:Float,color:Int):Boolean{
        val (x,y)=LegacyGlowMath.axes(scale,ratio)
        return x>0f&&y>0f&&(color ushr 24)>0
    }
}

enum class MotionEffectStyle(val label:String){
    PAN("PAN"),SPIN("SPIN"),ZOOM("ZOOM"),AFTERIMAGE("AFTERIMAGE"),CINEMATIC("CINEMATIC"),WHIP("WHIP"),DREAM_TRAIL("DREAM TRAIL");
    fun apply(c:LayerConfig.MotionBlurEffect):LayerConfig.MotionBlurEffect{
        val base=EffectPropertyTools.resetMotion(c).copy(motionSource=MotionSource.MANUAL)
        return when(this){
            PAN->base.copy(manualMotionX=.045f,trailPersistence=.45f)
            SPIN->base.copy(manualMotionX=0f,manualRotationDeg=18f,trailPersistence=.55f)
            ZOOM->base.copy(manualMotionX=0f,manualZoom=.18f,trailPersistence=.5f)
            AFTERIMAGE->base.copy(motionSource=MotionSource.EFFECT_TRANSFORM,includeRotationAndZoom=true,trailPersistence=.85f)
            CINEMATIC->base.copy(motionSource=MotionSource.EFFECT_TRANSFORM,includeRotationAndZoom=true,exposureMode=MotionExposure.CENTERED,sampleQuality=MotionSampleQuality.HIGH,shutterAngle=180f,trailPersistence=.15f)
            WHIP->base.copy(manualMotionX=.10f,manualRotationDeg=12f,shutterAngle=270f,trailPersistence=.25f,sampleQuality=MotionSampleQuality.HIGH)
            DREAM_TRAIL->base.copy(manualMotionX=.01f,manualZoom=.06f,shutterAngle=360f,trailPersistence=.88f,exposureMode=MotionExposure.LEADING)
        }
    }
}

enum class RgbEffectStyle(val label:String){
    HORIZONTAL("HORIZONTAL"),VERTICAL("VERTICAL"),RADIAL("RADIAL"),PRISM("PRISM"),GLITCH("GLITCH"),LENS("LENS");
    fun apply(c:LayerConfig.RgbSplitEffect):LayerConfig.RgbSplitEffect{
        val base=EffectPropertyTools.resetRgb(c).copy(aberrationMode=AberrationMode.CHANNEL_SPLIT)
        return when(this){
            HORIZONTAL->base.copy(splitAmountX=.025f,splitAmountY=0f)
            VERTICAL->base.copy(splitAmountX=0f,splitAmountY=.025f)
            RADIAL->base.copy(aberrationMode=AberrationMode.RADIAL,splitAmountX=.025f,splitAmountY=.025f)
            PRISM->base.copy(splitAmountX=.025f,splitAmountY=.012f,greenDisplacement=.35f,blueDisplacement=-1.5f)
            GLITCH->base.copy(splitAmountX=.045f,splitAmountY=0f,redDisplacement=1.5f,greenDisplacement=-.3f,edgeMode=EffectEdgeMode.MIRROR)
            LENS->base.copy(aberrationMode=AberrationMode.RADIAL,splitAmountX=.015f,splitAmountY=.015f,edgeMode=EffectEdgeMode.CLAMP,aberrationMix=.65f)
        }
    }
}
