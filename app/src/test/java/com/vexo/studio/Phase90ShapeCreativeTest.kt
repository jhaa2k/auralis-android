package com.vexo.studio
import com.vexo.studio.engine.scene.*
import com.vexo.studio.model.*
import com.vexo.studio.data.NativeVexCodec
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.hypot
class Phase90ShapeCreativeTest {
    private fun mesh(c:LayerConfig.Shape,ms:Long=0):List<Triple<Float,Float,Int>>{
        val a=mutableListOf<Triple<Float,Float,Int>>()
        ShapeCreativeMesh.emit(c,720,1280,ms){x,y,col->a.add(Triple(x,y,col))}
        assertTrue(a.size%3==0&&a.size<=ShapeCreativeMesh.MAX_VERTICES)
        assertTrue(a.all{it.first.isFinite()&&it.second.isFinite()})
        return a
    }
    @Test fun allGeometryModesProduceDistinctMeshes(){
        val all=ShapeCreativeGeometry.entries.map{mesh(LayerConfig.Shape(creativeGeometry=it,strokeWidth=3f))}
        assertTrue(all.all{it.isNotEmpty()})
        assertEquals(all.size,all.distinct().size)
    }
    @Test fun ringHasEmptyCenterAndFillCanBeDisabled(){
        val c=LayerConfig.Shape(creativeGeometry=ShapeCreativeGeometry.RING,innerRadius=.8f,strokeWidth=0f)
        val a=mesh(c)
        assertTrue(a.isNotEmpty()&&a.all{hypot(it.first-360f,it.second-640f)>150f})
        assertTrue(mesh(c.copy(fillOpacity=0f)).isEmpty())
    }
    @Test fun dashedBorderMovesDeterministically(){
        val c=LayerConfig.Shape(creativeGeometry=ShapeCreativeGeometry.GEAR,fillOpacity=0f,borderDashCoverage=.4f,borderDashSpeed=.5f,borderDashCount=17)
        assertNotEquals(mesh(c,0),mesh(c,500))
        assertEquals(mesh(c,500),mesh(c,500))
        assertEquals(.25f,ShapeCreativeMesh.phase(c,500),.0001f)
    }
    @Test fun nativeRoundTripAndIndependentReset(){
        val c=LayerConfig.Shape(creativeGeometry=ShapeCreativeGeometry.ARC,aspect=2f,fillMode=ShapeFillMode.LINEAR,borderDashSpeed=1f)
        assertEquals(c.creativeGeometry,ShapeCreativeMesh.resetBorder(c).creativeGeometry)
        assertEquals(0f,ShapeCreativeMesh.resetBorder(c).borderDashSpeed,0f)
        val p=VexoProject(compositions=listOf(CompositionNode(index=0,layers=listOf(LayerNode(LayerType.SHAPE,LayerCommon(),c)))))
        assertEquals(p,NativeVexCodec.decode(NativeVexCodec.encode(p)))
    }
}
