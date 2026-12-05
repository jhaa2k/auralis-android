package com.vexo.studio

import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.GLES20
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vexo.studio.engine.gl.*
import com.vexo.studio.engine.scene.PresetPreviewData
import com.vexo.studio.model.CompositionNode
import com.vexo.studio.model.ImageSourceType
import com.vexo.studio.model.LayerCommon
import com.vexo.studio.model.LayerConfig
import com.vexo.studio.model.LayerNode
import com.vexo.studio.model.LayerType
import com.vexo.studio.model.StudioSceneCatalog
import com.vexo.studio.model.SurfacePoint
import com.vexo.studio.model.SurfaceProjection
import com.vexo.studio.model.VexoProject
import java.nio.ByteBuffer
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogRenderDeviceTest{
    @Test fun all70NativePresetsRenderWithoutGlErrors() {
        val w = 256
        val h = 144
        withRenderer(w, h) { r ->
            val pixels=ByteBuffer.allocateDirect(w*h*4)
            val all=StudioSceneCatalog.all()
            assertEquals(70,all.size)
            for(p in all){
                val snapshot=RenderSceneSnapshot(p,p.audioProviders.associate{it.index to PresetPreviewData.sample(it,.12f)},
                    TrackMetadataSnapshot(title="DEMO TRACK",artist="VEXO STUDIO",positionMs=120,durationMs=10000),true,.12f,.12f)
                r.renderScene(snapshot,1f/30f,w,h)
                assertEquals(p.name,GLES20.GL_NO_ERROR,GLES20.glGetError())
                pixels.position(0)
                GLES20.glReadPixels(0,0,w,h,GLES20.GL_RGBA,GLES20.GL_UNSIGNED_BYTE,pixels)
                assertEquals(p.name,GLES20.GL_NO_ERROR,GLES20.glGetError())
                val first=(0..2).map{pixels.get(it).toInt() and 255}
                var varied=false
                for(i in 0 until w*h){
                    if((0..2).any{k->kotlin.math.abs((pixels.get(i*4+k).toInt() and 255)-first[k])>8}){varied=true;break}
                }
                assertTrue(p.name+": flat rendered frame",varied)
            }
        }
    }

    @Test fun projectedCompositionUsesTheCorrectPixelsInBothOrientations() {
        val red = 0xffff0000.toInt()
        val source = LayerNode(LayerType.IMAGE, LayerCommon(),
            LayerConfig.Image(sourceType = ImageSourceType.SOLID_COLOR, keepAspectRatio = false, colorArgb = red, colorToArgb = red))
        val quad = SurfaceProjection(
            SurfacePoint(.21f, .20f), SurfacePoint(.82f, .32f),
            SurfacePoint(.80f, .78f), SurfacePoint(.20f, .86f)
        )
        val routed = LayerNode(LayerType.IMAGE, LayerCommon(surfaceProjection = quad),
            LayerConfig.Image(sourceType = ImageSourceType.COMPOSITION, sourceCompositionIndex = 1, keepAspectRatio = false))
        val project = VexoProject(compositions = listOf(
            CompositionNode(index = 0, layers = listOf(routed)),
            CompositionNode(index = 1, layers = listOf(source))
        ))
        for ((w, h) in listOf(256 to 144, 144 to 256)) {
            withRenderer(w, h) { renderer ->
                val pixels = ByteBuffer.allocateDirect(4)
                fun redAt(nx: Float, ny: Float): Int {
                    pixels.position(0)
                    GLES20.glReadPixels((w * nx).toInt(), h - 1 - (h * ny).toInt(), 1, 1,
                        GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, pixels)
                    return pixels.get(0).toInt() and 255
                }
                repeat(2) { frame ->
                    renderer.renderScene(RenderSceneSnapshot(project, emptyMap(),
                        TrackMetadataSnapshot(positionMs = frame * 33L), true, frame / 30f, frame / 30f),
                        1f / 30f, w, h)
                    assertTrue("Inside projected surface", redAt(.50f, .50f) > 220)
                    assertTrue("Above sloped edge", redAt(.72f, .22f) < 24)
                    assertTrue("Outside projected surface", redAt(.08f, .50f) < 24)
                    assertEquals(GLES20.GL_NO_ERROR, GLES20.glGetError())
                }
            }
        }
    }

    private fun withRenderer(w: Int, h: Int, test: (VexoGlRenderer) -> Unit) {
        val display=EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        assertTrue(EGL14.eglInitialize(display,IntArray(1),0,IntArray(1),0))
        var context=EGL14.EGL_NO_CONTEXT
        var surface=EGL14.EGL_NO_SURFACE
        var renderer:VexoGlRenderer?=null
        try{
            val configs=arrayOfNulls<EGLConfig>(1);val n=IntArray(1)
            val attrs=intArrayOf(EGL14.EGL_SURFACE_TYPE,EGL14.EGL_PBUFFER_BIT,EGL14.EGL_RENDERABLE_TYPE,EGL14.EGL_OPENGL_ES2_BIT,
                EGL14.EGL_RED_SIZE,8,EGL14.EGL_GREEN_SIZE,8,EGL14.EGL_BLUE_SIZE,8,EGL14.EGL_ALPHA_SIZE,8,EGL14.EGL_NONE)
            assertTrue(EGL14.eglChooseConfig(display,attrs,0,configs,0,1,n,0));assertTrue(n[0]>0)
            val config=checkNotNull(configs[0])
            context=EGL14.eglCreateContext(display,config,EGL14.EGL_NO_CONTEXT,intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION,2,EGL14.EGL_NONE),0)
            surface=EGL14.eglCreatePbufferSurface(display,config,intArrayOf(EGL14.EGL_WIDTH,w,EGL14.EGL_HEIGHT,h,EGL14.EGL_NONE),0)
            assertTrue(EGL14.eglMakeCurrent(display,surface,surface,context))
            val r=VexoGlRenderer(InstrumentationRegistry.getInstrumentation().targetContext,isExportRenderer=true,highResolutionTextures=false)
            renderer=r
            r.initGlResources()
            test(r)
        }finally{
            renderer?.releaseGlResources()
            EGL14.eglMakeCurrent(display,EGL14.EGL_NO_SURFACE,EGL14.EGL_NO_SURFACE,EGL14.EGL_NO_CONTEXT)
            if(surface!=EGL14.EGL_NO_SURFACE)EGL14.eglDestroySurface(display,surface)
            if(context!=EGL14.EGL_NO_CONTEXT)EGL14.eglDestroyContext(display,context)
            EGL14.eglTerminate(display);EGL14.eglReleaseThread()
        }
    }
}
