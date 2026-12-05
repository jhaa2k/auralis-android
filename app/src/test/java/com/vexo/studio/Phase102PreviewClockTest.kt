package com.vexo.studio

import com.vexo.studio.engine.gl.PreviewFrameClock
import org.junit.Assert.*
import org.junit.Test

class Phase102PreviewClockTest{
    @Test fun fifteenFpsDoesNotLoseSimulationTime(){
        val c=PreviewFrameClock()
        var sum=0f
        repeat(15){i->sum+=c.frame(i*1_000_000_000L/15,15)}
        assertEquals(1f,sum,.00001f)
    }
    @Test fun actualCadenceIsIndependentOfTarget(){
        val c=PreviewFrameClock()
        assertEquals(1f/60f,c.frame(0,60),.00001f)
        assertEquals(.04f,c.frame(40_000_000L,60),.00001f)
        assertEquals(.1f,c.frame(240_000_000L,60),.00001f)
    }
    @Test fun idleResumeAndNonMonotonicTimesUseNominalFrame(){
        val c=PreviewFrameClock()
        c.frame(0,30)
        assertEquals(1f/30f,c.frame(2_000_000_000L,30),.00001f)
        assertEquals(1f/30f,c.frame(1_000_000_000L,30),.00001f)
        c.reset()
        assertEquals(1f/15f,c.frame(20_000_000_000L,15),.00001f)
    }
}
