package com.vexo.studio

import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import com.vexo.studio.data.NativeVexCodec
import org.junit.Assert.*
import org.junit.Test

class Phase86ParticleCreativeTest {
    @Test fun newEmittersAreDistinctAndRotatable(){
        val kinds=listOf(ParticleEmitter.BOX_EDGE,ParticleEmitter.SPIRAL,ParticleEmitter.STAR,ParticleEmitter.HEART,ParticleEmitter.FIGURE_EIGHT)
        val paths=kinds.map{k->(0..20).map{CreativeGeometry.emitter(k,it/20f,.5f,.5f,.5f,1f,1f)}}
        assertEquals(5,paths.distinct().size)
        assertTrue(paths.flatten().all{it.x.isFinite()&&it.y.isFinite()})
        val r=CreativeGeometry.emitter(ParticleEmitter.RING,0f,.5f,.5f,.5f,1f,1f,90f)
        assertEquals(.5f,r.x,.0001f);assertEquals(1f,r.y,.0001f)
    }
    @Test fun randomColorIsStableAndPreservesLifetimeAlpha(){
        val c=LayerConfig.Particles(colorMode=ParticleColorMode.RANDOM_GRADIENT,colorFromArgb=0xFFFF0000.toInt(),colorToArgb=0x000000FF)
        val a=ParticleCreativeTools.color(c,0f,.7f)
        val b=ParticleCreativeTools.color(c,1f,.7f)
        assertEquals(a and 0xFFFFFF,b and 0xFFFFFF)
        assertEquals(255,a ushr 24);assertEquals(0,b ushr 24)
        val rainbow=c.copy(colorMode=ParticleColorMode.RAINBOW)
        assertTrue((0..30).map{ParticleCreativeTools.color(rainbow,0f,it/5f)}.distinct().size>10)
    }
    @Test fun reactiveControlsRespectNeutralAndBounds(){
        assertEquals(1f,ParticleCreativeTools.sizeGain(0f,1f),0f)
        assertEquals(4f,ParticleCreativeTools.sizeGain(3f,1f),0f)
        assertEquals(0f,ParticleCreativeTools.sizeGain(-1f,1f),0f)
        assertEquals(1f,ParticleCreativeTools.opacityGain(0f,0f),0f)
        assertEquals(0f,ParticleCreativeTools.opacityGain(1f,0f),0f)
        assertEquals(0f,ParticleCreativeTools.opacityGain(-1f,1f),0f)
        assertEquals(1f,ParticleCreativeTools.opacityGain(Float.NaN,Float.NaN),0f)
    }
    @Test fun motionRecipesPreserveCreativeAppearanceAndBindings(){
        val c=LayerConfig.Particles(particleShape=ParticleShape.RANDOM,colorMode=ParticleColorMode.RAINBOW,customImage="content://test/sprite",burstProvider=8,seed=92)
        val styles=ParticleMotionStyle.entries.map{it.apply(c)}
        assertEquals(6,styles.distinct().size)
        assertTrue(styles.all{it.particleShape==c.particleShape&&it.colorMode==c.colorMode&&it.customImage==c.customImage&&it.burstProvider==8&&it.seed==92})
        val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(LayerNode(LayerType.PARTICLES,LayerCommon(),styles.first().copy(reactiveSize=2f,reactiveOpacity=.5f,emitterAngle=45f))))))
        assertEquals(p,NativeVexCodec.decode(NativeVexCodec.encode(p)))
    }
}
