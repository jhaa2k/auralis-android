package com.vexo.studio
import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import com.vexo.studio.data.NativeVexCodec
import org.junit.Assert.*
import org.junit.Test
class Phase91CompositionEditsTest {
    private fun layer(name:String,locked:Boolean=false)=LayerNode(LayerType.SHAPE,LayerCommon(name=name,locked=locked),LayerConfig.Shape())
    private fun link(index:Int,visible:Boolean=true)=LayerNode(LayerType.IMAGE,LayerCommon(visible=visible),LayerConfig.Image(sourceType=ImageSourceType.COMPOSITION,sourceCompositionIndex=index))
    @Test fun precomposePreservesIdsOrderAndCodec(){
        val a=layer("A");val b=layer("B");val c=layer("C")
        val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(a,b,c))))
        val r=CompositionEdits.precompose(p,0,setOf(b.common.id,c.common.id),"Group")
        assertNull(r.error)
        val nested=r.project.compositions.last()
        assertEquals(listOf(b,c),nested.layers)
        assertEquals(a,r.project.compositions.first().layers.first())
        assertEquals(setOf(nested.index),SceneGraph.referencesOf(r.project.compositions.first().layers.last().config))
        assertFalse(SceneGraph.resolve(r.project).hasCycle)
        assertEquals(r.project,NativeVexCodec.decode(NativeVexCodec.encode(r.project)))
        assertNotNull(CompositionEdits.precompose(p,0,setOf(a.common.id,c.common.id),"Gap").error)
    }
    @Test fun movingHiddenLinkCannotCreateSelfCycle(){
        val a=link(1,false)
        val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(a)),CompositionNode(index=1)))
        val r=CompositionEdits.move(p,0,1,setOf(a.common.id))
        assertNotNull(r.error);assertEquals(p,r.project)
    }
    @Test fun batchShowBlocksCyclesEvenIfImportedHidden(){
        val a=link(1,false);val b=link(0)
        val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(a)),CompositionNode(index=1,layers=listOf(b))))
        assertEquals(p,BatchLayerEdits.apply(p,0,setOf(a.common.id),BatchLayerAction.SHOW))
    }
    @Test fun labelsAndReorderRespectLockedLayers(){
        val a=layer("A");val b=layer("B");val locked=layer("Locked",true);val c=layer("C");val d=layer("D")
        val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(a,b,locked,c,d))))
        val ids=setOf(a.common.id,locked.common.id,c.common.id)
        val result=CompositionEdits.label(p,0,ids,"  Group  ")
        assertEquals(listOf("Group","","","Group",""),result.compositions.first().layers.map{it.common.groupName})
        val moved=BatchLayerEdits.apply(p,0,ids,BatchLayerAction.BRING_FRONT)
        assertEquals(listOf(b,a,locked,d,c),moved.compositions.first().layers)
    }
    @Test fun missingAndNewCyclesAreBlockedButUnrelatedEditsCanRepair(){
        val p=VexoProject(compositions=listOf(CompositionNode(index=0),CompositionNode(index=1)))
        val bad=p.copy(compositions=listOf(p.compositions.first().copy(layers=listOf(link(7))),p.compositions.last()))
        assertNotNull(SceneGraph.introducedRouteProblem(p,bad))
        assertNull(SceneGraph.introducedRouteProblem(bad,p))
    }
}
