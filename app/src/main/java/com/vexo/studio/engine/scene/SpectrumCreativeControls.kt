package com.vexo.studio.engine.scene

import com.vexo.studio.engine.audio.SpectrumDynamics
import com.vexo.studio.engine.gl.SpectrumGeometry
import com.vexo.studio.model.LayerConfig
import com.vexo.studio.model.SpectrumSampling
import kotlin.math.sqrt
import kotlin.math.abs
import kotlin.math.floor

object SpectrumCreativeControls {
    fun wrap(v:Double):Float=if(v.isFinite())(v-floor(v)).toFloat()else 0f
    /** Preserve legacy non-cycling height/amplitude colors, animate cyclic modes. */
    fun gradient(c:LayerConfig.Bars,value:Float):Float{
        val v=value.takeIf{it.isFinite()}?.coerceIn(0f,1f)?:0f
        if(!c.gradientCycle)return v
        val phase=wrap(v.toDouble()*c.gradientRepeats.coerceIn(1,8)+c.colorBlendOffset)
        return 1f-abs(2f*phase-1f)
    }
    fun resample(c:LayerConfig.Bars,input:FloatArray):FloatArray{
        if(c.signedWaveform&&c.preserveWavePeaks&&c.barCount>0&&input.isNotEmpty()&&c.barCount!=input.size)
            return FloatArray(c.barCount.coerceIn(1,512)).also{SpectrumDynamics.resampleWaveform(input,it)}
        return resampleSpectrum(input,c.barCount,if(c.signedWaveform)SpectrumSampling.LINEAR else c.spectrumSampling)
    }
    /** Aggregate contiguous bins when reducing resolution, rather than skipping narrow peaks.
     * Upsampling remains linear so new bars do not fabricate spectral detail. */
    fun resampleSpectrum(input:FloatArray,requested:Int,mode:SpectrumSampling):FloatArray{
        if(requested<=0||requested>=input.size||mode==SpectrumSampling.LINEAR)
            return SpectrumGeometry.resample(input,requested)
        val n=requested.coerceIn(1,512)
        return FloatArray(n){i->
            val first=(i.toLong()*input.size/n).toInt()
            val end=((i+1L)*input.size/n).toInt()
            var peak=0f;var sum=0.0
            for(j in first until end){
                val v=input[j].takeIf{it.isFinite()}?.coerceAtLeast(0f)?:0f
                peak=maxOf(peak,v);sum+=v.toDouble()*v
            }
            if(mode==SpectrumSampling.PEAK)peak else sqrt(sum/(end-first).coerceAtLeast(1)).toFloat()
        }
    }
    fun limitCurve(value:Float,a:Float,b:Float,enabled:Boolean):Float=
        if(enabled)value.coerceIn(minOf(a,b),maxOf(a,b))else value
    fun resetWave(c:LayerConfig.Bars)=c.copy(curveSubdivisions=1,waveCurveTension=.5f,waveSmoothJoins=true,
        waveLineGap=2.5f,waveRibbonWidth=1f,waveDashRatio=1f,waveDashCount=12,waveDashPhase=0f,waveDashSpeed=0f,preserveWavePeaks=false,limitWaveOvershoot=false)
    fun resetDynamics(c:LayerConfig.Bars)=c.copy(gradientSpeed=0f,gradientCycle=false,reactiveStroke=0f,reactiveColorMix=0f,reactiveHeight=0f,spectrumSampling=SpectrumSampling.LINEAR)
}
