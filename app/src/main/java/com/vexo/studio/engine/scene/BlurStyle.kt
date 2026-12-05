package com.vexo.studio.engine.scene
import com.vexo.studio.model.*
enum class BlurStyle(val label:String){
    SOFT_FOCUS("SOFT FOCUS"), NEON_BLOOM("NEON BLOOM"), DREAM_HAZE("DREAM HAZE"), LIGHT_STREAK("LIGHT STREAK"), ZOOM_RUSH("ZOOM RUSH"), CHROMATIC_HALO("CHROMATIC HALO"), AURORA_GLOW("AURORA GLOW"), ANAMORPHIC_FLARE("ANAMORPHIC FLARE"), SPIN_VORTEX("SPIN VORTEX");
    fun apply(c:LayerConfig.BlurEffect):LayerConfig.BlurEffect{
        val b=EffectPropertyTools.resetGlow(c).copy(filterMode=BlurFilterMode.GAUSSIAN,blurQuality=BlurQuality.HIGH,blurEdgeMode=EffectEdgeMode.AUTO,blurAngleDeg=0f,blurCrossAxis=1f,radialStrength=.12f,radialCenterX=.5f,radialCenterY=.5f,bloomThreshold=0f,bloomKnee=.1f,bloomIntensity=1f,bloomExtraction=BloomExtraction.LUMINANCE,layer1Scale=1f,layer1ColorArgb=0xFFFFFFFF.toInt(),layer2Scale=0f,layer3Scale=0f,showUnblurredContent=false,showUnblurredContentUnder=false,glowBlendMode=BlendMode.PRE_MUL_ALPHA)
        return when(this){
            SOFT_FOCUS->b.copy(blurRadius=4f,blurMultiplier=3f)
            NEON_BLOOM->b.copy(blurRadius=5f,blurMultiplier=3.5f,bloomThreshold=.38f,bloomExtraction=BloomExtraction.MAX_CHANNEL,bloomIntensity=1.8f,showUnblurredContentUnder=true,glowBlendMode=BlendMode.ADD)
            DREAM_HAZE->b.copy(blurRadius=10f,blurMultiplier=4f,bloomIntensity=.75f,showUnblurredContentUnder=true,glowBlendMode=BlendMode.SCREEN)
            LIGHT_STREAK->b.copy(blurRadius=7f,blurMultiplier=3f,blurCrossAxis=.08f,blurAngleDeg=30f,showUnblurredContentUnder=true,glowBlendMode=BlendMode.ADD)
            ZOOM_RUSH->b.copy(filterMode=BlurFilterMode.RADIAL_ZOOM,radialStrength=.16f,blurRadius=2f,blurMultiplier=3.5f,showUnblurredContentUnder=true,glowBlendMode=BlendMode.SCREEN,bloomIntensity=.8f)
            CHROMATIC_HALO->b.copy(blurRadius=6f,blurMultiplier=3f,bloomThreshold=.25f,bloomExtraction=BloomExtraction.MAX_CHANNEL,bloomIntensity=1.25f,layer1ColorArgb=0xFF82D9FF.toInt(),layer2Scale=1.08f,layer2ColorArgb=0x99FF66BC.toInt(),showUnblurredContentUnder=true,glowBlendMode=BlendMode.ADD)
            AURORA_GLOW->b.copy(blurRadius=12f,blurMultiplier=4f,bloomIntensity=.8f,layer1ColorArgb=0xAA79FFD0.toInt(),layer2Scale=1.15f,layer2ColorArgb=0x88648EFF.toInt(),layer3Scale=1.3f,layer3ColorArgb=0x557D55FF.toInt(),showUnblurredContentUnder=true,glowBlendMode=BlendMode.SCREEN)
            ANAMORPHIC_FLARE->b.copy(blurRadius=12f,blurMultiplier=4f,blurCrossAxis=.035f,bloomThreshold=.5f,bloomIntensity=1.5f,layer1ColorArgb=0xFF7AAEFF.toInt(),showUnblurredContentUnder=true,glowBlendMode=BlendMode.ADD)
            SPIN_VORTEX->b.copy(filterMode=BlurFilterMode.RADIAL_SPIN,radialStrength=.09f,blurRadius=2f,blurMultiplier=3.5f,showUnblurredContentUnder=true,glowBlendMode=BlendMode.SCREEN,bloomIntensity=.8f)
        }
    }
}
