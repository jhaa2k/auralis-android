package com.vexo.studio

import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.GLES20
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vexo.studio.engine.gl.RenderSceneSnapshot
import com.vexo.studio.engine.gl.TrackMetadataSnapshot
import com.vexo.studio.engine.gl.VexoGlRenderer
import com.vexo.studio.model.*
import java.nio.ByteBuffer
import java.util.zip.CRC32
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CreativeLayerEffectsDeviceTest {
    @Test fun allSixEditableEffectsChangeRealRenderedPixelsInPreviewAndExport() {
        val width = 144
        val height = 96
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val source = LayerNode(
            LayerType.SHAPE,
            LayerCommon(name = "Asymmetric source", posX = .43f, posY = .4f, rotationDeg = 21f),
            LayerConfig.Shape(kind = ShapeKind.POLYGON, sides = 5, radius = .31f, fillColorArgb = 0xFFE37142.toInt(), gradientEndArgb = 0xFF017988.toInt())
        )
        val project = VexoProject(compositions = listOf(CompositionNode(layers = listOf(source))))
        val pixels = ByteBuffer.allocateDirect(width * height * 4)
        val bytes = ByteArray(pixels.capacity())
        val display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        assertTrue(EGL14.eglInitialize(display, IntArray(1), 0, IntArray(1), 0))
        var context = EGL14.EGL_NO_CONTEXT
        var surface = EGL14.EGL_NO_SURFACE
        try {
            val configs = arrayOfNulls<EGLConfig>(1)
            val count = IntArray(1)
            assertTrue(EGL14.eglChooseConfig(display, intArrayOf(
                EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT, EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_NONE
            ), 0, configs, 0, 1, count, 0))
            val config = checkNotNull(configs[0])
            context = EGL14.eglCreateContext(display, config, EGL14.EGL_NO_CONTEXT, intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE), 0)
            surface = EGL14.eglCreatePbufferSurface(display, config, intArrayOf(EGL14.EGL_WIDTH, width, EGL14.EGL_HEIGHT, height, EGL14.EGL_NONE), 0)
            assertTrue(EGL14.eglMakeCurrent(display, surface, surface, context))
            for (isExport in listOf(false, true)) {
                val renderer = VexoGlRenderer(ctx, isExportRenderer = isExport, highResolutionTextures = false)
                renderer.initGlResources()
                try {
                    fun render(p: VexoProject): Long {
                        renderer.renderScene(RenderSceneSnapshot(p, emptyMap(), TrackMetadataSnapshot(positionMs = 780L), true, .78f, .78f), 1f/30f, width, height)
                        pixels.position(0)
                        GLES20.glReadPixels(0, 0, width, height, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, pixels)
                        assertEquals(GLES20.GL_NO_ERROR, GLES20.glGetError())
                        pixels.position(0)
                        pixels.get(bytes)
                        return CRC32().apply { update(bytes) }.value
                    }
                    val hashes = CreativeLayerEffect.entries.map { effect ->
                        val (styled, layer) = checkNotNull(effect.apply(project, 0, source.common.id))
                        val image = layer.config as LayerConfig.Image
                        val neutralLayer = layer.copy(config = image.copy(creative = image.creative.copy(amount = 0f)))
                        val neutral = styled.copy(compositions = styled.compositions.map {
                            if (it.index == 0) it.copy(layers = listOf(neutralLayer)) else it
                        })
                        val rendered = render(styled)
                        assertNotEquals("${effect.label} should alter the routed layer in export=$isExport", render(neutral), rendered)
                        rendered
                    }
                    assertEquals("Effects should produce different pixels in export=$isExport", 6, hashes.toSet().size)
                } finally {
                    renderer.releaseGlResources()
                }
            }
        } finally {
            EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
            if (surface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, surface)
            if (context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context)
            EGL14.eglTerminate(display)
            EGL14.eglReleaseThread()
        }
    }
}
