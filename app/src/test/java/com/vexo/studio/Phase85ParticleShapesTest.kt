package com.vexo.studio

import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import com.vexo.studio.data.NativeVexCodec
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI

class Phase85ParticleShapesTest {
    @Test fun atlasHas20DistinctShapesAndBoundedUv(){
        assertEquals(20,ParticleShapeSelection.shapes.size)
        val indices=ParticleShapeSelection.shapes.map{ParticleShapeSelection.index(it,0f)}
        assertEquals((0..19).toList(),indices)
        val uvs=indices.map{ParticleShapeSelection.uv(it).toList()}
        assertEquals(20,uvs.distinct().size)
        assertTrue(uvs.flatten().all{it>0f&&it<1f})
        assertEquals(-1,ParticleShapeSelection.index(ParticleShape.TEXTURE,0f))
    }
    @Test fun randomMixCanSelectAllShapes(){
        val indices=(0 until 16).map{ParticleShapeSelection.index(ParticleShape.RANDOM,(it+.5f)*2f*PI.toFloat()/16f)}
        assertEquals((0..15).toList(),indices)
    }
    @Test fun expandedMixIncludesNewSpritesWhileExistingMixIsStable() {
        val count = ParticleShapeSelection.shapes.size
        val indices = (0 until count).map {
            val phase = (it + .5f) * 2f * PI.toFloat() / count
            ParticleShapeSelection.index(ParticleShape.RANDOM_ALL, phase)
        }
        assertEquals((0 until count).toList(), indices)
        assertTrue(ParticleShape.SOFT_CIRCLE in ParticleShapeSelection.shapes)
        assertTrue(ParticleShape.LINE in ParticleShapeSelection.shapes)
    }

    @Test fun appearanceVariationUsesStableSpawnPhase() {
        assertEquals(1f, ParticleShapeSelection.sizeMultiplier(0f, 0f), .0001f)
        assertEquals(.5f, ParticleShapeSelection.sizeMultiplier(0f, .5f), .0001f)
        assertEquals(1f, ParticleShapeSelection.sizeMultiplier(PI.toFloat(), .5f), .0001f)
        assertEquals(PI.toFloat() / 2f, ParticleShapeSelection.rotation(0f, 0f, false, 0f, 90f, 90f), .0001f)
    }

    @Test fun shapeChoiceDoesNotChangeSeededMotion(){
        val c=LayerConfig.Particles(countLimit=64,seed=123,spawnTimeSec=.01f,perspectiveDepth=0f)
        val a=ParticleSimulator(64);val b=ParticleSimulator(64)
        repeat(20){
            a.step(c,null,1f/60f,it/60f,it/60f,true)
            b.step(c.copy(particleShape=ParticleShape.RANDOM),null,1f/60f,it/60f,it/60f,true)
        }
        assertTrue(a.activeCount>0)
        assertEquals(a.activeCount,b.activeCount)
        for(i in 0 until a.activeCount){
            assertEquals(a.outX[i],b.outX[i],0f)
            assertEquals(a.outPhase[i],b.outPhase[i],0f)
            assertEquals(ParticleShapeSelection.index(ParticleShape.RANDOM,a.outPhase[i]),ParticleShapeSelection.index(ParticleShape.RANDOM,b.outPhase[i]))
        }
    }
    @Test fun rotationAndNativePersistence(){
        assertEquals(PI.toFloat()/2f,ParticleShapeSelection.rotation(0f,1f,false,90f),.0001f)
        assertEquals(0f,ParticleShapeSelection.rotation(Float.NaN,1f,true,Float.NaN),0f)
        val cfg=LayerConfig.Particles(particleShape=ParticleShape.CHEVRON,randomRotation=true,spinDegreesPerSecond=-180f,
            particleSizeVariation=.25f,initialRotationDegrees=45f,spinVariationDegreesPerSecond=30f)
        val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(LayerNode(LayerType.PARTICLES,LayerCommon(),cfg)))))
        assertEquals(p,NativeVexCodec.decode(NativeVexCodec.encode(p)))
        assertEquals(ParticleShape.TEXTURE,LayerConfig.Particles().particleShape)
    }
}
