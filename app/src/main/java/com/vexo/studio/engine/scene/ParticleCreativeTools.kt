package com.vexo.studio.engine.scene

import com.vexo.studio.model.*
import kotlin.math.PI
import kotlin.math.floor

object ParticleCreativeTools {
    private fun safe(v:Float,min:Float,max:Float)=v.takeIf{it.isFinite()}?.coerceIn(min,max)?:0f
    fun sizeGain(amount:Float,energy:Float)= (1f+safe(amount,-1f,3f)*safe(energy,0f,1f)).coerceIn(0f,4f)
    /** Positive amount fades in with energy; negative amount fades out on beats. */
    fun opacityGain(amount:Float,energy:Float):Float{
        val a=safe(amount,-1f,1f);val e=safe(energy,0f,1f)
        return if(a>=0f)1f-a*(1f-e) else 1f+a*e
    }
    private fun fraction(v:Double)=(v-floor(v)).toFloat()
    fun color(c:LayerConfig.Particles,progress:Float,phase:Float):Int{
        val lifetime=MeasureEvaluator.blendArgb(c.colorFromArgb,c.colorToArgb,progress)
        if(c.colorMode==ParticleColorMode.LIFETIME)return lifetime
        val seed=safe(phase,0f,2f*PI.toFloat())/(2f*PI.toFloat())
        val t=fraction(seed.toDouble()*17.713)
        val rgb=when(c.colorMode){
            ParticleColorMode.RANDOM_GRADIENT->MeasureEvaluator.blendArgb(c.colorFromArgb,c.colorToArgb,t)
            ParticleColorMode.RAINBOW->{
                val h=t*6f;val f=h-floor(h);val q=(255f*f).toInt()
                when(h.toInt().coerceIn(0,5)){
                    0->0xFF0000 or (q shl 8)
                    1->((255-q) shl 16) or 0x00FF00
                    2->0x00FF00 or q
                    3->((255-q) shl 8) or 0x0000FF
                    4->(q shl 16) or 0x0000FF
                    else->0xFF0000 or (255-q)
                }
            }
            ParticleColorMode.LIFETIME->lifetime
        }
        return (lifetime and 0xFF000000.toInt()) or (rgb and 0x00FFFFFF)
    }
    fun resetReactivity(c:LayerConfig.Particles)=c.copy(reactiveSize=0f,reactiveOpacity=0f)
}

enum class ParticleMotionStyle(val label:String){
    FOUNTAIN("FOUNTAIN"), SNOW("SNOW"), FIREWORK("FIREWORK"), ORBIT("ORBIT"), CONFETTI("CONFETTI"), INWARD("INWARD");
    fun apply(c:LayerConfig.Particles):LayerConfig.Particles{
        val b=c.copy(emitter=ParticleEmitter.POINT,emitterX=.5f,emitterY=.5f,emitterWidth=.7f,emitterHeight=.7f,emitterAngle=0f,
            vectorAngleDeg=270f,directionSpread=30f,useRandomVectorInstead=false,vectorRelativeToCenter=false,
            gravityX=0f,gravityY=0f,drag=0f,centerForce=0f,turbulence=0f,forceField=ForceFieldType.NONE,
            boundaryMode=ParticleBoundaryMode.FREE,boundaryRestitution=.8f,vortexCenterX=.5f,vortexCenterY=.5f,vortexStrength=1f,
            speed=100f,speedRandom=30f,sideSineWaveFreq=0f,sideSineWaveMag=0f,sideSineWaveFreqRandom=0f,sideSineWaveMagRandom=0f)
        return when(this){
            FOUNTAIN->b.copy(emitterY=.8f,directionSpread=55f,speed=185f,gravityY=170f)
            SNOW->b.copy(emitter=ParticleEmitter.LINE,emitterY=.04f,emitterWidth=1f,vectorAngleDeg=90f,speed=35f,speedRandom=20f,turbulence=.3f,sideSineWaveFreq=2f,sideSineWaveMag=2f)
            FIREWORK->b.copy(useRandomVectorInstead=true,speed=220f,speedRandom=120f,drag=1.2f,gravityY=25f)
            ORBIT->b.copy(emitter=ParticleEmitter.RING,forceField=ForceFieldType.VORTEX,centerForce=.6f,speed=55f,drag=.3f,directionSpread=360f)
            CONFETTI->b.copy(emitter=ParticleEmitter.LINE,emitterY=.08f,emitterWidth=1f,vectorAngleDeg=90f,directionSpread=100f,gravityY=55f,turbulence=1.5f,speed=85f)
            INWARD->b.copy(emitter=ParticleEmitter.RING,centerForce=2f,speed=0f,speedRandom=0f,drag=.8f)
        }
    }
}
