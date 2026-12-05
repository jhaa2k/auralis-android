package com.vexo.studio

import com.vexo.studio.data.TransientStudioFiles
import com.vexo.studio.data.TransientStudioFiles.Kind
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import org.junit.Assert.*
import org.junit.Assume.assumeNoException
import org.junit.Test

class TransientStudioFilesTest {
    private val now = System.currentTimeMillis()
    private val dayMs = TimeUnit.DAYS.toMillis(1)
    private val staleMs = now - dayMs * 2

    @Test fun videoCleanupOnlyRemovesOldManagedMp4AndPcm() = freshDirectory { root ->
        val oldVideo = root.file("vexo_export_149.mp4", staleMs)
        val oldPcm = root.file("vexo_export_149.pcm", staleMs)
        val recentVideo = root.file("vexo_export_150.mp4", now)
        val uncertain = root.file("vexo_export_152.pcm", 0L)
        val userFile = root.file("vexo_export_my_mix.mp4", staleMs)
        val archive = root.file("vixo_stage_151.zip", staleMs)
        val directory = root.resolve("vexo_export_153.mp4").apply { mkdir() }
        directory.file("contents.mp4", staleMs)
        val nestedDir = root.resolve("subdirectory").apply { mkdir() }
        val nested = nestedDir.file("vexo_export_154.mp4", staleMs)

        TransientStudioFiles.prune(root, Kind.VIDEO, now)

        assertFalse(oldVideo.exists())
        assertFalse(oldPcm.exists())
        assertTrue(recentVideo.exists())
        assertTrue(uncertain.exists())
        assertTrue(userFile.exists())
        assertTrue(archive.exists())
        assertTrue(directory.exists())
        assertTrue(nested.exists())
    }

    @Test fun oldLookingActiveFilesAreProtectedUntilClose() = freshDirectory { root ->
        val export = TransientStudioFiles.create(root, Kind.VIDEO)
        val pcm = requireNotNull(export.companion)
        assertTrue(Kind.VIDEO.owns(export.primary.name))
        assertTrue(export.primary.setLastModified(staleMs))
        pcm.writeText("working")
        assertTrue(pcm.setLastModified(staleMs))

        TransientStudioFiles.prune(root, Kind.VIDEO, now)

        assertTrue(export.primary.exists())
        assertTrue(pcm.exists())
        export.close()
        export.close()
        assertFalse(export.primary.exists())
        assertFalse(pcm.exists())
    }

    @Test fun archiveAndPresetCleanupNeverRemovesSavedFormats() = freshDirectory { root ->
        val archive = root.file("vixo_stage_171.zip", staleMs)
        val preset = root.file("preset_172.partial", staleMs)
        val savedPreset = root.file("preset_172.vex", staleMs)
        val savedProject = root.file("project.vexo", staleMs)
        val recent = root.file("vixo_stage_173.zip", now - dayMs + 60_000L)
        TransientStudioFiles.prune(root, Kind.ARCHIVE, now)
        assertFalse(archive.exists())
        assertTrue(preset.exists())
        assertTrue(recent.exists())
        TransientStudioFiles.prune(root, Kind.PRESET, now)
        assertFalse(preset.exists())
        assertTrue(savedPreset.exists())
        assertTrue(savedProject.exists())
    }

    @Test fun aManagedLookingSymlinkIsNotFollowed() = freshDirectory { root ->
        val target = root.file("saved-project.vexo", staleMs)
        val link = root.resolve("vixo_stage_110.zip").toPath()
        try {
            Files.createSymbolicLink(link, target.toPath())
        } catch (error: Exception) {
            assumeNoException(error) // Some machines restrict symlink creation.
        }
        TransientStudioFiles.prune(root, Kind.ARCHIVE, now)
        assertTrue(Files.isSymbolicLink(link))
        assertTrue(target.exists())
    }

    private fun File.file(name: String, modified: Long) = resolve(name).apply {
        writeText(name)
        check(setLastModified(modified))
    }

    private fun freshDirectory(block: (File) -> Unit) {
        val root = Files.createTempDirectory("vexo-transient-test").toFile()
        try { block(root) } finally { root.deleteRecursively() }
    }
}
