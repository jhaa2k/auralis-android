package com.vexo.studio
import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test
class Phase106ParticlePhysicsTest{
    @Test fun boundariesReflectAndWrapWithoutTeleportTrails(){
        assertEquals(.8f,ParticlePhysics.wrap(-.2f),.0001f)
        assertEquals(.2f,ParticlePhysics.wrap(1.2f),.0001f)
        assertEquals(.2f,ParticlePhysics.reflect(-.2f),.0001f)
        assertEquals(.8f,ParticlePhysics.reflect(1.2f),.0001f)
        assertEquals(-.8f,ParticlePhysics.bounceVelocity(1.2f,1f,.8f),.0001f)
        assertEquals(.8f,ParticlePhysics.bounceVelocity(-.2f,-1f,.8f),.0001f)
    }
    @Test fun lifetimeVariationIsBoundedAndConfigSafe(){
        assertEquals(6f,ParticlePhysics.lifetime(6f,0f,0f),.0001f)
        assertEquals(4.2f,ParticlePhysics.lifetime(6f,.3f,0f),.0001f)
        val c=ParticlePhysics.safe(LayerConfig.Particles(speed=Float.NaN,lifetimeSec=Float.NaN,gravityX=Float.POSITIVE_INFINITY))
        assertEquals(100f,c.speed,0f);assertEquals(6f,c.lifetimeSec,0f);assertEquals(0f,c.gravityX,0f)
    }
    @Test fun malformedPhysicsStillProducesFiniteParticles(){
        val sim=ParticleSimulator(64)
        val c=LayerConfig.Particles(countLimit=64,spawnTimeSec=Float.NaN,speed=Float.NaN,lifetimeSec=Float.NaN,perspectiveDepth=0f)
        repeat(60){sim.step(c,null,1f/60f,it/60f,it/60f,true)}
        assertTrue(sim.activeCount>0)
        for(i in 0 until sim.activeCount)assertTrue(sim.outX[i].isFinite()&&sim.outY[i].isFinite()&&sim.outSize[i].isFinite())
    }
}
