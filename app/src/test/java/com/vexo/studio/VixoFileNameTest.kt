package com.vexo.studio
import com.vexo.studio.data.VixoFileName
import org.junit.Assert.*
import org.junit.Test
class VixoFileNameTest{
    @Test fun replacesLegacySuffix(){
        assertEquals("My Project.vex",VixoFileName.create("My Project.VEX"))
        assertEquals("My Project.vex",VixoFileName.create("My Project.vixo"))
        assertEquals("My Project.vex",VixoFileName.create("My Project.vix"))
    }
    @Test fun separatesProjectAndPresetExtensions(){
        assertEquals("Scene.vexo",VixoFileName.project("Scene"))
        assertEquals("Scene.vexo",VixoFileName.project("Scene.vixo"))
        assertEquals("Scene.vexo",VixoFileName.project("Scene.VEXO"))
        assertEquals("Scene.vex",VixoFileName.create("Scene.vexo"))
    }
    @Test fun preservesUnicodeAndRejectsPathSeparators(){
        assertEquals("ସଙ୍ଗୀତ.vex",VixoFileName.create("ସଙ୍ଗୀତ"))
        assertFalse(VixoFileName.create("../project").contains('/'))
        assertEquals("Vexo Project.vex",VixoFileName.create(""))
    }
}
