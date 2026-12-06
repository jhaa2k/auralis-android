package com.vexo.studio

import com.vexo.studio.ui.screens.AuralisInspectorCatalog
import com.vexo.studio.ui.screens.InspectorSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuralisInspectorCatalogTest {
    @Test fun referenceControlsAreDiscoverableInTheirEditableSections() {
        val chapters = mapOf(
            "GENERAL & SPECTRUM" to "sample output count",
            "HZ RANGE & FILTERING" to "frequency shift",
            "RESPONSE & BEAT ENVELOPE" to "beat range lower",
            "Generated album art" to "force generated art",
            "Source & fitting" to "custom image",
            "Mask & chroma key" to "transparency strength",
            "Color & opacity" to "measure saturation",
            "Primary segment" to "height scale",
            "Audio response" to "spectrum softness",
            "Content & typography" to "font size",
            "Size & fading" to "end size z factor",
            "Particle side wave" to "side wave frequency",
            "Texture, mirrors & trails" to "particle image",
            "Blur glow layers" to "glow 3 scale y",
            "Source & compositing" to "blur mask image",
            "Channel colors" to "rgb effect color",
            "Motion trail" to "relative motion",
            "Mirror geometry" to "flip mirror",
        )
        for ((section, query) in chapters) {
            assertTrue("Missing '$query' in $section", AuralisInspectorCatalog.matches(section, query))
        }
        assertFalse(AuralisInspectorCatalog.matches("GENERAL & SPECTRUM", "lower Hz"))
    }

    @Test fun referenceChaptersTakePriorityWithoutRemovingStudioExtensions() {
        assertTrue(AuralisInspectorCatalog.priority("Path & geometry") < AuralisInspectorCatalog.priority("Creative spectrum"))
        assertTrue(AuralisInspectorCatalog.priority("Content & typography") < AuralisInspectorCatalog.priority("Text animation"))
        assertEquals("Creative spectrum", AuralisInspectorCatalog.chapter("Creative spectrum").title)
        assertTrue(InspectorSearch.matches("Creative spectrum", "creative path"))
    }

    @Test fun assetSelectorsUseActualTextureKeysAndFriendlyNames() {
        assertEquals("Composition 3", AuralisInspectorCatalog.assetLabel("composition:3"))
        assertEquals("Imported asset", AuralisInspectorCatalog.assetLabel("content://asset/secret"))
        assertTrue("internalres:particle_blur_inv" in AuralisInspectorCatalog.maskTextures)
        assertTrue("internalres:particle_circle_w_a_64" in AuralisInspectorCatalog.particleTextures)
    }
}
