package com.vexo.studio.export

/** Integer clocks avoid accumulated rounding and floating-point sample drift. */
object ExportClock {
    fun trimRange(durationUs:Long,startMs:Long,endMs:Long):Pair<Long,Long>{
        require(durationUs>0){"Audio duration unavailable"}
        require(startMs in 0L..86_400_000L&&endMs in 0L..86_400_000L){"Trim timestamps must be within 24 hours"}
        require(endMs==0L||endMs>startMs){"Trim end must be after start"}
        val start=startMs*1000L
        val end=if(endMs==0L)durationUs else minOf(durationUs,endMs*1000L)
        require(end>start&&end-start<=86_400_000_000L){"Invalid audio trim range or duration exceeds 24 hours"}
        return start to end
    }
    fun frameTimeNs(frame: Long, fps: Int): Long = frame * 1_000_000_000L / fps
    fun sampleAtFrame(frame: Long, sampleRate: Int, fps: Int): Long = frame * sampleRate / fps
    fun sampleTimeUs(samples: Long, sampleRate: Int): Long = samples * 1_000_000L / sampleRate
    fun frameCount(durationUs: Long, fps: Int): Int =
        ((durationUs * fps + 999_999L) / 1_000_000L).coerceIn(1L, Int.MAX_VALUE.toLong()).toInt()
}
