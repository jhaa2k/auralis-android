package com.vexo.studio

import com.vexo.studio.engine.gl.*
import com.vexo.studio.engine.scene.ParticleSimulator
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test

class Phase97PerformanceTest{
    @Test fun activeAssetsAreEvictedLastButBudgetStillEnforced(){
        val entries=listOf(TextureCacheBudget.Entry("file://active",10),TextureCacheBudget.Entry("file://unused",10),TextureCacheBudget.Entry("txt_old",1))
        assertEquals(setOf("txt_old","file://unused"),TextureCacheBudget.evictions(entries,10,48,setOf("file://active")))
        assertEquals(setOf("txt_old","file://unused","file://active"),TextureCacheBudget.evictions(entries,0,48,setOf("file://active")))
    }
    @Test fun activeMediaIncludesMasksAndParticleTextures(){
        val image=LayerNode(LayerType.IMAGE,LayerCommon(),LayerConfig.Image(sourceType=ImageSourceType.IMPORTED,customUri="file:///cover",maskImage="file:///mask"))
        val particle=LayerNode(LayerType.PARTICLES,LayerCommon(),LayerConfig.Particles(customImage="file:///sprite"))
        val hidden=particle.copy(common=LayerCommon(visible=false),config=LayerConfig.Particles(customImage="file:///hidden"))
        assertEquals(setOf("file:///cover","file:///mask","file:///sprite"),ActiveMediaKeys.from(listOf(image,particle,hidden)).staticKeys)
    }
    @Test fun adaptiveRecoversFromInvalidDiagnosticsAndMemoryPressure(){
        val c=AdaptivePreviewController(1f,30)
        assertEquals(.85f,c.observe(Float.NaN,Float.NaN,true),.001f)
        repeat(2){c.observe(30f,2f)}
        repeat(3){c.observe(30f,2f,memoryPressure=true)}
        assertEquals(.7f,c.scale,.001f)
        assertTrue(c.framebufferPressure(40L*1024*1024,true))
        assertFalse(c.framebufferPressure(40L*1024*1024,false))
    }
    @Test fun shrinkingParticleLimitDoesNotResurrectOldSlots(){
        val s=ParticleSimulator(128)
        val cfg=LayerConfig.Particles(countLimit=128,spawnTimeSec=.004f,lifetimeSec=10f)
        repeat(50){s.step(cfg,null,.02f,it*.02f,it*.02f,true)}
        assertTrue(s.activeCount>16)
        s.step(cfg.copy(countLimit=16),null,.02f,1.02f,1.02f,true)
        assertTrue(s.activeCount<=16)
        s.step(cfg.copy(spawnTimeSec=.25f),null,.01f,1.03f,1.03f,true)
        assertTrue(s.activeCount<=17)
    }
}
