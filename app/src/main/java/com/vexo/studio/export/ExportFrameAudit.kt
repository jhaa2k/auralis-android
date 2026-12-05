package com.vexo.studio.export

import java.util.BitSet
import kotlin.math.abs
import kotlin.math.roundToLong

/** Verify one encoded sample per requested video frame, permitting codec
 * reordering and microsecond/container rounding without accepting dropped frames. */
class ExportFrameAudit(private val expected:Int,private val fps:Int){
    init{require(expected in 1..5_184_000);require(fps in ExportEncoderPolicy.frameRates)}
    private val seen=BitSet(expected)
    private var count=0
    private var duplicate=0
    private var invalid=0
    fun record(ptsUs:Long){
        count++
        if(ptsUs<0L||ptsUs>86_400_000_000L){invalid++;return}
        val index=(ptsUs.toDouble()*fps/1_000_000.0).roundToLong()
        if(index !in 0L until expected.toLong()){invalid++;return}
        val ideal=ExportClock.frameTimeNs(index,fps)/1000L
        // 2 ms covers ordinary MP4 timescale quantization, but is far
        // smaller than half a frame even at 60 FPS.
        if(abs(ptsUs-ideal)>2_000L){invalid++;return}
        val i=index.toInt()
        if(seen[i])duplicate++ else seen.set(i)
    }
    fun complete()=count==expected&&duplicate==0&&invalid==0&&seen.cardinality()==expected
    fun report()="expected $expected frames, found $count samples, ${seen.cardinality()} unique frames, $duplicate duplicate, $invalid invalid timestamps"
}
