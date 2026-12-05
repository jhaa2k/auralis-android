package com.vexo.studio.engine.gl

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.RadialGradient
import android.graphics.Shader
import com.vexo.studio.engine.scene.ParticleShapeSelection
import com.vexo.studio.model.ParticleShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** A single antialiased, premultiplied white sprite atlas. Tint, alpha,
 * mirroring and velocity still use the existing batched particle renderer. */
object ParticleShapeAtlas {
    const val KEY="internalres:particle_shape_atlas"
    val uv=ParticleShapeSelection.shapes.indices.map(ParticleShapeSelection::uv)
    fun create():Bitmap{
        val bitmap=Bitmap.createBitmap(ParticleShapeSelection.WIDTH,ParticleShapeSelection.HEIGHT,Bitmap.Config.ARGB_8888)
        val canvas=Canvas(bitmap)
        val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=android.graphics.Color.WHITE;style=Paint.Style.FILL;strokeCap=Paint.Cap.ROUND}
        fun polygon(points:Int,outer:Float,inner:Float=outer):Path{
            val p=Path()
            val n=if(inner==outer)points else points*2
            for(i in 0 until n){
                val a=-PI/2+2*PI*i/n
                val r=if(i%2==0||inner==outer)outer else inner
                val x=(cos(a)*r).toFloat();val y=(sin(a)*r).toFloat()
                if(i==0)p.moveTo(x,y)else p.lineTo(x,y)
            }
            p.close();return p
        }
        fun path(vararg xy:Float):Path{
            val p=Path();p.moveTo(xy[0],xy[1]);for(i in 2 until xy.size step 2)p.lineTo(xy[i],xy[i+1]);p.close();return p
        }
        for((i,shape) in ParticleShapeSelection.shapes.withIndex()){
            canvas.save()
            canvas.translate((i % ParticleShapeSelection.COLUMNS + .5f) * ParticleShapeSelection.CELL,
                (i / ParticleShapeSelection.COLUMNS + .5f) * ParticleShapeSelection.CELL)
            paint.style=Paint.Style.FILL
            when(shape){
                ParticleShape.CIRCLE->canvas.drawCircle(0f,0f,52f,paint)
                ParticleShape.RING->{paint.style=Paint.Style.STROKE;paint.strokeWidth=13f;canvas.drawCircle(0f,0f,43f,paint)}
                ParticleShape.SQUARE->canvas.drawRect(-48f,-48f,48f,48f,paint)
                ParticleShape.ROUNDED_SQUARE->canvas.drawRoundRect(RectF(-49f,-49f,49f,49f),21f,21f,paint)
                ParticleShape.DIAMOND->canvas.drawPath(polygon(4,54f),paint)
                ParticleShape.TRIANGLE->canvas.drawPath(polygon(3,55f),paint)
                ParticleShape.PENTAGON->canvas.drawPath(polygon(5,54f),paint)
                ParticleShape.HEXAGON->canvas.drawPath(polygon(6,54f),paint)
                ParticleShape.STAR->canvas.drawPath(polygon(5,55f,23f),paint)
                ParticleShape.HEART->{val p=Path();p.moveTo(0f,47f);p.cubicTo(-9f,34f,-55f,3f,-51f,-24f);p.cubicTo(-47f,-55f,-12f,-57f,0f,-29f);p.cubicTo(12f,-57f,47f,-55f,51f,-24f);p.cubicTo(55f,3f,9f,34f,0f,47f);p.close();canvas.drawPath(p,paint)}
                ParticleShape.CROSS->canvas.drawPath(path(-16f,-51f,16f,-51f,16f,-16f,51f,-16f,51f,16f,16f,16f,16f,51f,-16f,51f,-16f,16f,-51f,16f,-51f,-16f,-16f,-16f),paint)
                ParticleShape.CRESCENT->{val p=Path();p.addCircle(0f,0f,51f,Path.Direction.CW);val cut=Path();cut.addCircle(23f,-13f,46f,Path.Direction.CW);p.op(cut,Path.Op.DIFFERENCE);canvas.drawPath(p,paint)}
                ParticleShape.LIGHTNING->canvas.drawPath(path(8f,-54f,-43f,7f,-6f,7f,-16f,54f,43f,-12f,5f,-12f),paint)
                ParticleShape.SPARKLE->canvas.drawPath(polygon(4,54f,12f),paint)
                ParticleShape.FLOWER->{for(j in 0 until 6){val a=j*PI/3;canvas.drawCircle((cos(a)*29).toFloat(),(sin(a)*29).toFloat(),22f,paint)};canvas.drawCircle(0f,0f,22f,paint)}
                ParticleShape.SNOWFLAKE->{paint.style=Paint.Style.STROKE;paint.strokeWidth=6f;repeat(6){canvas.save();canvas.rotate(it*60f);canvas.drawLine(0f,0f,0f,-52f,paint);canvas.drawLine(0f,-30f,-14f,-42f,paint);canvas.drawLine(0f,-30f,14f,-42f,paint);canvas.restore()}}
                ParticleShape.SOFT_CIRCLE -> {
                    paint.shader = RadialGradient(0f, 0f, 54f,
                        intArrayOf(android.graphics.Color.WHITE, 0xCCFFFFFF.toInt(), 0x00FFFFFF),
                        floatArrayOf(0f, .4f, 1f), Shader.TileMode.CLAMP)
                    canvas.drawCircle(0f, 0f, 54f, paint)
                    paint.shader = null
                }
                ParticleShape.LINE -> canvas.drawRoundRect(RectF(-53f, -6f, 53f, 6f), 6f, 6f, paint)
                ParticleShape.CHEVRON -> canvas.drawPath(path(-49f, 23f, 0f, -30f, 49f, 23f, 34f, 30f, 0f, -7f, -34f, 30f), paint)
                ParticleShape.TEARDROP -> {
                    val drop = Path().apply {
                        moveTo(0f, -54f)
                        cubicTo(-18f, -22f, -39f, -6f, -39f, 16f)
                        cubicTo(-39f, 64f, 39f, 64f, 39f, 16f)
                        cubicTo(39f, -6f, 18f, -22f, 0f, -54f)
                        close()
                    }
                    canvas.drawPath(drop, paint)
                }
                ParticleShape.TEXTURE, ParticleShape.RANDOM, ParticleShape.RANDOM_ALL -> Unit
            }
            canvas.restore()
        }
        return bitmap
    }
}
