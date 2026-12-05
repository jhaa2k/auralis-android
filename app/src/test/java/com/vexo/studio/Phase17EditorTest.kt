package com.vexo.studio
import com.vexo.studio.model.*
import com.vexo.studio.engine.scene.*
import org.junit.Assert.*
import org.junit.Test
class Phase17EditorTest{
 @Test fun timelineClamp(){
  val t=LayerTiming(1000,3000)
  assertEquals(LayerTiming(3000,5000),TimelineEditing.edit(t,10000,5000,TimelineDragMode.MOVE))
  assertEquals(2900L,TimelineEditing.edit(t,5000,5000,TimelineDragMode.TRIM_START).startMs)
  assertEquals(1100L,TimelineEditing.edit(t,-5000,5000,TimelineDragMode.TRIM_END).endMs)
 }
 @Test fun deletePreservesLockedAndRemovesTracks(){
  val a=LayerNode(LayerType.TEXT,LayerCommon(),LayerConfig.Text())
  val b=a.copy(common=LayerCommon(locked=true))
  val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(a,b))),keyframes=listOf(KeyframeTrack(a.common.id,"transform.posX",listOf(Keyframe(0,0f)))))
  val next=BatchLayerEdits.apply(p,0,setOf(a.common.id,b.common.id),BatchLayerAction.DELETE)
  assertEquals(listOf(b),next.compositions.first().layers);assertTrue(next.keyframes.isEmpty())
 }
 @Test fun duplicateRemapsKeyframes(){
  val a=LayerNode(LayerType.TEXT,LayerCommon(),LayerConfig.Text())
  val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(a))),keyframes=listOf(KeyframeTrack(a.common.id,"transform.posX",listOf(Keyframe(0,0f)))))
  val next=BatchLayerEdits.apply(p,0,setOf(a.common.id),BatchLayerAction.DUPLICATE)
  val clone=next.compositions.first().layers.last()
  assertNotEquals(a.common.id,clone.common.id);assertTrue(next.keyframes.any{it.targetLayerId==clone.common.id})
 }
 @Test fun batchAlignPreservesOtherAxisAndLockedLayers(){
  val a=LayerNode(LayerType.TEXT,LayerCommon(posX=.3f,posY=.7f,scaleX=2f,rotationDeg=23f),LayerConfig.Text())
  val b=a.copy(common=LayerCommon(locked=true,posX=.2f,posY=.8f))
  val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(a,b))))
  val ids=setOf(a.common.id,b.common.id)
  val aligned=BatchLayerEdits.apply(p,0,ids,BatchLayerAction.ALIGN_RIGHT)
  val c=aligned.compositions.first().layers.first().common
  assertEquals(a.common.copy(posX=1f,anchorX=AnchorMode.UNSET),c)
  assertEquals(b,aligned.compositions.first().layers.last())
  val centered=BatchLayerEdits.apply(aligned,0,ids,BatchLayerAction.CENTER_Y)
  assertEquals(c.copy(posY=.5f,anchorY=AnchorMode.UNSET),centered.compositions.first().layers.first().common)
 }
 @Test fun batchResetPreservesStyleAndAnimation(){
  val a=LayerNode(LayerType.TEXT,LayerCommon(posX=.1f,scaleX=2f,rotationDeg=75f,opacity=.4f,alignmentY=.1f),LayerConfig.Text())
  val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(a))),keyframes=listOf(KeyframeTrack(a.common.id,"transform.posX",listOf(Keyframe(0,0f)))))
  val result=BatchLayerEdits.apply(p,0,setOf(a.common.id),BatchLayerAction.RESET_TRANSFORM)
  val updated=result.compositions.first().layers.first()
  assertEquals(a.common.copy(posX=.5f,scaleX=1f,rotationDeg=0f,alignmentY=.5f),updated.common)
  assertEquals(a.config,updated.config)
  assertEquals(p.keyframes,result.keyframes)
 }
}
