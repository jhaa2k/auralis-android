package com.vexo.studio.engine.scene

import com.vexo.studio.model.*
import kotlin.math.roundToLong
import kotlin.math.roundToInt

/** Native property tracks are additive to existing transform tracks, not a new format. */
object LayerPropertyAnimation{
    private val labels=linkedMapOf(
        "bars.height" to "Bar height", "bars.width" to "Bar width", "bars.radius" to "Circle radius",
        "bars.angle" to "Path angle", "bars.stroke" to "Bar stroke", "bars.fill" to "Bar fill opacity",
        "bars.gradient" to "Gradient offset", "bars.waveWidth" to "Wave line width", "bars.baseline" to "Baseline offset",
        "shape.radius" to "Shape radius", "shape.stroke" to "Shape stroke", "shape.corner" to "Corner radius",
        "blur.radius" to "Blur radius", "blur.multiplier" to "Blur multiplier",
        "blur.radial" to "Radial strength", "blur.intensity" to "Bloom intensity", "blur.threshold" to "Bloom threshold",
        "blur.glow1" to "Glow scale 1", "blur.glow2" to "Glow scale 2", "blur.glow3" to "Glow scale 3",
        "motion.amount" to "Motion blur amount", "motion.trail" to "Trail persistence",
        "motion.x" to "Manual motion X", "motion.y" to "Manual motion Y",
        "image.saturation" to "Saturation",
        "image.brightness" to "Brightness",
        "image.contrast" to "Contrast",
        "image.temperature" to "Temperature",
        "image.hue" to "Hue",
        "image.gradientMix" to "Gradient mix",
        "image.distortion" to "Distortion amount",
        "image.aperture" to "Aperture size",
        "image.apertureX" to "Aperture center X",
        "image.apertureY" to "Aperture center Y",
        "image.vignette" to "Vignette",
        "image.blur" to "Image blur radius",
        "text.size" to "Font size",
        "text.amount" to "Text motion amount",
        "text.spacing" to "Letter spacing",
        "rgb.mix" to "Aberration mix",
        "rgb.x" to "Split X",
        "rgb.y" to "Split Y",
        "rgb.multiplier" to "Split multiplier",
        "bars.dashPhase" to "Wave dash phase",
        "bars.dashSpeed" to "Wave dash speed",
        "bars.gradientSpeed" to "Gradient speed",
        "bars.tipWidth" to "Bar tip width",
        "shape.aspect" to "Shape aspect",
        "shape.inner" to "Inner radius",
        "shape.sweep" to "Arc sweep",
        "shape.fill" to "Shape fill opacity",
        "shape.angle" to "Shape gradient angle",
        "shape.dash" to "Border dash coverage",
        "shape.dashPhase" to "Border dash phase",
        "image.apertureAspect" to "Aperture aspect",
        "image.apertureRotation" to "Aperture rotation",
        "image.apertureFeather" to "Aperture feather",
        "text.fill" to "Text fill opacity",
        "text.stroke" to "Text stroke width",
        "text.shadow" to "Text shadow radius",
        "text.shadowX" to "Text shadow X",
        "text.shadowY" to "Text shadow Y",
        "text.gradientAngle" to "Text gradient angle",
        "particles.angle" to "Emitter rotation",
        "particles.reactiveSize" to "Particle reactive size",
        "particles.reactiveOpacity" to "Particle reactive opacity",
        "blur.angle" to "Blur direction",
        "blur.cross" to "Cross axis spread",
        "blur.centerX" to "Radial center X",
        "blur.centerY" to "Radial center Y",
        "blur.knee" to "Bloom soft knee",
        "blur.maskStrength" to "Mask strength",
        "blur.maskContrast" to "Mask contrast",
        "motion.spin" to "Manual spin",
        "motion.zoom" to "Manual zoom trail",
        "motion.shutter" to "Shutter angle",
        "motion.pivotX" to "Motion pivot X",
        "motion.pivotY" to "Motion pivot Y",
        "rgb.centerX" to "Aberration center X",
        "rgb.centerY" to "Aberration center Y",
        "rgb.red" to "Red displacement",
        "rgb.green" to "Green displacement",
        "rgb.blue" to "Blue displacement",
        "mirror.repeat" to "Mirror repeats",
        "bars.reactiveHeight" to "Reactive height",
        "bars.amplitude" to "Amplitude curve",
        "bars.spacing" to "Bar spacing",
        "bars.tension" to "Curve tension",
        "bars.ribbon" to "Ribbon thickness",
        "bars.waveGap" to "Double wave gap",
        "bars.dashCoverage" to "Wave dash coverage",
        "bars.reactiveStroke" to "Reactive stroke",
        "bars.reactiveColor" to "Reactive color mix",
        "particles.emitterX" to "Emitter X",
        "particles.emitterY" to "Emitter Y",
        "particles.emitterWidth" to "Emitter width",
        "particles.emitterHeight" to "Emitter height",
        "particles.speed" to "Particle speed",
        "particles.gravityX" to "Gravity X",
        "particles.gravityY" to "Gravity Y",
        "particles.drag" to "Drag",
        "particles.turbulence" to "Turbulence",
        "particles.centerForce" to "Attract / repel",
        "particles.reactiveEmission" to "Reactive emission",
        "particles.spin" to "Particle spin",
        "particles.aspect" to "Particle aspect",
        "particles.lifetimeVariation" to "Lifetime variation",
        "particles.restitution" to "Boundary restitution",
        "particles.vortexX" to "Vortex center X",
        "particles.vortexY" to "Vortex center Y",
        "particles.vortexStrength" to "Vortex strength"
    )
    fun keys(layer:LayerNode):List<String> = TransformAnimation.keys.filter{it!="scaleY"||!layer.common.scaleIsUniform} + when(layer.config){
        is LayerConfig.Bars->labels.keys.filter{it.startsWith("bars.")}
        is LayerConfig.Shape->labels.keys.filter{it.startsWith("shape.")}
        is LayerConfig.BlurEffect->labels.keys.filter{it.startsWith("blur.")}
        is LayerConfig.MotionBlurEffect->labels.keys.filter{it.startsWith("motion.")}
        is LayerConfig.Image->labels.keys.filter{it.startsWith("image.")}
        is LayerConfig.Text->labels.keys.filter{it.startsWith("text.")}
        is LayerConfig.RgbSplitEffect->labels.keys.filter{it.startsWith("rgb.")}
        is LayerConfig.Particles->labels.keys.filter{it.startsWith("particles.")}
        is LayerConfig.MirrorEffect->labels.keys.filter{it.startsWith("mirror.")}
        else->emptyList()
    }
    fun label(key:String)=labels[key]?:when(key){
        "posX"->"Position X";"posY"->"Position Y";"scaleX"->"Scale X";"scaleY"->"Scale Y"
        "rotationDeg"->"Rotation";"opacity"->"Opacity";else->key
    }
    fun trackKey(key:String)=if(key in TransformAnimation.keys)"transform."+key else "property."+key
    fun clamp(key:String,v:Float):Float{
        val safe=v.takeIf{it.isFinite()}?:0f
        val range=when(key){
            "posX","posY"->-1f..2f
            "scaleX","scaleY"->-2f..4f
            "rotationDeg"->-360f..360f
            "bars.height"->-10f..10f
            "bars.width"->.05f..1.5f
            "bars.radius"->.01f.. .8f
            "bars.angle"->-360f..360f
            "bars.stroke"->0f..24f
            "bars.fill","bars.gradient","opacity"->0f..1f
            "bars.waveWidth"->.25f..24f
            "bars.baseline"->-1f..1f
            "shape.radius"->.005f.. .8f
            "shape.stroke"->0f..32f
            "shape.corner"->0f.. .5f
            "blur.radius"->0f..24f
            "blur.multiplier"->.5f..8f
            "blur.radial","blur.threshold"->0f..1f
            "blur.intensity"->0f..4f
            "blur.glow1","blur.glow2","blur.glow3"->0f..4f
            "motion.amount"->0f..3f
            "motion.trail"->0f.. .95f
            "motion.x","motion.y"->-.25f.. .25f
            "image.saturation"->0f..2f
            "image.brightness"->-1f..1f
            "image.contrast"->0f..3f
            "image.temperature"->-1f..1f
            "image.hue"->-360f..360f
            "image.gradientMix"->0f..1f
            "image.distortion"->0f..1f
            "image.aperture"->.01f..2f
            "image.apertureX"->0f..1f
            "image.apertureY"->0f..1f
            "image.vignette"->0f..1f
            "image.blur"->0f..64f
            "text.size"->10f..120f
            "text.amount"->0f..1f
            "text.spacing"->0f.. .5f
            "rgb.mix"->0f..1f
            "rgb.x"->-.1f.. .1f
            "rgb.y"->-.1f.. .1f
            "rgb.multiplier"->0f..10f
            "bars.dashPhase"->0f..1f
            "bars.dashSpeed"->-4f..4f
            "bars.gradientSpeed"->-2f..2f
            "bars.tipWidth"->.05f..2f
            "shape.aspect"->.1f..4f
            "shape.inner"->.05f.. .95f
            "shape.sweep"->5f..359f
            "shape.fill"->0f..1f
            "shape.angle"->-180f..180f
            "shape.dash"->.05f..1f
            "shape.dashPhase"->0f..1f
            "image.apertureAspect"->.1f..4f
            "image.apertureRotation"->-180f..180f
            "image.apertureFeather"->.001f.. .5f
            "text.fill"->0f..1f
            "text.stroke"->0f..12f
            "text.shadow"->0f..24f
            "text.shadowX"->-48f..48f
            "text.shadowY"->-48f..48f
            "text.gradientAngle"->-180f..180f
            "particles.angle"->-180f..180f
            "particles.reactiveSize"->-1f..3f
            "particles.reactiveOpacity"->-1f..1f
            "blur.angle"->-180f..180f
            "blur.cross"->0f..2f
            "blur.centerX"->0f..1f
            "blur.centerY"->0f..1f
            "blur.knee"->0f.. .5f
            "blur.maskStrength"->0f..1f
            "blur.maskContrast"->.25f..8f
            "motion.spin"->-90f..90f
            "motion.zoom"->-.5f.. .5f
            "motion.shutter"->0f..360f
            "motion.pivotX"->0f..1f
            "motion.pivotY"->0f..1f
            "rgb.centerX"->0f..1f
            "rgb.centerY"->0f..1f
            "rgb.red"->-2f..2f
            "rgb.green"->-2f..2f
            "rgb.blue"->-2f..2f
            "mirror.repeat"->1f..12f
            "bars.reactiveHeight"->-1f..3f
            "bars.amplitude"->.25f..3f
            "bars.spacing"->0f.. .95f
            "bars.tension"->0f..1f
            "bars.ribbon"->.1f..5f
            "bars.waveGap"->.25f..12f
            "bars.dashCoverage"->.05f..1f
            "bars.reactiveStroke"->0f..16f
            "bars.reactiveColor"->0f..1f
            "particles.emitterX"->0f..1f
            "particles.emitterY"->0f..1f
            "particles.emitterWidth"->0f..2f
            "particles.emitterHeight"->0f..2f
            "particles.speed"->-300f..300f
            "particles.gravityX"->-300f..300f
            "particles.gravityY"->-300f..300f
            "particles.drag"->0f..10f
            "particles.turbulence"->0f..3f
            "particles.centerForce"->-3f..3f
            "particles.reactiveEmission"->0f..5f
            "particles.spin"->-720f..720f
            "particles.aspect"->.1f..10f
            "particles.lifetimeVariation"->0f..1f
            "particles.restitution"->0f..1f
            "particles.vortexX"->0f..1f
            "particles.vortexY"->0f..1f
            "particles.vortexStrength"->-3f..3f
            else->return safe
        }
        return safe.coerceIn(range.start,range.endInclusive)
    }
    fun value(layer:LayerNode,key:String):Float{
        if(key in TransformAnimation.keys)return TransformAnimation.value(layer.common,key)
        return when(val c=layer.config){
            is LayerConfig.Bars->when(key){
                "bars.height"->c.heightScale;"bars.width"->c.barWidth;"bars.radius"->c.circleRadius;"bars.angle"->c.pathAngleDeg
                "bars.stroke"->c.barStrokeWidth;"bars.fill"->c.barFillOpacity;"bars.gradient"->c.colorBlendOffset
                "bars.waveWidth"->c.creativeStrokeWidth;"bars.baseline"->c.baselineOffset;"bars.dashPhase"->c.waveDashPhase;"bars.dashSpeed"->c.waveDashSpeed;"bars.gradientSpeed"->c.gradientSpeed;"bars.tipWidth"->c.barTipWidth;"bars.reactiveHeight"->c.reactiveHeight;"bars.amplitude"->c.amplitudeCurve;"bars.spacing"->c.barSpacing;"bars.tension"->c.waveCurveTension;"bars.ribbon"->c.waveRibbonWidth;"bars.waveGap"->c.waveLineGap;"bars.dashCoverage"->c.waveDashRatio;"bars.reactiveStroke"->c.reactiveStroke;"bars.reactiveColor"->c.reactiveColorMix;else->0f
            }
            is LayerConfig.Shape->when(key){"shape.radius"->c.radius;"shape.stroke"->c.strokeWidth;"shape.corner"->c.cornerRadius;"shape.aspect"->c.aspect;"shape.inner"->c.innerRadius;"shape.sweep"->c.arcSweep;"shape.fill"->c.fillOpacity;"shape.angle"->c.gradientAngle;"shape.dash"->c.borderDashCoverage;"shape.dashPhase"->c.borderDashPhase;else->0f}
            is LayerConfig.BlurEffect->when(key){"blur.radius"->c.blurRadius;"blur.multiplier"->c.blurMultiplier;"blur.radial"->c.radialStrength;"blur.intensity"->c.bloomIntensity;"blur.threshold"->c.bloomThreshold;"blur.glow1"->c.layer1Scale;"blur.glow2"->c.layer2Scale;"blur.glow3"->c.layer3Scale;"blur.angle"->c.blurAngleDeg;"blur.cross"->c.blurCrossAxis;"blur.centerX"->c.radialCenterX;"blur.centerY"->c.radialCenterY;"blur.knee"->c.bloomKnee;"blur.maskStrength"->c.maskStrength;"blur.maskContrast"->c.maskContrast;else->0f}
            is LayerConfig.MotionBlurEffect->when(key){"motion.amount"->c.blurAmountMultiplier;"motion.trail"->c.trailPersistence;"motion.x"->c.manualMotionX;"motion.y"->c.manualMotionY;"motion.spin"->c.manualRotationDeg;"motion.zoom"->c.manualZoom;"motion.shutter"->c.shutterAngle;"motion.pivotX"->c.motionPivotX;"motion.pivotY"->c.motionPivotY;else->0f}
            is LayerConfig.Image->when(key){"image.saturation"->c.saturation;"image.brightness"->c.creative.brightness;"image.contrast"->c.creative.contrast;"image.temperature"->c.creative.temperature;"image.hue"->c.creative.hue;"image.gradientMix"->c.creative.gradientMix;"image.distortion"->c.creative.amount;"image.aperture"->c.creative.apertureSize;"image.apertureX"->c.creative.apertureX;"image.apertureY"->c.creative.apertureY;"image.vignette"->c.creative.vignette;"image.blur"->c.blurRadius.toFloat();"image.apertureAspect"->c.creative.apertureAspect;"image.apertureRotation"->c.creative.apertureRotation;"image.apertureFeather"->c.creative.apertureFeather;else->0f}
            is LayerConfig.Text->when(key){"text.size"->c.fontSize.toFloat();"text.amount"->c.animationAmount;"text.spacing"->c.letterSpacing;"text.fill"->c.fillOpacity;"text.stroke"->c.strokeWidth;"text.shadow"->c.shadowRadius;"text.shadowX"->c.shadowOffsetX;"text.shadowY"->c.shadowOffsetY;"text.gradientAngle"->c.gradientAngle;else->0f}
            is LayerConfig.Particles->when(key){"particles.angle"->c.emitterAngle;"particles.reactiveSize"->c.reactiveSize;"particles.reactiveOpacity"->c.reactiveOpacity;"particles.emitterX"->c.emitterX;"particles.emitterY"->c.emitterY;"particles.emitterWidth"->c.emitterWidth;"particles.emitterHeight"->c.emitterHeight;"particles.speed"->c.speed;"particles.gravityX"->c.gravityX;"particles.gravityY"->c.gravityY;"particles.drag"->c.drag;"particles.turbulence"->c.turbulence;"particles.centerForce"->c.centerForce;"particles.reactiveEmission"->c.reactiveEmission;"particles.spin"->c.spinDegreesPerSecond;"particles.aspect"->c.sizeAspectRatio;"particles.lifetimeVariation"->c.lifetimeVariation;"particles.restitution"->c.boundaryRestitution;"particles.vortexX"->c.vortexCenterX;"particles.vortexY"->c.vortexCenterY;"particles.vortexStrength"->c.vortexStrength;else->0f}
            is LayerConfig.RgbSplitEffect->when(key){"rgb.mix"->c.aberrationMix;"rgb.x"->c.splitAmountX;"rgb.y"->c.splitAmountY;"rgb.multiplier"->c.splitMultiplier;"rgb.centerX"->c.aberrationCenterX;"rgb.centerY"->c.aberrationCenterY;"rgb.red"->c.redDisplacement;"rgb.green"->c.greenDisplacement;"rgb.blue"->c.blueDisplacement;else->0f}
            is LayerConfig.MirrorEffect->when(key){"mirror.repeat"->c.repeatCount.toFloat();else->0f}
            else->0f
        }
    }
    fun evaluate(layer:LayerNode,tracks:List<KeyframeTrack>,timeMs:Long):LayerConfig{
        return evaluate(layer,PreparedLayerTracks.create(tracks.filter{it.targetLayerId==layer.common.id}),timeMs)
    }
    fun evaluate(layer:LayerNode,tracks:PreparedLayerTracks,timeMs:Long):LayerConfig{
        if(!tracks.hasProperties)return layer.config
        fun at(key:String,base:Float):Float{
            val t=trackKey(key)
            if(!tracks.contains(t))return base
            return tracks.evaluate(t,timeMs,base).takeIf{it.isFinite()}?.let{clamp(key,it)}?:base
        }
        return when(val c=layer.config){
            is LayerConfig.Bars->c.copy(heightScale=at("bars.height",c.heightScale),barWidth=at("bars.width",c.barWidth),circleRadius=at("bars.radius",c.circleRadius),
                pathAngleDeg=at("bars.angle",c.pathAngleDeg),barStrokeWidth=at("bars.stroke",c.barStrokeWidth),barFillOpacity=at("bars.fill",c.barFillOpacity),
                colorBlendOffset=at("bars.gradient",c.colorBlendOffset),creativeStrokeWidth=at("bars.waveWidth",c.creativeStrokeWidth),baselineOffset=at("bars.baseline",c.baselineOffset),waveDashPhase=at("bars.dashPhase",c.waveDashPhase),waveDashSpeed=at("bars.dashSpeed",c.waveDashSpeed),gradientSpeed=at("bars.gradientSpeed",c.gradientSpeed),barTipWidth=at("bars.tipWidth",c.barTipWidth),
                reactiveHeight=at("bars.reactiveHeight",c.reactiveHeight),amplitudeCurve=at("bars.amplitude",c.amplitudeCurve),barSpacing=at("bars.spacing",c.barSpacing),waveCurveTension=at("bars.tension",c.waveCurveTension),waveRibbonWidth=at("bars.ribbon",c.waveRibbonWidth),waveLineGap=at("bars.waveGap",c.waveLineGap),waveDashRatio=at("bars.dashCoverage",c.waveDashRatio),reactiveStroke=at("bars.reactiveStroke",c.reactiveStroke),reactiveColorMix=at("bars.reactiveColor",c.reactiveColorMix),curveSubdivisions=if(tracks.contains(trackKey("bars.tension")))maxOf(2,c.curveSubdivisions)else c.curveSubdivisions)
            is LayerConfig.Shape->c.copy(radius=at("shape.radius",c.radius),strokeWidth=at("shape.stroke",c.strokeWidth),cornerRadius=at("shape.corner",c.cornerRadius),aspect=at("shape.aspect",c.aspect),innerRadius=at("shape.inner",c.innerRadius),arcSweep=at("shape.sweep",c.arcSweep),fillOpacity=at("shape.fill",c.fillOpacity),gradientAngle=at("shape.angle",c.gradientAngle),borderDashCoverage=at("shape.dash",c.borderDashCoverage),borderDashPhase=at("shape.dashPhase",c.borderDashPhase))
            is LayerConfig.BlurEffect->c.copy(blurRadius=at("blur.radius",c.blurRadius),blurMultiplier=at("blur.multiplier",c.blurMultiplier),radialStrength=at("blur.radial",c.radialStrength),bloomIntensity=at("blur.intensity",c.bloomIntensity),bloomThreshold=at("blur.threshold",c.bloomThreshold),layer1Scale=at("blur.glow1",c.layer1Scale),layer2Scale=at("blur.glow2",c.layer2Scale),layer3Scale=at("blur.glow3",c.layer3Scale),blurAngleDeg=at("blur.angle",c.blurAngleDeg),blurCrossAxis=at("blur.cross",c.blurCrossAxis),radialCenterX=at("blur.centerX",c.radialCenterX),radialCenterY=at("blur.centerY",c.radialCenterY),bloomKnee=at("blur.knee",c.bloomKnee),maskStrength=at("blur.maskStrength",c.maskStrength),maskContrast=at("blur.maskContrast",c.maskContrast))
            is LayerConfig.MotionBlurEffect->c.copy(blurAmountMultiplier=at("motion.amount",c.blurAmountMultiplier),trailPersistence=at("motion.trail",c.trailPersistence),manualMotionX=at("motion.x",c.manualMotionX),manualMotionY=at("motion.y",c.manualMotionY),manualRotationDeg=at("motion.spin",c.manualRotationDeg),manualZoom=at("motion.zoom",c.manualZoom),shutterAngle=at("motion.shutter",c.shutterAngle),motionPivotX=at("motion.pivotX",c.motionPivotX),motionPivotY=at("motion.pivotY",c.motionPivotY))
            is LayerConfig.Image->c.copy(saturation=at("image.saturation",c.saturation),blurRadius=at("image.blur",c.blurRadius.toFloat()).roundToInt(),creative=c.creative.copy(brightness=at("image.brightness",c.creative.brightness),contrast=at("image.contrast",c.creative.contrast),temperature=at("image.temperature",c.creative.temperature),hue=at("image.hue",c.creative.hue),gradientMix=at("image.gradientMix",c.creative.gradientMix),amount=at("image.distortion",c.creative.amount),apertureSize=at("image.aperture",c.creative.apertureSize),apertureX=at("image.apertureX",c.creative.apertureX),apertureY=at("image.apertureY",c.creative.apertureY),vignette=at("image.vignette",c.creative.vignette),apertureAspect=at("image.apertureAspect",c.creative.apertureAspect),apertureRotation=at("image.apertureRotation",c.creative.apertureRotation),apertureFeather=at("image.apertureFeather",c.creative.apertureFeather)))
            is LayerConfig.Text->c.copy(fontSize=at("text.size",c.fontSize.toFloat()).roundToInt(),animationAmount=at("text.amount",c.animationAmount),letterSpacing=at("text.spacing",c.letterSpacing),fillOpacity=at("text.fill",c.fillOpacity),strokeWidth=at("text.stroke",c.strokeWidth),shadowRadius=at("text.shadow",c.shadowRadius),shadowOffsetX=at("text.shadowX",c.shadowOffsetX),shadowOffsetY=at("text.shadowY",c.shadowOffsetY),gradientAngle=at("text.gradientAngle",c.gradientAngle))
            is LayerConfig.Particles->c.copy(emitterAngle=at("particles.angle",c.emitterAngle),reactiveSize=at("particles.reactiveSize",c.reactiveSize),reactiveOpacity=at("particles.reactiveOpacity",c.reactiveOpacity),
                emitterX=at("particles.emitterX",c.emitterX),emitterY=at("particles.emitterY",c.emitterY),emitterWidth=at("particles.emitterWidth",c.emitterWidth),emitterHeight=at("particles.emitterHeight",c.emitterHeight),speed=at("particles.speed",c.speed),gravityX=at("particles.gravityX",c.gravityX),gravityY=at("particles.gravityY",c.gravityY),drag=at("particles.drag",c.drag),turbulence=at("particles.turbulence",c.turbulence),centerForce=at("particles.centerForce",c.centerForce),reactiveEmission=at("particles.reactiveEmission",c.reactiveEmission),spinDegreesPerSecond=at("particles.spin",c.spinDegreesPerSecond),sizeAspectRatio=at("particles.aspect",c.sizeAspectRatio),lifetimeVariation=at("particles.lifetimeVariation",c.lifetimeVariation),boundaryRestitution=at("particles.restitution",c.boundaryRestitution),vortexCenterX=at("particles.vortexX",c.vortexCenterX),vortexCenterY=at("particles.vortexY",c.vortexCenterY),vortexStrength=at("particles.vortexStrength",c.vortexStrength))
            is LayerConfig.RgbSplitEffect->c.copy(aberrationMix=at("rgb.mix",c.aberrationMix),splitAmountX=at("rgb.x",c.splitAmountX),splitAmountY=at("rgb.y",c.splitAmountY),splitMultiplier=at("rgb.multiplier",c.splitMultiplier),aberrationCenterX=at("rgb.centerX",c.aberrationCenterX),aberrationCenterY=at("rgb.centerY",c.aberrationCenterY),redDisplacement=at("rgb.red",c.redDisplacement),greenDisplacement=at("rgb.green",c.greenDisplacement),blueDisplacement=at("rgb.blue",c.blueDisplacement))
            is LayerConfig.MirrorEffect->c.copy(repeatCount=at("mirror.repeat",c.repeatCount.toFloat()).roundToInt())
            else->layer.config
        }
    }
    fun snap(timeMs:Long,fps:Int):Long{
        val rate=fps.coerceIn(1,120)
        val frame=(timeMs.coerceIn(0L,86400000L)*rate/1000.0).roundToLong()
        return (frame*1000.0/rate).roundToLong().coerceIn(0L,86400000L)
    }
}
