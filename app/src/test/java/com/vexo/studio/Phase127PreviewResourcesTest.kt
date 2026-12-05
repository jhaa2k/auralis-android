package com.vexo.studio

import com.vexo.studio.engine.gl.PreviewResourcePolicy
import org.junit.Assert.*
import org.junit.Test

class Phase127PreviewResourcesTest {
    @Test fun lowMemoryDevicesCaptureSmallerBackdropsLessOften() {
        assertEquals(320, PreviewResourcePolicy.glassCaptureLimit(true))
        assertEquals(480, PreviewResourcePolicy.glassCaptureLimit(false))
        assertEquals(650L, PreviewResourcePolicy.glassIntervalMs(true))
        assertEquals(300L, PreviewResourcePolicy.glassIntervalMs(false))
    }

    @Test fun outstandingFrameRequestIsNotRepeatedAtEveryTick() {
        assertFalse(PreviewResourcePolicy.shouldRequestFrame(12L,12L,16_666_667L))
        assertFalse(PreviewResourcePolicy.shouldRequestFrame(12L,12L,249_999_999L))
    }

    @Test fun completedFrameAllowsNextRequestImmediately() {
        assertTrue(PreviewResourcePolicy.shouldRequestFrame(13L,12L,1L))
        assertTrue(PreviewResourcePolicy.shouldRequestFrame(0L,-1L,0L))
    }

    @Test fun lostRenderRequestCanRecover() {
        assertTrue(PreviewResourcePolicy.shouldRequestFrame(12L,12L,250_000_000L))
    }
}
