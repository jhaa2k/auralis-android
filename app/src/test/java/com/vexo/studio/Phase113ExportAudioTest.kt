package com.vexo.studio
import com.vexo.studio.export.*
import org.junit.Assert.*
import org.junit.Test
class Phase113ExportAudioTest{
    @Test fun validAacTimelineAndCodecPadding(){
        val audit=ExportAudioAudit(1_000_000L,44100)
        for(i in 0..43)audit.record(i*1024L*1_000_000L/44100)
        assertTrue(audit.report(),audit.complete())
    }
    @Test fun missingDuplicateAndDiscontinuousAudioRejected(){
        val short=ExportAudioAudit(1_000_000L,48000)
        for(i in 0..10)short.record(i*1024L*1_000_000L/48000)
        assertFalse(short.complete())
        val gap=ExportAudioAudit(1_000_000L,48000)
        for(i in 0..46)if(i !in 15..20)gap.record(i*1024L*1_000_000L/48000)
        assertFalse(gap.complete())
        val dup=ExportAudioAudit(1_000_000L,48000)
        for(i in 0..46){val t=i*1024L*1_000_000L/48000;dup.record(t);if(i==15)dup.record(t)}
        assertFalse(dup.complete())
    }
    @Test fun trimRejectsReversedAndUnknownDurations(){
        assertEquals(500_000L to 1_500_000L,ExportClock.trimRange(2_000_000L,500,1500))
        assertEquals(500_000L to 2_000_000L,ExportClock.trimRange(2_000_000L,500,0))
        assertTrue(runCatching{ExportClock.trimRange(0L,0,0)}.isFailure)
        assertTrue(runCatching{ExportClock.trimRange(2_000_000L,1500,500)}.isFailure)
    }
}
