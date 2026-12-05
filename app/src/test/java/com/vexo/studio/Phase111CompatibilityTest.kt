package com.vexo.studio
import com.vexo.studio.data.*
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test
class Phase111CompatibilityTest{
    @Test fun alternateProviderTypeAndFlatElementOrderPreserved(){
        val raw="""[{"v":"AudioProvider"},{"objType":"Image"},{"objType":"FutureElement"},{"objType":"Shape"},{"objType":"AppLogo"}]"""
        val p=AveeJsonCodec.importFromText(raw)
        assertEquals(listOf(LayerType.IMAGE,LayerType.SHAPE,LayerType.TEXT),p.compositions.first().layers.map{it.type})
        assertEquals(mapOf(1 to 0),p.compositions.first().providerElementPositions)
        assertTrue(2 in p.compositions.first().preservedElements)
        val q=AveeJsonCodec.importFromText(AveeJsonCodec.exportAveeScene(p))
        assertEquals(p.compositions.first().layers.map{it.type},q.compositions.first().layers.map{it.type})
        assertEquals(p.compositions.first().preservedElements,q.compositions.first().preservedElements)
    }
    @Test fun caseInsensitiveExactPathDisambiguatesLegacyAssets(){
        val names=setOf("media/Art.PNG","other/art.png")
        assertEquals("media/Art.PNG",LegacyAssetReferences.match("local:MEDIA/art.png",names))
        assertNull(LegacyAssetReferences.match("local:art.png",names))
        assertNull(LegacyAssetReferences.match("local:../art.png",names))
    }
    @Test fun particleAndCameraReferencesAreDiagnosed(){
        val l=LayerNode(LayerType.PARTICLES,LayerCommon(),LayerConfig.Particles(burstProvider=9,reactiveSize=.5f))
        val p=VexoProject(canvas=CanvasConfig(camera=ProjectCamera(enabled=true,providerIndex=8)),compositions=listOf(CompositionNode(index=0,layers=listOf(l))))
        assertEquals(2,TemplateDiagnostics.inspect(p).issues.count{it.code=="MISSING_PROVIDER"})
    }
}
