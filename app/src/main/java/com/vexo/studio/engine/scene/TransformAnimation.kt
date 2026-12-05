package com.vexo.studio.engine.scene
import com.vexo.studio.model.LayerCommon
import com.vexo.studio.model.KeyframeTrack
object TransformAnimation{
    /** Bound malformed imports before multiplying by pixel dimensions or building GL matrices.
     * Broad limits retain negative scales, off-canvas positions and multiple rotations. */
    fun safePosition(value:Float,delta:Float=0f):Float = boundedSum(value,delta,.5f,100f)
    fun safeScale(value:Float,delta:Float=0f):Float = boundedSum(value,delta,1f,100f)
    fun safeRotation(value:Float,delta:Float=0f):Float = boundedSum(value,delta,0f,360000f)
    fun safeAlignment(value:Float):Float = boundedSum(value,0f,.5f,100f)
    fun safeOpacity(value:Float,delta:Float=0f):Float = boundedSum(value,delta,1f,100f).coerceIn(0f,1f)
    private fun boundedSum(value:Float,delta:Float,fallback:Float,limit:Float):Float{
        val base=value.takeIf{it.isFinite()}?:fallback
        val change=delta.takeIf{it.isFinite()}?:0f
        return (base.toDouble()+change.toDouble()).coerceIn(-limit.toDouble(),limit.toDouble()).toFloat()
    }
    val keys=listOf("posX","posY","scaleX","scaleY","rotationDeg","opacity")
    fun value(c:LayerCommon,key:String):Float=when(key){
        "posX"->c.posX;"posY"->c.posY;"scaleX"->c.scaleX;"scaleY"->c.scaleY;"rotationDeg"->c.rotationDeg;"opacity"->c.opacity;else->0f
    }
    fun evaluate(c:LayerCommon,tracks:List<KeyframeTrack>,timeMs:Long):LayerCommon{
        return evaluate(c,PreparedLayerTracks.create(tracks.filter{it.targetLayerId==c.id}),timeMs)
    }
    fun evaluate(c:LayerCommon,tracks:PreparedLayerTracks,timeMs:Long):LayerCommon{
        fun at(key:String,default:Float):Float{
            val base=value(c,key).takeIf{it.isFinite()}?:default
            return tracks.evaluate("transform."+key,timeMs,base)
        }
        val x=at("scaleX",1f)
        return c.copy(posX=at("posX",.5f),posY=at("posY",.5f),scaleX=x,scaleY=if(c.scaleIsUniform)x else at("scaleY",1f),rotationDeg=at("rotationDeg",0f),opacity=at("opacity",1f).coerceIn(0f,1f))
    }
}
