package com.vexo.studio
import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import com.vexo.studio.data.NativeVexCodec
import org.junit.Assert.*
import org.junit.Test
class Phase89TypographyTest{
    @Test fun motionModesAreFiniteAndPlayheadDeterministic(){
        for(mode in TextMotion.entries){
            val c=LayerConfig.Text(animation=mode,animationAmount=.8f,animationLoop=false)
            val f=TextCreativeTools.motion(c,700,.6f)
            assertEquals(f,TextCreativeTools.motion(c,700,.6f))
            assertTrue(listOf(f.scale,f.x,f.y,f.alpha,f.reveal).all{it.isFinite()})
            assertTrue(f.alpha in 0f..1f)
        }
        val c=LayerConfig.Text(animation=TextMotion.RISE,animationLoop=false)
        assertTrue(TextCreativeTools.motion(c,500,0f).y>0f)
        assertEquals(0f,TextCreativeTools.motion(c,3000,0f).y,0f)
        assertEquals(TextMotionFrame(),TextCreativeTools.motion(LayerConfig.Text(),0,Float.NaN))
    }
    @Test fun fitAndCaseAreNonDestructive(){
        assertEquals(.5f,TextCreativeTools.fitScale(200f,50f,100f,100f),0f)
        assertEquals(.25f,TextCreativeTools.fitScale(80f,400f,100f,100f),0f)
        assertEquals(1f,TextCreativeTools.fitScale(0f,0f,100f,100f),0f)
        assertEquals("TRACK NAME",TextCreativeTools.display("Track Name",TextCase.UPPERCASE))
        assertEquals("track name",TextCreativeTools.display("Track Name",TextCase.LOWERCASE))
    }
    @Test fun paintStylesPreserveContentAndBindings(){
        val c=LayerConfig.Text(text="Song",fontFamily="Inter",fontAssetUri="content://font",animation=TextMotion.POP)
        val styles=TextPaintStyle.entries.map{it.apply(c)}
        assertEquals(5,styles.distinct().size)
        assertTrue(styles.all{it.text==c.text&&it.fontAssetUri==c.fontAssetUri&&it.fontFamily==c.fontFamily&&it.animation==c.animation&&it.animationAudio==c.animationAudio})
        assertEquals(0f,TextPaintStyle.OUTLINE.apply(c).fillOpacity,0f)
        val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(LayerNode(LayerType.TEXT,LayerCommon(),styles.first().copy(autoFit=true,textCase=TextCase.UPPERCASE,animationEasing=TextEasing.EASE_OUT))))))
        assertEquals(p,NativeVexCodec.decode(NativeVexCodec.encode(p)))
    }
}
