package com.vexo.studio
import com.vexo.studio.playback.PlaybackTransition
import org.junit.Assert.*
import org.junit.Test
class Phase112PlaybackTest{
    @Test fun repeatOneDoesNotFadeTowardAnotherTrack(){
        assertFalse(PlaybackTransition.fadeToNext(true,true))
        assertFalse(PlaybackTransition.fadeToNext(false,false))
        assertTrue(PlaybackTransition.fadeToNext(true,false))
        assertEquals(1f,PlaybackTransition.gain(1000,100,5000,PlaybackTransition.fadeToNext(true,true),true),0f)
        assertEquals(.1f,PlaybackTransition.gain(1000,100,5000,true,true),.0001f)
    }
    @Test fun transitionIsNeutralWhenPausedOrDisabled(){
        assertEquals(1f,PlaybackTransition.gain(1000,0,0,true,false),0f)
        assertEquals(1f,PlaybackTransition.gain(0,0,0,true,true),0f)
        assertEquals(.5f,PlaybackTransition.gain(1000,4000,500,true,true),.0001f)
    }
}
