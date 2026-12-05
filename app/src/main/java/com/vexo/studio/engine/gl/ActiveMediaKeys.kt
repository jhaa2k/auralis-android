package com.vexo.studio.engine.gl

import com.vexo.studio.model.ImageSourceType
import com.vexo.studio.model.LayerConfig
import com.vexo.studio.model.LayerNode

/** Exact playback identity; URI alone is insufficient for different speed/offset layers. */
object ActiveMediaKeys {
    data class Usage(val videoKeys:Set<String>,val videoUris:Set<String>,val imageUris:Set<String>,val staticKeys:Set<String> = emptySet())
    fun videoKey(c:LayerConfig.Image):String?{
        val uri=c.customUri?.takeIf{it.isNotBlank()}?:return null
        return uri+"|"+c.videoTextureLimit.coerceIn(256,1920)+"|"+c.videoLoop+"|"+c.videoSpeed+"|"+c.videoOffsetMs+"|"+c.videoSampleFps
    }
    fun from(layers:List<LayerNode>):Usage{
        val keys=linkedSetOf<String>();val videos=linkedSetOf<String>();val images=linkedSetOf<String>();val static=linkedSetOf<String>()
        fun add(s:String?){if(s!=null&&(s.startsWith("content://")||s.startsWith("file://")||s.startsWith("internalres:")))static.add(s)}
        for(l in layers){
            if(!l.common.visible)continue
            when(val cfg=l.config){
                is LayerConfig.Image->{add(cfg.maskImage);if(cfg.sourceType==ImageSourceType.INTERNAL)add(cfg.internalRes)}
                is LayerConfig.Particles->add(cfg.customImage)
                is LayerConfig.BlurEffect->add(cfg.maskImage)
                else->Unit
            }
            val c=l.config as? LayerConfig.Image?:continue
            if(c.sourceType!=ImageSourceType.IMPORTED)continue
            val uri=c.customUri?.takeIf{it.isNotBlank()}?:continue
            if(c.videoEnabled){videoKey(c)?.let{keys.add(it)};videos.add(uri)}else {images.add(uri);add(uri)}
        }
        return Usage(keys,videos,images,static)
    }
}
