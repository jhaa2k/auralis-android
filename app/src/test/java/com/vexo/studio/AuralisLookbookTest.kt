package com.vexo.studio

import com.vexo.studio.model.AuralisLookbook
import com.vexo.studio.model.LayerConfig
import org.junit.Assert.*
import org.junit.Test

class AuralisLookbookTest {
    @Test fun editionsHaveDistinctRenderedGeometryAndValidLocalProviders() {
        val editions = AuralisLookbook.editions
        assertEquals(5, editions.size)
        assertEquals(5, editions.map { it.project.id }.toSet().size)
        val bars = editions.map { edition ->
            val project = edition.project
            val layers = project.compositions.single().layers
            assertTrue(layers.any { it.config is LayerConfig.Shape })
            assertTrue(layers.any { it.config is LayerConfig.Text })
            val config = layers.single { it.config is LayerConfig.Bars }.config as LayerConfig.Bars
            assertTrue(project.audioProviders.any { it.index == config.audioProviderIndex })
            config
        }
        assertEquals(5, bars.map { it.creativePath to it.creativeStyle }.toSet().size)
    }

    @Test fun newDraftDoesNotReusePresetOrAnotherDraftIdentity() {
        val a = AuralisLookbook.newDraft()
        val b = AuralisLookbook.newDraft()
        assertNotEquals(a.id, b.id)
        assertNotEquals(a.id, AuralisLookbook.editions.first().project.id)
        assertNotEquals(a.compositions.single().id, b.compositions.single().id)
        assertTrue(a.compositions.single().layers.map { it.common.id }
            .intersect(b.compositions.single().layers.map { it.common.id }.toSet()).isEmpty())
    }
}
