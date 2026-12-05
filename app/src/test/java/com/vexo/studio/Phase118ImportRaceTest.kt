package com.vexo.studio

import com.vexo.studio.ui.PresetImportGate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase118ImportRaceTest {
    @Test fun latestImportWinsEvenIfOlderRequestFinishesLast() {
        val gate = PresetImportGate()
        val older = gate.begin()
        val latest = gate.begin()
        assertFalse(gate.accepts(older, "project-a", "project-a"))
        assertTrue(gate.accepts(latest, "project-a", "project-a"))
    }

    @Test fun projectSwitchRejectsLateImport() {
        val gate = PresetImportGate()
        val token = gate.begin()
        assertFalse(gate.accepts(token, "project-a", "project-b"))
        gate.invalidate()
        assertFalse(gate.accepts(token, "project-a", "project-a"))
    }

    @Test fun manualPresetSelectionInvalidatesInFlightRequest() {
        val gate = PresetImportGate()
        val token = gate.begin()
        gate.invalidate()
        assertFalse(gate.accepts(token, "project-a", "project-a"))
        val next = gate.begin()
        assertTrue(gate.accepts(next, "project-a", "project-a"))
    }
}
