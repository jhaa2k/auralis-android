package com.vexo.studio.engine.scene
import com.vexo.studio.model.BloomExtraction
import com.vexo.studio.model.MaskMode

/** CPU reference for the GLES coverage/extraction contract, used by unit tests. */
object EffectMaskMath{
    fun coverage(r:Float,g:Float,b:Float,a:Float,mode:MaskMode,strength:Float=1f,contrast:Float=1f):Float{
        val alpha=EffectPropertyTools.finite(a,0f,0f,1f)
        val light=r*.299f+g*.587f+b*.114f
        val raw=when(mode){
            MaskMode.TRANSPARENCY->alpha
            MaskMode.TRANSPARENCY_AND_BLACKS->minOf(alpha,light)
            MaskMode.TRANSPARENCY_AND_WHITES->maxOf(0f,alpha-light)
            MaskMode.INVERTED_TRANSPARENCY->1f-alpha
        }
        val c=EffectPropertyTools.finite((raw-.5f)*EffectPropertyTools.finite(contrast,1f,.25f,8f)+.5f,0f,0f,1f)
        return 1f+(c-1f)*EffectPropertyTools.finite(strength,1f,0f,1f)
    }
    fun brightness(r:Float,g:Float,b:Float,a:Float,mode:BloomExtraction):Float=when(mode){
        BloomExtraction.LUMINANCE->r*.2126f+g*.7152f+b*.0722f
        BloomExtraction.MAX_CHANNEL->maxOf(r,g,b)
        BloomExtraction.ALPHA->a
    }
}
