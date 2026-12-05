package com.vexo.studio

import com.vexo.studio.export.*
import com.vexo.studio.model.*
import com.vexo.studio.data.NativeVexCodec
import org.junit.Assert.*
import org.junit.Test

class Phase94ExportAuditTest{
    @Test fun everySupportedRateAcceptsQuantizedAndReorderedFrames(){
        for(fps in ExportEncoderPolicy.frameRates){
            val count=fps*3
            val a=ExportFrameAudit(count,fps)
            for(i in (0 until count).reversed())a.record(ExportClock.frameTimeNs(i.toLong(),fps)/1000L+900L)
            assertTrue(a.report(),a.complete())
        }
    }
    @Test fun duplicateMissingOrOffGridFramesAreRejected(){
        val duplicate=ExportFrameAudit(3,60)
        duplicate.record(0);duplicate.record(16666);duplicate.record(16666)
        assertFalse(duplicate.complete())
        val missing=ExportFrameAudit(3,60)
        missing.record(0);missing.record(33333)
        assertFalse(missing.complete())
        val offGrid=ExportFrameAudit(3,60)
        offGrid.record(0);offGrid.record(21000);offGrid.record(33333)
        assertFalse(offGrid.complete())
    }
    @Test fun exactRateAndEncoderSettingsPersist(){
        assertEquals(60,ExportEncoderPolicy.requireFrameRate(60))
        assertTrue(runCatching{ExportEncoderPolicy.requireFrameRate(59)}.isFailure)
        val p=VexoProject(exportSettings=ExportSettings(hardwareOnly=true,bitrateMode=ExportBitrateMode.VBR,keyframeIntervalSec=3))
        assertEquals(p,NativeVexCodec.decode(NativeVexCodec.encode(p)))
    }
}
