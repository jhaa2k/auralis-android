package com.vexo.studio

import com.vexo.studio.data.ProjectRecoveryPolicy
import com.vexo.studio.model.VexoTemplates
import java.io.ByteArrayInputStream
import org.junit.Assert.*
import org.junit.Test

class Phase128ProjectRecoveryTest {
    @Test fun boundedReadAcceptsExactLimit() {
        val bytes=ByteArray(8192){(it%251).toByte()}
        assertArrayEquals(bytes,ProjectRecoveryPolicy.readBounded(ByteArrayInputStream(bytes),bytes.size))
    }

    @Test(expected=IllegalArgumentException::class)
    fun boundedReadRejectsOversizedInput() {
        ProjectRecoveryPolicy.readBounded(ByteArrayInputStream(ByteArray(8193)),8192)
    }

    @Test fun interruptedSaveDoesNotRestoreOlderDraft() {
        val saved=VexoTemplates.monochromeStudio().copy(updatedAtMs=200L)
        val old=saved.copy(name="Old draft",updatedAtMs=100L)
        assertEquals(saved,ProjectRecoveryPolicy.activeVersion(saved.id,old,saved))
        val newer=saved.copy(name="New draft",updatedAtMs=300L)
        assertEquals(newer,ProjectRecoveryPolicy.activeVersion(saved.id,newer,saved))
    }

    @Test fun activeDraftCanRecoverWithoutSavedProject() {
        val draft=VexoTemplates.monochromeStudio()
        assertEquals(draft,ProjectRecoveryPolicy.activeVersion(draft.id,draft,null))
        assertNull(ProjectRecoveryPolicy.activeVersion("different",draft,null))
    }
}
