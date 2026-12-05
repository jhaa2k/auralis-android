package com.vexo.studio
import com.vexo.studio.data.*
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test

class Phase95ArchiveIntegrityTest{
    @Test fun manifestDetectsCorruptionAndMissingEntries(){
        val project=ArchiveIntegrity.bytes("project".toByteArray())
        val media=ArchiveIntegrity.bytes(byteArrayOf(1,2,3))
        val entries=mapOf("project.json" to project,"assets/media_0" to media)
        val text=ArchiveIntegrity.encode(entries)
        ArchiveIntegrity.verify(text,entries)
        assertTrue(runCatching{ArchiveIntegrity.verify(text,entries-"assets/media_0")}.isFailure)
        assertTrue(runCatching{ArchiveIntegrity.verify(text,entries+("assets/media_0" to ArchiveIntegrity.bytes(byteArrayOf(1,2,4))))}.isFailure)
        assertTrue(runCatching{ArchiveIntegrity.verify(text,entries+("assets/media_1" to media))}.isFailure)
    }
    @Test fun sha256KnownVectorAndInvalidPaths(){
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",ArchiveIntegrity.bytes("abc".toByteArray()).sha256)
        assertTrue(runCatching{ArchiveIntegrity.encode(mapOf("project.json" to ArchiveIntegrity.bytes(byteArrayOf(1)),"../bad" to ArchiveIntegrity.bytes(byteArrayOf(2))))}.isFailure)
    }
    @Test fun sharedReplacementRespectsRolesAndLocks(){
        val old="content://old";val new="content://new"
        val image=LayerNode(LayerType.IMAGE,LayerCommon(),LayerConfig.Image(sourceType=ImageSourceType.IMPORTED,customUri=old,maskImage=old))
        val locked=image.copy(common=LayerCommon(locked=true))
        val font=LayerNode(LayerType.TEXT,LayerCommon(),LayerConfig.Text(fontAssetUri=old))
        val p=VexoProject(audioUri=old,compositions=listOf(CompositionNode(index=0,layers=listOf(image,locked,font))))
        val next=ProjectAssets.replaceShared(p,old,new,false,setOf("Image","Image mask"))
        val layers=next.compositions.first().layers
        assertEquals(new,(layers.first().config as LayerConfig.Image).customUri)
        assertEquals(new,(layers.first().config as LayerConfig.Image).maskImage)
        assertEquals(locked,layers[1]);assertEquals(font,layers[2]);assertEquals(old,next.audioUri)
    }
}
