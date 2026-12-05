package com.vexo.studio.export

/** AAC-LC timestamp audit. Allow encoder priming/padding and MP4 rounding,
 * but reject backwards/duplicate timestamps, large gaps and truncated tails. */
class ExportAudioAudit(private val durationUs:Long,sampleRate:Int){
    init{require(durationUs in 1L..86_400_000_000L);require(sampleRate in 8000..192000)}
    private val packetUs=(1024L*1_000_000L+sampleRate-1)/sampleRate
    private val edgeTolerance=maxOf(100_000L,4*packetUs)
    private val gapTolerance=maxOf(5_000L,packetUs*2+2_000L)
    private var first=-1L
    private var last=-1L
    private var count=0
    private var invalid=0
    fun record(ptsUs:Long){
        if(count==0)first=ptsUs
        else if(ptsUs<=last||ptsUs-last>gapTolerance)invalid++
        if(ptsUs<0L||ptsUs>durationUs+edgeTolerance)invalid++
        last=ptsUs
        count++
    }
    fun complete()=count>0&&invalid==0&&first in 0L..edgeTolerance&&
        last>=maxOf(0L,durationUs-edgeTolerance)&&last<=durationUs+edgeTolerance
    fun report()="samples=$count, first=$first us, last=$last us, expected=$durationUs us, invalid=$invalid"
}
