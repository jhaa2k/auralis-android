package com.vexo.studio.engine.gl

/** Preview uses measured render intervals, unlike the deterministic export clock.
 * A resumed or long-idle surface starts with one nominal frame, not a catch-up burst.
 */
class PreviewFrameClock {
    private var previousNs:Long?=null
    fun reset(){previousNs=null}
    fun frame(nowNs:Long,targetFps:Int):Float{
        val nominal=1f/targetFps.coerceIn(15,60)
        val previous=previousNs
        previousNs=nowNs
        if(previous==null||nowNs<=previous)return nominal
        val elapsed=(nowNs.toDouble()-previous.toDouble())/1_000_000_000.0
        if(elapsed>.25)return nominal
        return elapsed.toFloat().coerceIn(.001f,.1f)
    }
}
