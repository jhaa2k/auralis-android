package com.vexo.studio.engine.scene

import com.vexo.studio.model.*

/** Atomic project edits. Layer IDs and their animation tracks stay intact. */
object CompositionEdits {
    data class Result(val project:VexoProject,val selectedComposition:Int,val selectedLayer:String?=null,val error:String?=null)
    private fun fail(p:VexoProject,source:Int,message:String)=Result(p,source,error=message)
    fun label(p:VexoProject,source:Int,ids:Set<String>,name:String):VexoProject{
        val clean=name.trim().take(80)
        return p.copy(compositions=p.compositions.map{c->if(c.index!=source)c else c.copy(layers=c.layers.map{l->
            if(l.common.id in ids&&!l.common.locked)l.copy(common=l.common.copy(groupName=clean))else l
        })})
    }
    fun move(p:VexoProject,source:Int,target:Int,ids:Set<String>):Result{
        val src=p.compositions.firstOrNull{it.index==source}?:return fail(p,source,"Source not found")
        if(source==target||p.compositions.none{it.index==target})return fail(p,source,"Choose another composition")
        val layers=src.layers.filter{it.common.id in ids&&!it.common.locked}
        if(layers.isEmpty())return fail(p,source,"No unlocked layers selected")
        val moving=layers.map{it.common.id}.toSet()
        val next=p.copy(compositions=p.compositions.map{c->when(c.index){
            source->c.copy(layers=c.layers.filterNot{it.common.id in moving})
            target->c.copy(layers=c.layers+layers)
            else->c
        }})
        SceneGraph.introducedRouteProblem(p,next)?.let{return fail(p,source,it)}
        return Result(next,target,layers.first().common.id)
    }
    fun projectSurface(p: VexoProject, source: Int, ids: Set<String>): Result =
        precompose(p, source, ids, "Surface Projection", SurfaceProjection())

    fun applySurface(p: VexoProject, source: Int, ids: Set<String>, surface: SurfaceProjection?): VexoProject {
        if (surface != null && !SurfaceProjectionMath.isValid(surface)) return p
        return p.copy(compositions = p.compositions.map { comp ->
            if (comp.index != source) comp else comp.copy(layers = comp.layers.map { layer ->
                if (layer.common.id !in ids || layer.common.locked) layer
                else layer.copy(common = layer.common.copy(surfaceProjection = surface))
            })
        })
    }

    fun precompose(p:VexoProject,source:Int,ids:Set<String>,name:String,surface:SurfaceProjection?=null):Result{
        val src=p.compositions.firstOrNull{it.index==source}?:return fail(p,source,"Source not found")
        if(p.compositions.size>=64||p.compositions.sumOf{it.layers.size}>=2048)return fail(p,source,"Project layer or composition limit reached")
        val indices=src.layers.indices.filter{src.layers[it].common.id in ids}
        if(indices.isEmpty())return fail(p,source,"Select layers first")
        if(indices.last()-indices.first()+1!=indices.size)return fail(p,source,"Precompose requires consecutive layers")
        val selected=indices.map{src.layers[it]}
        if(selected.any{it.common.locked})return fail(p,source,"Unlock selected layers first")
        if(selected.any{it.common.blendMode !in setOf(BlendMode.ALPHA,BlendMode.PRE_MUL_ALPHA) || it.type in setOf(LayerType.BLUR_EFFECT,LayerType.MOTION_BLUR_EFFECT,LayerType.MIRROR_EFFECT,LayerType.RGB_SPLIT_EFFECT)})
            return fail(p,source,"Precompose supports normal-alpha layers without composition effects")
        val used=p.compositions.map{it.index}.toSet()
        // Avoid integer overflow on externally imported composition indices.
        val index=(1..64).firstOrNull{it !in used}?:return fail(p,source,"No available composition index")
        val title=name.trim().take(80).ifBlank{"Precomposition $index"}
        val nested=CompositionNode(index=index,name=title,layers=selected)
        val link=LayerNode(LayerType.IMAGE,LayerCommon(name=title,surfaceProjection=surface),LayerConfig.Image(sourceType=ImageSourceType.COMPOSITION,sourceCompositionIndex=index,keepAspectRatio=false))
        val layers=src.layers.take(indices.first())+link+src.layers.drop(indices.last()+1)
        val next=p.copy(compositions=p.compositions.map{if(it.index==source)it.copy(layers=layers)else it}+nested)
        SceneGraph.introducedRouteProblem(p,next)?.let{return fail(p,source,it)}
        return Result(next,source,link.common.id)
    }
}
