package com.vexo.studio.engine.scene

import kotlin.math.pow

/** Procedural approximations of distinct legacy sprite profiles. Original
 * Avee texture binaries are not bundled. Radius is normalized to the square. */
object LegacySpriteProfile {
    private val keys=setOf("internalres:particle_circle_blur4","internalres:particle_circle_w_a_64",
        "internalres:particle_blur01","internalres:particle_blur01_more","internalres:particle_blur_inv","internalres:particle_sharp")
    fun supports(key:String)=key in keys
    private fun smooth(a:Float,b:Float,r:Float):Float {
        val t=((r-a)/(b-a)).coerceIn(0f,1f)
        return t*t*(3f-2f*t)
    }
    fun isFlare(key: String) = key == "internalres:lens_flare" || key == "internalres:lens_flare_2"

    // Two original, analytic flare patterns: a four-point optic and an anamorphic streak.
    fun flareAlpha(key: String, x: Float, y: Float): Float {
        val r = kotlin.math.hypot(x, y)
        val core = (1f - smooth(0f, .21f, r)) * .95f
        if (key == "internalres:lens_flare_2") {
            val streak = (1f - smooth(.04f, .9f, kotlin.math.abs(x))) * (1f - smooth(0f, .055f, kotlin.math.abs(y))) * .64f
            val halo = (1f - smooth(.06f, .3f, kotlin.math.abs(y))) * (1f - smooth(.1f, .65f, kotlin.math.abs(x))) * .22f
            return (core + streak + halo).coerceAtMost(1f)
        }
        val axis = minOf(kotlin.math.abs(x), kotlin.math.abs(y))
        val star = (1f - smooth(.07f, .78f, r)) * (1f - smooth(0f, .05f, axis)) * .58f
        val haloRing = (1f - smooth(0f, .045f, kotlin.math.abs(r - .42f))) * .24f
        return (core + star + haloRing).coerceAtMost(1f)
    }

    fun alpha(key:String,radius:Float):Float {
        val r=radius.takeIf{it.isFinite()}?.coerceAtLeast(0f)?:1f
        return when(key){
            "internalres:particle_sharp" -> 1f - smooth(.48f,.65f,r)
            "internalres:particle_circle_w_a_64"->1f-smooth(.88f,1f,r)
            "internalres:particle_blur01"->(1f-r.coerceIn(0f,1f)).pow(1.5f)
            "internalres:particle_blur01_more"->(1f-r.coerceIn(0f,1f)).pow(3f)
            "internalres:particle_blur_inv"->smooth(.08f,.95f,r)
            else->if(r<.45f)1f-(1f-.333333f)*(r/.45f) else .333333f*(1f-(r-.45f)/.55f).coerceIn(0f,1f)
        }
    }
}
