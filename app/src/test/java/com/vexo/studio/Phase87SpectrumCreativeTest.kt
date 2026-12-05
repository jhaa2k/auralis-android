package com.vexo.studio

import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import com.vexo.studio.data.NativeVexCodec
import org.junit.Assert.*
import org.junit.Test

class Phase87SpectrumCreativeTest {
    @Test fun nonPathGradientAnimationChangesColors(){
        val c=LayerConfig.Bars(gradientSpeed=.5f,barGradientMode=SpectrumGradientMode.HEIGHT)
        val a=DynamicSpectrum.evaluate(c,null,0)
        val b=DynamicSpectrum.evaluate(c,null,1000)
        assertNotEquals(SpectrumCreativeControls.gradient(a,.2f),SpectrumCreativeControls.gradient(b,.2f))
        assertEquals(.2f,SpectrumCreativeControls.gradient(c,.2f),0f)
    }
    @Test fun dashMotionUsesPlayheadAndChangesGeometry(){
        val c=LayerConfig.Bars(creativeStyle=CreativeSpectrumStyle.LINE,waveDashRatio=.4f,waveDashCount=7,waveDashSpeed=-.5f,showPeaks=false)
        val a=DynamicSpectrum.evaluate(c,null,0)
        val b=DynamicSpectrum.evaluate(c,null,500)
        assertEquals(.75f,b.waveDashPhase,.0001f)
        fun mesh(v:LayerConfig.Bars):List<Float>{val out=mutableListOf<Float>();SpectrumStudioMesh.emit(v,FloatArray(24){.2f},null,720,720){x,y,_->out.add(x);out.add(y)};return out}
        assertNotEquals(mesh(a),mesh(b))
        assertEquals(b,DynamicSpectrum.evaluate(c,null,500))
    }
    @Test fun optionalWavePeakResamplingPreservesSignedImpulse(){
        val c=LayerConfig.Bars(signedWaveform=true,barCount=2,preserveWavePeaks=true)
        assertArrayEquals(floatArrayOf(-.9f,.8f),SpectrumCreativeControls.resample(c,floatArrayOf(0f,-.9f,.2f,0f,0f,.8f,0f,0f)),.0001f)
    }
    @Test fun resetsRetainProviderAndGeometryAndNativeFormat(){
        val c=LayerConfig.Bars(audioProviderIndex=8,creativeStyle=CreativeSpectrumStyle.HEX_CRYSTAL,waveDashPhase=.3f,waveDashSpeed=1f,preserveWavePeaks=true,gradientSpeed=.5f)
        val r=SpectrumCreativeControls.resetWave(c)
        assertEquals(8,r.audioProviderIndex);assertEquals(c.creativeStyle,r.creativeStyle);assertEquals(0f,r.waveDashSpeed,0f);assertEquals(.5f,r.gradientSpeed,0f)
        val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(LayerNode(LayerType.BARS,LayerCommon(),c)))))
        assertEquals(p,NativeVexCodec.decode(NativeVexCodec.encode(p)))
    }
}
