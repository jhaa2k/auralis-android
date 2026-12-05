package com.vexo.studio
import com.vexo.studio.data.TemplateDiagnostics
import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test
class Phase110CatalogAuditTest{
    @Test fun everyPresetHasValidBindingsAndFiniteSpectrumMesh(){
        val all=StudioSceneCatalog.all()
        assertEquals(70,all.size)
        for(p in all){
            val report=TemplateDiagnostics.inspect(p)
            assertTrue(p.name+": "+report.issues,report.issues.isEmpty())
            assertTrue(p.name,report.unsupportedElements==0)
            for(comp in SceneGraph.resolveOutput(p,0).order)for(layer in comp.layers){
                val c=layer.config as? LayerConfig.Bars?:continue
                val provider=p.audioProviders.first{it.index==c.audioProviderIndex}
                for(t in listOf(.12f,.38f)){
                    val s=PresetPreviewData.sample(provider,t)
                    val cfg=DynamicSpectrum.evaluate(c,s,(t*1000).toLong())
                    val values=SpectrumCreativeControls.resample(cfg,if(cfg.signedWaveform)s.waveform else s.bars)
                    var vertices=0
                    SpectrumStudioMesh.emit(cfg,values,null,256,144){x,y,_->
                        assertTrue(p.name,x.isFinite()&&y.isFinite());vertices++
                    }
                    assertTrue(p.name,vertices>0&&vertices%3==0)
                }
            }
        }
    }
    @Test fun nativeCatalogUsesNewAudioResponse(){
        val all=StudioSceneCatalog.all()
        assertTrue(all.all{p->p.audioProviders.all{it.onsetMode==AudioOnsetMode.SPECTRAL_FLUX}})
        val bars=all.flatMap{it.compositions}.flatMap{it.layers}.mapNotNull{it.config as? LayerConfig.Bars}
        assertTrue(bars.any{it.spectrumSampling==SpectrumSampling.PEAK})
        assertTrue(bars.any{it.spectrumSampling==SpectrumSampling.RMS})
    }
}
