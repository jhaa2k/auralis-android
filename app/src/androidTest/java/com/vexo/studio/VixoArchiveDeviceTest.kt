package com.vexo.studio
import android.content.ContextWrapper
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vexo.studio.data.*
import com.vexo.studio.model.*
import java.io.*
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VixoArchiveDeviceTest{
    private fun withFiles(action:(android.content.Context,File)->Unit){
        val base=InstrumentationRegistry.getInstrumentation().targetContext
        val dir=File(base.cacheDir,"vixo-test-"+UUID.randomUUID()).apply{mkdirs()}
        val isolated=object:ContextWrapper(base){override fun getFilesDir():File=dir}
        try{action(isolated,dir)}finally{dir.deleteRecursively()}
    }
    @Test fun nativeRoundTripRelinksSharedMediaAndKeepsAdvancedProperties()=withFiles{context,dir->
        val bytes=byteArrayOf(1,2,3,4,5)
        val source=File(dir,"sample.bin").apply{writeBytes(bytes)}
        val uri=Uri.fromFile(source).toString()
        val image=LayerNode(LayerType.IMAGE,LayerCommon(),LayerConfig.Image(sourceType=ImageSourceType.IMPORTED,customUri=uri,maskImage=uri))
        val bars=LayerNode(LayerType.BARS,LayerCommon(),LayerConfig.Bars(spectrumSampling=SpectrumSampling.PEAK,reactiveHeight=.8f))
        val particles=LayerNode(LayerType.PARTICLES,LayerCommon(),LayerConfig.Particles(boundaryMode=ParticleBoundaryMode.BOUNCE,customImage=uri))
        val p=VexoProject(audioUri=uri,compositions=listOf(CompositionNode(index=0,layers=listOf(image,bars,particles))))
        val packed=ByteArrayOutputStream().also{VexArchive.write(context,p,it)}.toByteArray()
        source.delete()
        val q=VexArchive.read(context,ByteArrayInputStream(packed),"Recovered")
        val layers=q.compositions.first().layers
        val cfg=layers[0].config as LayerConfig.Image
        val restored=checkNotNull(q.audioUri)
        assertEquals(restored,cfg.customUri);assertEquals(restored,cfg.maskImage)
        assertEquals(restored,(layers[2].config as LayerConfig.Particles).customImage)
        assertArrayEquals(bytes,File(checkNotNull(Uri.parse(restored).path)).readBytes())
        assertEquals(bars,layers[1])
        assertEquals(ParticleBoundaryMode.BOUNCE,(layers[2].config as LayerConfig.Particles).boundaryMode)
        assertNotEquals(uri,restored)
    }
    @Test fun savedPresetLibrarySurvivesRestartAndKeepsMedia()=withFiles{context,dir->
        val source=File(dir,"media.bin").apply{writeBytes(byteArrayOf(5,4,3,2,1))}
        val uri=Uri.fromFile(source).toString()
        val p=VexoProject(name="My Custom Preset",audioUri=uri,
            compositions=listOf(CompositionNode(index=0,layers=listOf(
                LayerNode(LayerType.IMAGE,LayerCommon(),LayerConfig.Image(sourceType=ImageSourceType.IMPORTED,customUri=uri))
            ))))
        val library=SavedPresetLibrary(context)
        val entry=library.save(p)
        source.delete()
        val reopened=SavedPresetLibrary(context)
        assertEquals(listOf(entry),reopened.list())
        val restored=context.contentResolver.openInputStream(checkNotNull(reopened.uri(entry.id)))!!.use{VexArchive.read(context,it,"Fallback")}
        assertEquals(p.name,restored.name)
        val media=File(checkNotNull(Uri.parse(checkNotNull(restored.audioUri)).path))
        assertArrayEquals(byteArrayOf(5,4,3,2,1),media.readBytes())
        assertTrue(reopened.delete(entry.id))
        assertTrue(reopened.list().isEmpty())
        assertTrue(media.exists())
    }

    @Test fun existingPresetCanBeAddedAndInvalidFileIsNotListed()=withFiles{context,dir->
        val preset=File(dir,"old.vex")
        preset.outputStream().use{VexArchive.write(context,VexoProject(name="Old preset"),it)}
        val library=SavedPresetLibrary(context)
        val added=library.add(Uri.fromFile(preset),"old.vex")
        assertEquals("old",added.name)
        val invalid=File(dir,"invalid.vex").apply{writeText("not an archive")}
        assertTrue(runCatching{library.add(Uri.fromFile(invalid),"invalid.vex")}.isFailure)
        assertEquals(listOf(added),library.list())
        assertTrue(library.delete(added.id))
        assertTrue(preset.exists())
    }

    @Test fun invalidArchiveCleansExtractedFiles()=withFiles{context,dir->
        val p=VexoProject(audioUri="asset:unresolved")
        val out=ByteArrayOutputStream()
        ZipOutputStream(out).use{zip->
            zip.putNextEntry(ZipEntry("project.json"));zip.write(NativeVexCodec.encode(p).toByteArray());zip.closeEntry()
            zip.putNextEntry(ZipEntry("assets/media_0"));zip.write(byteArrayOf(1,2,3));zip.closeEntry()
        }
        assertTrue(runCatching{VexArchive.read(context,ByteArrayInputStream(out.toByteArray()),"Invalid")}.isFailure)
        assertTrue(File(dir,"vex_media").listFiles().orEmpty().isEmpty())
    }
}
