package com.vexo.studio.engine.scene

import com.vexo.studio.model.*
import com.vexo.studio.engine.gl.ShapeGeometry
import com.vexo.studio.engine.gl.SpectrumGeometry
import kotlin.math.*

/** Shared mesh for preview and export. Rings have a true empty center;
 * dashes follow perimeter distance rather than resetting at every vertex. */
object ShapeCreativeMesh {
    private data class P(val x:Float,val y:Float){
        operator fun plus(o:P)=P(x+o.x,y+o.y)
        operator fun minus(o:P)=P(x-o.x,y-o.y)
        operator fun times(t:Float)=P(x*t,y*t)
        fun length()=hypot(x,y)
    }
    private fun f(v:Float,d:Float,lo:Float,hi:Float)=(v.takeIf{it.isFinite()}?:d).coerceIn(lo,hi)
    fun phase(c:LayerConfig.Shape,ms:Long):Float{
        val t=f(c.borderDashPhase,0f,0f,1f)+ms.coerceAtLeast(0)/1000.0*f(c.borderDashSpeed,0f,-4f,4f)
        return (t-floor(t)).toFloat()
    }
    // 192 contour points, at most 64 extra dash intervals; generous fixed bound.
    const val MAX_VERTICES=8192
    fun emit(c:LayerConfig.Shape,w:Int,h:Int,ms:Long,vertex:(Float,Float,Int)->Unit){
        if(w<=0||h<=0)return
        val center=P(w*.5f,h*.5f)
        val r=minOf(w,h)*f(c.radius,.32f,.005f,.8f)
        val aspect=f(c.aspect,1f,.1f,4f)
        val stroke=f(c.strokeWidth,3f,0f,32f)
        val geom=c.creativeGeometry
        val ring=geom==ShapeCreativeGeometry.RING||geom==ShapeCreativeGeometry.ARC
        val open=geom==ShapeCreativeGeometry.ARC
        val line=geom==ShapeCreativeGeometry.LEGACY&&c.kind==ShapeKind.LINE
        val angle=f(c.gradientAngle,0f,-180f,180f)*PI.toFloat()/180f
        val alpha=f(c.fillOpacity,1f,0f,1f)
        fun p(x:Float,y:Float)=P(x*aspect,y)
        fun color(col:Int)=(((col ushr 24)*alpha).roundToInt() shl 24) or (col and 0xFFFFFF)
        fun fill(pt:P):Int{
            val t=when(c.fillMode){
                ShapeFillMode.SOLID->0f
                ShapeFillMode.LINEAR->(.5f+(pt.x*cos(angle)+pt.y*sin(angle))/(2f*r*maxOf(1f,aspect))).coerceIn(0f,1f)
                ShapeFillMode.RADIAL->if(ring)(pt.length()/r).coerceIn(0f,1f) else if(pt.x==0f&&pt.y==0f)0f else 1f
            }
            return color(MeasureEvaluator.blendArgb(c.fillColorArgb,c.gradientEndArgb,t))
        }
        fun v(pt:P,col:Int)=vertex(center.x+pt.x,center.y+pt.y,col)
        fun tri(a:P,b:P,d:P,ca:Int,cb:Int=ca,cd:Int=ca){v(a,ca);v(b,cb);v(d,cd)}
        fun quad(a:P,b:P,d:P,e:P,ca:Int,cb:Int=ca,cd:Int=ca,ce:Int=cb){tri(a,b,d,ca,cb,cd);tri(d,b,e,cd,cb,ce)}
        val outer:List<P> = when{
            line->listOf(p(-r,0f),p(r,0f))
            geom==ShapeCreativeGeometry.LEGACY&&c.kind==ShapeKind.RECTANGLE->ShapeGeometry.roundedSquare(r*.70710678f,f(c.cornerRadius,0f,0f,.5f)).map{p(it.first,it.second)}
            else->{
                val n=when(geom){
                    ShapeCreativeGeometry.RING,ShapeCreativeGeometry.ARC,ShapeCreativeGeometry.FLOWER->SpectrumGeometry.quarterSegments(r)*4
                    ShapeCreativeGeometry.GEAR->c.sides.coerceIn(3,24)*4
                    ShapeCreativeGeometry.DIAMOND->4
                    ShapeCreativeGeometry.LEGACY->when(c.kind){
                        ShapeKind.ELLIPSE->SpectrumGeometry.quarterSegments(r)*4
                        ShapeKind.STAR->c.sides.coerceIn(4,16)*2
                        else->c.sides.coerceIn(3,24)
                    }
                }
                List(if(open)n+1 else n){i->
                    val a=i.toFloat()/n*(if(open)f(c.arcSweep,270f,5f,359f)/180f*PI.toFloat() else 2f*PI.toFloat())
                    val k=when{
                        geom==ShapeCreativeGeometry.FLOWER->.68f+.32f*cos(a*c.sides.coerceIn(3,12))
                        geom==ShapeCreativeGeometry.GEAR->if(i%4 in 1..2)1f else f(c.starInnerRatio,.48f,.2f,.95f)
                        geom==ShapeCreativeGeometry.LEGACY&&c.kind==ShapeKind.STAR&&i%2==1->f(c.starInnerRatio,.48f,.05f,.99f)
                        else->1f
                    }
                    p(cos(a)*r*k,sin(a)*r*k)
                }
            }
        }
        val zero=P(0f,0f)
        val inner=if(ring)outer.map{it*f(c.innerRadius,.7f,.05f,.95f)}else emptyList()
        val edges=if(open||line)outer.lastIndex else outer.size
        if(!line&&alpha>0f&&((c.fillColorArgb ushr 24)!=0||(c.gradientEndArgb ushr 24)!=0)){
            for(i in 0 until edges){
                val j=(i+1)%outer.size
                val a=outer[i];val b=outer[j]
                if(ring){val d=inner[i];val e=inner[j];quad(a,b,d,e,fill(a),fill(b),fill(d),fill(e))}
                else tri(zero,a,b,fill(zero),fill(a),fill(b))
            }
        }
        if(stroke<=0f)return
        val contours=if(ring)listOf(outer,inner)else listOf(outer)
        val coverage=f(c.borderDashCoverage,1f,.05f,1f)
        val count=c.borderDashCount.coerceIn(1,64)
        val shift=phase(c,ms)
        fun strokePath(points:List<P>,closed:Boolean,inward:Boolean,centered:Boolean=false){
            val n=if(closed)points.size else points.lastIndex
            val lengths=FloatArray(n){i->(points[(i+1)%points.size]-points[i]).length()}
            val total=lengths.sum().coerceAtLeast(.0001f)
            var distance=0f
            fun edge(a:P,b:P,ai:P,bi:P,t0:Float,t1:Float){
                val p0=a+(b-a)*t0;val p1=a+(b-a)*t1
                val q0=ai+(bi-ai)*t0;val q1=ai+(bi-ai)*t1
                quad(p0,p1,q0,q1,c.strokeColorArgb)
            }
            for(i in 0 until n){
                var a=points[i];var b=points[(i+1)%points.size]
                val len=lengths[i]
                if(len<=.0001f)continue
                fun inset(q:P):P{
                    val d=q.length().coerceAtLeast(1f)
                    val factor=if(inward)(1f-stroke/d).coerceAtLeast(0f)else 1f+stroke/d
                    return q*factor
                }
                val ai:P;val bi:P
                if(centered){
                    val delta=b-a;val normal=P(-delta.y/len,delta.x/len)*(stroke*.5f)
                    ai=a-normal;bi=b-normal;a+=normal;b+=normal
                }else{ai=inset(a);bi=inset(b)}
                if(coverage>=.999f)edge(a,b,ai,bi,0f,1f)
                else{
                    val from=distance/total*count+shift;val to=(distance+len)/total*count+shift
                    for(k in floor(from).toInt()..floor(to).toInt()){
                        val lo=maxOf(from,k.toFloat());val hi=minOf(to,k+coverage)
                        if(hi>lo)edge(a,b,ai,bi,(lo-from)/(to-from),(hi-from)/(to-from))
                    }
                }
                distance+=len
            }
        }
        contours.forEachIndexed{i,points->strokePath(points,!open&&!line,i==0,line)}
        if(open){
            strokePath(listOf(outer.first(),inner.first()),false,true,true)
            strokePath(listOf(outer.last(),inner.last()),false,true,true)
        }
    }
    fun resetBorder(c:LayerConfig.Shape)=c.copy(borderDashCount=12,borderDashCoverage=1f,borderDashSpeed=0f,borderDashPhase=0f)
}
