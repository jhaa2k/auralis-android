package com.vexo.studio.engine.scene
import com.vexo.studio.model.*
import java.util.UUID

enum class BatchLayerAction(val label:String){
    SHOW("SHOW"),HIDE("HIDE"),LOCK("LOCK"),UNLOCK("UNLOCK"),CENTER("CENTER"),ALIGN_LEFT("LEFT"),ALIGN_RIGHT("RIGHT"),ALIGN_TOP("TOP"),ALIGN_BOTTOM("BOTTOM"),CENTER_X("CENTER X"),CENTER_Y("CENTER Y"),RESET_TRANSFORM("RESET TRANSFORM"),RESET_TIMING("RESET TIMING"),DUPLICATE("DUPLICATE"),SEND_BACK("SEND BACK"),BRING_FRONT("BRING FRONT"),CLEAR_GROUP("CLEAR GROUP"),DELETE("DELETE")
}
object BatchLayerEdits{
    fun apply(p:VexoProject,composition:Int,ids:Set<String>,action:BatchLayerAction):VexoProject{
        val target=p.compositions.firstOrNull{it.index==composition}?:return p
        val selected=target.layers.filter{it.common.id in ids}
        val editable=selected.filterNot{it.common.locked}.map{it.common.id}.toSet()
        if(action==BatchLayerAction.DUPLICATE&&p.compositions.sumOf{it.layers.size}+editable.size>2048)return p
        val clones=mutableMapOf<String,String>()
        val edited=target.layers.flatMap{l->
            val c=l.common
            if(c.id !in ids)listOf(l)
            else when(action){
                BatchLayerAction.LOCK->listOf(l.copy(common=c.copy(locked=true)))
                BatchLayerAction.UNLOCK->listOf(l.copy(common=c.copy(locked=false)))
                else->if(c.locked)listOf(l) else when(action){
                    BatchLayerAction.SHOW->listOf(l.copy(common=c.copy(visible=true)))
                    BatchLayerAction.HIDE->listOf(l.copy(common=c.copy(visible=false)))
                    BatchLayerAction.CENTER->listOf(l.copy(common=c.copy(posX=.5f,posY=.5f,anchorX=AnchorMode.UNSET,anchorY=AnchorMode.UNSET)))
                    BatchLayerAction.ALIGN_LEFT->listOf(l.copy(common=c.copy(posX=0f,anchorX=AnchorMode.UNSET)))
                    BatchLayerAction.ALIGN_RIGHT->listOf(l.copy(common=c.copy(posX=1f,anchorX=AnchorMode.UNSET)))
                    BatchLayerAction.ALIGN_TOP->listOf(l.copy(common=c.copy(posY=0f,anchorY=AnchorMode.UNSET)))
                    BatchLayerAction.ALIGN_BOTTOM->listOf(l.copy(common=c.copy(posY=1f,anchorY=AnchorMode.UNSET)))
                    BatchLayerAction.CENTER_X->listOf(l.copy(common=c.copy(posX=.5f,anchorX=AnchorMode.UNSET)))
                    BatchLayerAction.CENTER_Y->listOf(l.copy(common=c.copy(posY=.5f,anchorY=AnchorMode.UNSET)))
                    BatchLayerAction.RESET_TRANSFORM->listOf(l.copy(common=c.copy(posX=.5f,posY=.5f,anchorX=AnchorMode.UNSET,anchorY=AnchorMode.UNSET,alignmentX=.5f,alignmentY=.5f,scaleX=1f,scaleY=1f,scaleIsUniform=false,rotationDeg=0f)))
                    BatchLayerAction.CLEAR_GROUP->listOf(l.copy(common=c.copy(groupName="")))
                    BatchLayerAction.RESET_TIMING->listOf(l.copy(common=c.copy(timing=LayerTiming())))
                    BatchLayerAction.DELETE->emptyList()
                    BatchLayerAction.DUPLICATE->{val id=UUID.randomUUID().toString();clones[c.id]=id;listOf(l,l.copy(common=c.copy(id=id,name=c.name+" Copy")))}
                    else->listOf(l)
                }
            }
        }
        // Locked layers are fixed barriers for batch reorder. Preserve relative order.
        val layers=if(action==BatchLayerAction.SEND_BACK||action==BatchLayerAction.BRING_FRONT){
            val out=mutableListOf<LayerNode>()
            val run=mutableListOf<LayerNode>()
            fun flush(){
                val (chosen,rest)=run.partition{it.common.id in editable}
                out.addAll(if(action==BatchLayerAction.SEND_BACK)chosen+rest else rest+chosen)
                run.clear()
            }
            edited.forEach{if(it.common.locked){flush();out.add(it)}else run.add(it)}
            flush();out
        }else edited
        val tracks=when(action){
            BatchLayerAction.DELETE->p.keyframes.filterNot{it.targetLayerId in editable}
            BatchLayerAction.DUPLICATE->p.keyframes+p.keyframes.mapNotNull{t->clones[t.targetLayerId]?.let{t.copy(targetLayerId=it)}}
            else->p.keyframes
        }
        val next=p.copy(compositions=p.compositions.map{if(it.index==composition)it.copy(layers=layers) else it},keyframes=tracks)
        return if(SceneGraph.introducedRouteProblem(p,next)!=null)p else next
    }
}
