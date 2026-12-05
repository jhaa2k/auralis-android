package com.vexo.studio.ui.components

import kotlin.math.round

/** Shared numeric and gesture input policy. Never send NaN/Infinity to the renderer. */
object SliderValuePolicy {
    fun safe(value:Float,min:Float,max:Float,default:Float):Float =
        (value.takeIf{it.isFinite()}?:default.takeIf{it.isFinite()}?:min).coerceIn(min,max)
    fun parse(text:String):Float?=text.trim().replace(',','.').toFloatOrNull()?.takeIf{it.isFinite()}
    fun inputStep(step: Float): Float = when {
        !step.isFinite() || step <= 0f -> .1f
        step >= 1f && step % 1f == 0f -> 1f
        else -> minOf(.1f, step)
    }

    fun format(value: Float, step: Float): String {
        val decimal = value.toString().toBigDecimal().stripTrailingZeros()
        val minimumDecimals = step.toString().toBigDecimal().stripTrailingZeros().scale().coerceAtLeast(0)
        return decimal.setScale(maxOf(decimal.scale(), minimumDecimals, 0)).toPlainString()
    }

    fun nudge(value: Float, step: Float, direction: Int, min: Float, max: Float): Float {
        val decimal = value.toString().toBigDecimal()
        val delta = step.toString().toBigDecimal() * direction.toBigDecimal()
        return (decimal + delta).toFloat().coerceIn(min, max)
    }

    /** The typed value is authoritative, provided it is finite and in range. */
    fun exactInput(text: String, min: Float, max: Float): Float? =
        parse(text)?.takeIf { it in min..max }

    /** Quantize the gesture's offset, not its starting value (which may have been typed). */
    fun relativeDrag(start: Float, offset: Float, step: Float, min: Float, max: Float): Float {
        if (!offset.isFinite() || !step.isFinite() || step <= 0f) return start.coerceIn(min, max)
        val units = round(offset.toDouble() / step.toDouble())
        return (start.toDouble() + units * step).toFloat().coerceIn(min, max)
    }

    fun quantize(raw:Float,min:Float,max:Float,step:Float,default:Float):Float{
        val value=safe(raw,min,max,default)
        if(value==min||value==max||!step.isFinite()||step<=0f)return value
        val units=round((value.toDouble()-min.toDouble())/step.toDouble())
        return (min.toDouble()+units*step).toFloat().coerceIn(min,max)
    }
}
