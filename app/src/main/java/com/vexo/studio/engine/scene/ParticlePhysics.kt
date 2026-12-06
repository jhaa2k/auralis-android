package com.vexo.studio.engine.scene
import com.vexo.studio.model.LayerConfig
import kotlin.math.floor
object ParticlePhysics{
    private fun v(x:Float,d:Float,min:Float,max:Float)=x.takeIf{it.isFinite()}?.coerceIn(min,max)?:d
    fun lifetime(base:Float,variation:Float,random:Float):Float{
        val a=v(variation,.3f,0f,1f)
        val r=v(random,.5f,0f,1f)
        return (v(base,6f,.1f,15f)*(1f-a+2f*a*r)).coerceIn(.1f,15f)
    }
    fun wrap(x:Float):Float=if(x.isFinite())(x.toDouble()-floor(x.toDouble())).toFloat()else .5f
    /** Preserve the in-range axis, including the exact upper boundary. */
    fun wrapBoundary(x:Float):Float=if(x in 0f..1f)x else wrap(x)
    fun reflect(x:Float):Float{
        if(!x.isFinite())return .5f
        val q=x.toDouble()-floor(x.toDouble()/2.0)*2.0
        return (if(q<=1.0)q else 2.0-q).toFloat()
    }
    fun bounceVelocity(position:Float,velocity:Float,restitution:Float):Float{
        val direction=if(position.toDouble()-floor(position.toDouble()/2.0)*2.0>1.0)-1f else 1f
        return v(velocity,0f,-1000f,1000f)*direction*v(restitution,.8f,0f,1f)
    }
    /** Bound imported physics properties before writing any persistent particle state. */
    fun safe(c:LayerConfig.Particles)=c.copy(
        lifetimeSec=v(c.lifetimeSec,6f,.1f,15f),lifetimeVariation=v(c.lifetimeVariation,.3f,0f,1f),
        boundaryRestitution=v(c.boundaryRestitution,.8f,0f,1f),vortexCenterX=v(c.vortexCenterX,.5f,0f,1f),
        vortexCenterY=v(c.vortexCenterY,.5f,0f,1f),vortexStrength=v(c.vortexStrength,1f,-3f,3f),
        speed=v(c.speed,100f,-3000f,3000f),speedRandom=v(c.speedRandom,80f,-3000f,3000f),
        vectorAngleDeg=v(c.vectorAngleDeg,270f,-3600f,3600f),vectorAngleZ=v(c.vectorAngleZ,0f,-10f,10f),
        gravityX=v(c.gravityX,0f,-3000f,3000f),gravityY=v(c.gravityY,0f,-3000f,3000f),
        spawnTimeSec=v(c.spawnTimeSec,.015f,.004f,.25f),reactiveEmission=v(c.reactiveEmission,0f,0f,5f),
        burstThreshold=v(c.burstThreshold,.65f,0f,1f),burstSpeedMultiplier=v(c.burstSpeedMultiplier,1f,0f,5f),
        emitterX=v(c.emitterX,.5f,-2f,3f),emitterY=v(c.emitterY,.5f,-2f,3f),
        emitterWidth=v(c.emitterWidth,1f,0f,4f),emitterHeight=v(c.emitterHeight,1f,0f,4f),
        emitterAngle=v(c.emitterAngle,0f,-360f,360f),directionSpread=v(c.directionSpread,37f,0f,360f),
        drag=v(c.drag,0f,0f,10f),centerForce=v(c.centerForce,0f,-3f,3f),turbulence=v(c.turbulence,0f,0f,3f),
        perspectiveDepth=v(c.perspectiveDepth,900f,0f,2000f),perspectiveFov=v(c.perspectiveFov,48.75f,20f,180f),
        nearCameraFadeOutDistance=v(c.nearCameraFadeOutDistance,75f,0f,10000f),
        startSize=v(c.startSize,2f,0f,100f),fadeInSize=v(c.fadeInSize,3f,0f,100f),endSize=v(c.endSize,4f,0f,100f),
        endSizeRandom=v(c.endSizeRandom,0f,0f,100f),endSizeZFactor=v(c.endSizeZFactor,0f,0f,40f),fadeInAndOutTime=v(c.fadeInAndOutTime,.15f,0f,.5f),
        particleScale=v(c.particleScale,.65f,0f,10f),sideSineWaveFreq=v(c.sideSineWaveFreq,0f,-1000f,1000f),
        sideSineWaveMag=v(c.sideSineWaveMag,0f,-1000f,1000f),
        sideSineWaveFreqRandom=v(c.sideSineWaveFreqRandom,0f,-1000f,1000f),sideSineWaveMagRandom=v(c.sideSineWaveMagRandom,0f,-1000f,1000f)
    )
}
