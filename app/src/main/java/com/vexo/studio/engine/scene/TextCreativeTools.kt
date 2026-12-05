package com.vexo.studio.engine.scene

import com.vexo.studio.model.*
import java.util.Locale
import kotlin.math.*

data class TextMotionFrame(val scale:Float=1f,val x:Float=0f,val y:Float=0f,val alpha:Float=1f,val reveal:Float=1f)

object TextCreativeTools{
    fun finite(v:Float,d:Float,lo:Float,hi:Float)=(v.takeIf{it.isFinite()}?:d).coerceIn(lo,hi)
    fun display(text:String,mode:TextCase):String=when(mode){
        TextCase.ORIGINAL->text
        TextCase.UPPERCASE->text.uppercase(Locale.ROOT)
        TextCase.LOWERCASE->text.lowercase(Locale.ROOT)
    }
    fun fitScale(maxWidth:Float,blockHeight:Float,availableWidth:Float,availableHeight:Float):Float{
        val x=if(maxWidth>0f&&maxWidth.isFinite())availableWidth/maxWidth else 1f
        val y=if(blockHeight>0f&&blockHeight.isFinite())availableHeight/blockHeight else 1f
        return finite(minOf(x,y),1f,.001f,1f)
    }
    fun motion(c:LayerConfig.Text,positionMs:Long,reactive:Float):TextMotionFrame{
        val p=CreativeGeometry.animationProgress(positionMs,finite(c.animationDelay,0f,0f,60f),finite(c.animationDuration,2f,.05f,60f),c.animationLoop)
        val t=when(c.animationEasing){
            TextEasing.LINEAR->p
            TextEasing.EASE_IN->p*p
            TextEasing.EASE_OUT->1f-(1f-p)*(1f-p)
            TextEasing.EASE_IN_OUT->p*p*(3f-2f*p)
        }
        val a=finite(c.animationAmount,.2f,0f,1f)
        val r=finite(reactive,0f,-10f,10f)
        return when(c.animation){
            TextMotion.NONE->TextMotionFrame()
            TextMotion.FADE->TextMotionFrame(alpha=t)
            TextMotion.SLIDE->TextMotionFrame(x=-(1f-t)*a)
            TextMotion.PULSE->TextMotionFrame(scale=1f+sin(t*2f*PI.toFloat())*a)
            TextMotion.REVEAL->TextMotionFrame(reveal=t)
            TextMotion.BEAT_SCALE->TextMotionFrame(scale=1f+(r*a).coerceIn(-.75f,2f))
            TextMotion.RISE->TextMotionFrame(y=(1f-t)*a,alpha=t)
            TextMotion.DROP->TextMotionFrame(y=-(1f-t)*a,alpha=t)
            TextMotion.POP->TextMotionFrame(scale=(1f-a*(1f-t)+sin(t*PI.toFloat())*a*.45f).coerceAtLeast(.1f),alpha=t)
            TextMotion.BOUNCE->TextMotionFrame(y=-abs(sin(t*2f*PI.toFloat()))*(1f-t)*a)
            TextMotion.BEAT_FADE->TextMotionFrame(alpha=(1f-a+a*r.coerceIn(0f,1f)).coerceIn(0f,1f))
            TextMotion.BEAT_SLIDE->TextMotionFrame(x=(r*a*.25f).coerceIn(-.5f,.5f))
        }
    }
    fun resetMotion(c:LayerConfig.Text)=c.copy(animation=TextMotion.NONE,animationDuration=2f,animationDelay=0f,animationLoop=true,animationAmount=.2f,animationEasing=TextEasing.LINEAR)
    fun resetPaint(c:LayerConfig.Text)=c.copy(fillOpacity=1f,gradientEnabled=false,gradientEndArgb=0xFFC6F36A.toInt(),gradientAngle=90f,strokeWidth=0f,strokeColorArgb=0xFF000000.toInt(),shadowRadius=4f,shadowColorArgb=0xCC000000.toInt(),shadowOffsetX=0f,shadowOffsetY=2f)
}
enum class TextPaintStyle(val label:String){
    NEON("NEON"), OUTLINE("OUTLINE"), GOLD("GOLD"), SOFT_SHADOW("SOFT SHADOW"), CHROME("CHROME");
    fun apply(c:LayerConfig.Text):LayerConfig.Text{
        val b=TextCreativeTools.resetPaint(c)
        return when(this){
            NEON->b.copy(colorArgb=0xFFD9FFFE.toInt(),shadowRadius=18f,shadowColorArgb=0xFF21D6FF.toInt(),shadowOffsetY=0f,strokeWidth=1f,strokeColorArgb=0xFF57EAFF.toInt())
            OUTLINE->b.copy(fillOpacity=0f,strokeWidth=3f,strokeColorArgb=c.colorArgb,shadowRadius=0f)
            GOLD->b.copy(colorArgb=0xFFFFF0B0.toInt(),gradientEnabled=true,gradientEndArgb=0xFFB67824.toInt(),shadowRadius=5f)
            SOFT_SHADOW->b.copy(shadowRadius=16f,shadowOffsetX=3f,shadowOffsetY=6f,shadowColorArgb=0xAA000000.toInt())
            CHROME->b.copy(colorArgb=0xFFF4F8FF.toInt(),gradientEnabled=true,gradientEndArgb=0xFF7185A7.toInt(),strokeWidth=1f,strokeColorArgb=0xFF303B52.toInt())
        }
    }
}
