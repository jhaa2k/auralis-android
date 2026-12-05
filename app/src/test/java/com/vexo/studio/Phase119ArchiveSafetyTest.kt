package com.vexo.studio

import com.vexo.studio.data.ArchiveIoPolicy
import com.vexo.studio.data.VexArchive
import com.vexo.studio.model.VexoTemplates
import java.nio.file.Files
import org.junit.Assert.*
import org.junit.Test

class Phase119ArchiveSafetyTest {
    @Test fun localReferencesAreNotPortable() {
        assertTrue(ArchiveIoPolicy.isDeviceLocalReference("file:///private/image.png"))
        assertTrue(ArchiveIoPolicy.isDeviceLocalReference("CONTENT://provider/media"))
        assertTrue(ArchiveIoPolicy.isDeviceLocalReference("file:/private/image.png"))
        assertFalse(ArchiveIoPolicy.isDeviceLocalReference("internalres:particle_circle_blur4"))
        assertFalse(ArchiveIoPolicy.isDeviceLocalReference("composition:1"))
    }

    @Test fun unsupportedDestinationsAreRejected() {
        assertTrue(ArchiveIoPolicy.validDestinationScheme("content"))
        assertTrue(ArchiveIoPolicy.validDestinationScheme("file"))
        assertFalse(ArchiveIoPolicy.validDestinationScheme("https"))
        assertFalse(ArchiveIoPolicy.validDestinationScheme(null))
    }

    @Test fun stagedSizeIsCheckedBeforeOpeningDestination() {
        val limit = 256L * 1024 * 1024
        assertFalse(ArchiveIoPolicy.validStagedSize(0, limit))
        assertTrue(ArchiveIoPolicy.validStagedSize(limit, limit))
        assertFalse(ArchiveIoPolicy.validStagedSize(limit + 1024 * 1024 + 1, limit))
    }

    @Test fun integrityManifestCannotHideExtraPayloads() {
        val checked = setOf("project.json", "assets/media_0")
        val expected = checked + setOf("assets/", "integrity.json")
        assertTrue(ArchiveIoPolicy.manifestEntriesAllowed(expected, checked))
        assertFalse(ArchiveIoPolicy.manifestEntriesAllowed(expected + "hidden.bin", checked))
        assertFalse(ArchiveIoPolicy.manifestEntriesAllowed(expected + "images/extra.png", checked))
    }

    @Test fun abandonedImportDeletesOnlyItsOwnMedia() {
        val root = Files.createTempDirectory("vexo-archive-test").toFile()
        try {
            val extracted = root.resolve("abandoned").apply { mkdirs() }
            extracted.resolve("media_0").writeText("abandoned")
            val sibling = root.resolve("retained").apply { mkdirs() }
            sibling.resolve("media_0").writeText("keep")
            val owned = VexArchive.OwnedImport(VexoTemplates.monochromeStudio(), extracted)
            owned.discard()
            owned.discard()
            assertFalse(extracted.exists())
            assertTrue(sibling.resolve("media_0").isFile)
        } finally {
            root.deleteRecursively()
        }
    }
}
