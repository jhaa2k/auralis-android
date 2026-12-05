package com.vexo.studio.engine.gl

/** Preview-only work budgets: offline export stays deterministic and unchanged. */
internal object PreviewResourcePolicy {
    fun glassCaptureLimit(lowRam:Boolean):Int = if(lowRam)320 else 480
    fun glassIntervalMs(lowRam:Boolean):Long = if(lowRam)650L else 300L
    fun shouldRequestFrame(serial:Long,lastRequestedSerial:Long,elapsedNs:Long):Boolean =
        serial!=lastRequestedSerial || elapsedNs>=250_000_000L
}
