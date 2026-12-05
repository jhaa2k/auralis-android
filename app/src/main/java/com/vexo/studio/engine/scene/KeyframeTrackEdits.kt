package com.vexo.studio.engine.scene
import com.vexo.studio.model.*
import kotlin.math.roundToLong

/** Whole-track edits keep unrelated tracks and fail atomically on collisions. */
object KeyframeTrackEdits {
    const val MAX_TIME=86400000L
    fun clean(frames:List<Keyframe>):List<Keyframe> = frames.filter{it.timeMs in 0..MAX_TIME&&it.value.isFinite()}.associateBy{it.timeMs}.values.sortedBy{it.timeMs}
    fun paste(existing:List<Keyframe>,copied:List<Keyframe>,anchor:Long,key:String):List<Keyframe>?{
        val src=clean(copied)
        if(src.isEmpty()||anchor !in 0..MAX_TIME)return null
        val start=src.first().timeMs
        val incoming=src.map{it.copy(timeMs=anchor+it.timeMs-start,value=LayerPropertyAnimation.clamp(key,it.value))}
        if(incoming.any{it.timeMs>MAX_TIME})return null
        val base=clean(existing)
        val occupied=base.map{it.timeMs}.toSet()
        if(incoming.any{it.timeMs in occupied}||base.size+incoming.size>500)return null
        return (base+incoming).sortedBy{it.timeMs}
    }
    fun reverse(frames:List<Keyframe>):List<Keyframe>{
        val src=clean(frames)
        if(src.size<2)return src
        val a=src.first().timeMs;val b=src.last().timeMs
        // Interpolation belongs to the outgoing segment. Swap ease-in/out.
        fun mirrored(m:InterpolationType)=when(m){
            InterpolationType.EASE_IN->InterpolationType.EASE_OUT
            InterpolationType.EASE_OUT->InterpolationType.EASE_IN
            else->m
        }
        return src.indices.reversed().map{i->src[i].copy(timeMs=a+b-src[i].timeMs,interpolation=if(i>0)mirrored(src[i-1].interpolation)else src.last().interpolation)}
    }
    fun retime(frames:List<Keyframe>,factor:Float):List<Keyframe>?{
        val src=clean(frames)
        if(src.isEmpty()||!factor.isFinite()||factor !in .1f..10f)return null
        val start=src.first().timeMs
        val result=src.map{it.copy(timeMs=start+((it.timeMs-start)*factor.toDouble()).roundToLong())}
        if(result.any{it.timeMs>MAX_TIME}||result.map{it.timeMs}.distinct().size!=result.size)return null
        return result
    }
}
