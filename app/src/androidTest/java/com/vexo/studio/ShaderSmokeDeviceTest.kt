package com.vexo.studio

import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vexo.studio.engine.gl.GlShaderProgram
import com.vexo.studio.engine.gl.VexoShaders
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Actual driver compilation/linking, rather than source-string assertions. */
@RunWith(AndroidJUnit4::class)
class ShaderSmokeDeviceTest{
    @Test fun effectProgramsCompileAndExposeRequiredUniforms(){
        val display=EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        assertNotEquals(EGL14.EGL_NO_DISPLAY,display)
        assertTrue(EGL14.eglInitialize(display,IntArray(1),0,IntArray(1),0))
        var context=EGL14.EGL_NO_CONTEXT
        var surface=EGL14.EGL_NO_SURFACE
        try{
            val configs=arrayOfNulls<EGLConfig>(1)
            val count=IntArray(1)
            val attrs=intArrayOf(EGL14.EGL_SURFACE_TYPE,EGL14.EGL_PBUFFER_BIT,
                EGL14.EGL_RENDERABLE_TYPE,EGL14.EGL_OPENGL_ES2_BIT,
                EGL14.EGL_RED_SIZE,8,EGL14.EGL_GREEN_SIZE,8,EGL14.EGL_BLUE_SIZE,8,EGL14.EGL_ALPHA_SIZE,8,EGL14.EGL_NONE)
            assertTrue(EGL14.eglChooseConfig(display,attrs,0,configs,0,1,count,0))
            assertTrue(count[0]>0)
            val config=checkNotNull(configs[0])
            context=EGL14.eglCreateContext(display,config,EGL14.EGL_NO_CONTEXT,intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION,2,EGL14.EGL_NONE),0)
            assertNotEquals(EGL14.EGL_NO_CONTEXT,context)
            surface=EGL14.eglCreatePbufferSurface(display,config,intArrayOf(EGL14.EGL_WIDTH,32,EGL14.EGL_HEIGHT,32,EGL14.EGL_NONE),0)
            assertNotEquals(EGL14.EGL_NO_SURFACE,surface)
            assertTrue(EGL14.eglMakeCurrent(display,surface,surface,context))
            val cases=listOf(
                Triple(VexoShaders.TEXTURE_VERTEX,VexoShaders.IMAGE_FRAGMENT,listOf("uMaskControls","uMaskViewport")),
                Triple(VexoShaders.TEXTURE_VERTEX,VexoShaders.BLUR_FRAGMENT,listOf("uBloomExtraction","uBloom","uBlurEdgeMode")),
                Triple(VexoShaders.TEXTURE_VERTEX,VexoShaders.MOTION_FRAGMENT,listOf("uMotionPivot","uSampleCount","uExposureMode","uEdgeMode")),
                Triple(VexoShaders.TEXTURE_VERTEX,VexoShaders.RGB_SPLIT_FRAGMENT,listOf("uChannelDisplacement","uEdgeMode","uMix")),
                Triple(VexoShaders.TEXTURE_VERTEX,VexoShaders.MIRROR_FRAGMENT,listOf("uRepeat","uFlip")),
                Triple(VexoShaders.PARTICLE_VERTEX,VexoShaders.PARTICLE_FRAGMENT,listOf("uMvp")),
                Triple(VexoShaders.COLOR_VERTEX,VexoShaders.COLOR_FRAGMENT,listOf("uOpacity"))
            )
            for((vertex,fragment,uniforms) in cases){
                val program=GlShaderProgram(vertex,fragment)
                try{
                    assertTrue(program.programId!=0)
                    for(name in uniforms)assertTrue("Missing active uniform: $name",program.uniform(name)>=0)
                }finally{program.release()}
            }
            verifyBlurPixels()
            verifyMultiplyPixels()
        }finally{
            EGL14.eglMakeCurrent(display,EGL14.EGL_NO_SURFACE,EGL14.EGL_NO_SURFACE,EGL14.EGL_NO_CONTEXT)
            if(surface!=EGL14.EGL_NO_SURFACE)EGL14.eglDestroySurface(display,surface)
            if(context!=EGL14.EGL_NO_CONTEXT)EGL14.eglDestroyContext(display,context)
            EGL14.eglTerminate(display)
            EGL14.eglReleaseThread()
        }
    }
    /** Read actual RGBA pixels from the GLES driver, not an approximate CPU implementation. */
    private fun verifyBlurPixels(){
        val size=32
        val program=GlShaderProgram(VexoShaders.TEXTURE_VERTEX,VexoShaders.BLUR_FRAGMENT)
        val ids=IntArray(1)
        GLES20.glGenTextures(1,ids,0)
        val tex=ids[0]
        fun buffer(vararg v:Float)=ByteBuffer.allocateDirect(v.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply{put(v);position(0)}
        val pos=buffer(-1f,-1f,1f,-1f,-1f,1f,1f,1f)
        val uv=buffer(0f,0f,1f,0f,0f,1f,1f,1f)
        try{
            GLES20.glViewport(0,0,size,size)
            GLES20.glDisable(GLES20.GL_BLEND)
            GLES20.glDisable(GLES20.GL_DITHER)
            program.use()
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,tex)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MIN_FILTER,GLES20.GL_NEAREST)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MAG_FILTER,GLES20.GL_NEAREST)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_S,GLES20.GL_CLAMP_TO_EDGE)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_T,GLES20.GL_CLAMP_TO_EDGE)
            fun upload(solid:Boolean){
                val pixels=ByteBuffer.allocateDirect(size*size*4)
                for(y in 0 until size)for(x in 0 until size){
                    val value=if(solid||x==16)255.toByte()else 0.toByte()
                    repeat(4){pixels.put(value)}
                }
                pixels.position(0)
                GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D,0,GLES20.GL_RGBA,size,size,0,GLES20.GL_RGBA,GLES20.GL_UNSIGNED_BYTE,pixels)
            }
            val mvp=FloatArray(16).apply{this[0]=1f;this[5]=1f;this[10]=1f;this[15]=1f}
            GLES20.glUniformMatrix4fv(program.uniform("uMvp"),1,false,mvp,0)
            GLES20.glUniform1i(program.uniform("uTex"),0)
            GLES20.glUniform2f(program.uniform("uDirection"),1f/size,0f)
            GLES20.glUniform1i(program.uniform("uFilterMode"),0)
            GLES20.glUniform2f(program.uniform("uBloom"),0f,.1f)
            val p=program.attrib("aPos");val u=program.attrib("aUv")
            GLES20.glEnableVertexAttribArray(p);GLES20.glEnableVertexAttribArray(u)
            GLES20.glVertexAttribPointer(p,2,GLES20.GL_FLOAT,false,0,pos)
            GLES20.glVertexAttribPointer(u,2,GLES20.GL_FLOAT,false,0,uv)
            fun draw(radius:Float,edge:Int){
                GLES20.glUniform1f(program.uniform("uRadius"),radius)
                GLES20.glUniform1i(program.uniform("uBlurEdgeMode"),edge)
                GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP,0,4)
                assertEquals(GLES20.GL_NO_ERROR,GLES20.glGetError())
            }
            fun red(x:Int):Int{
                val pixels=ByteBuffer.allocateDirect(4)
                GLES20.glReadPixels(x,16,1,1,GLES20.GL_RGBA,GLES20.GL_UNSIGNED_BYTE,pixels)
                return pixels.get(0).toInt() and 255
            }
            upload(false)
            draw(0f,0)
            assertTrue("Zero radius preserves source",red(16)>=250&&red(15)<=2)
            draw(3f,0)
            val center=red(16);val left=red(15);val right=red(17)
            assertTrue("Gaussian spreads impulse",center in 1..249&&left>0&&right>0)
            assertTrue("Gaussian is symmetric",kotlin.math.abs(left-right)<=3)
            upload(true)
            draw(3f,2)
            assertTrue("Clamp retains white at edge",red(0)>=250)
            draw(3f,1)
            assertTrue("Transparent edge loses coverage",red(0) in 1..240)
            assertTrue("Interior retains white",red(16)>=250)
            draw(3f,3)
            assertTrue("Mirror retains white",red(0)>=250)
            GLES20.glDisableVertexAttribArray(p);GLES20.glDisableVertexAttribArray(u)
        }finally{
            GLES20.glDeleteTextures(1,ids,0)
            program.release()
        }
    }

    private fun verifyMultiplyPixels(){
        val pool=com.vexo.studio.engine.gl.FboPool()
        val multiply=com.vexo.studio.engine.gl.MultiplyCompositor(pool)
        val program=GlShaderProgram(VexoShaders.COLOR_VERTEX,VexoShaders.COLOR_FRAGMENT)
        fun floats(vararg v:Float)=ByteBuffer.allocateDirect(v.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply{put(v);position(0)}
        val pos=floats(-1f,-1f,1f,-1f,-1f,1f,1f,1f)
        val colors=floats(*FloatArray(16){i->when(i%4){0->.8f;1->.4f;2->.2f;else->.5f}})
        val mvp=FloatArray(16).apply{this[0]=1f;this[5]=1f;this[10]=1f;this[15]=1f}
        try{
            val target=pool.obtain("test_multiply",32,32)
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,target.fboId)
            GLES20.glViewport(0,0,32,32)
            for(alpha in listOf(0f,.5f,1f)){
                val dest=floatArrayOf(.2f*alpha,.6f*alpha,.8f*alpha,alpha)
                GLES20.glClearColor(dest[0],dest[1],dest[2],alpha)
                GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
                program.use()
                GLES20.glUniformMatrix4fv(program.uniform("uMvp"),1,false,mvp,0)
                GLES20.glUniform1f(program.uniform("uOpacity"),1f)
                val p=program.attrib("aPos");val c=program.attrib("aColor")
                pos.position(0);colors.position(0)
                GLES20.glEnableVertexAttribArray(p);GLES20.glEnableVertexAttribArray(c)
                GLES20.glVertexAttribPointer(p,2,GLES20.GL_FLOAT,false,0,pos)
                GLES20.glVertexAttribPointer(c,4,GLES20.GL_FLOAT,false,0,colors)
                GLES20.glEnable(GLES20.GL_BLEND)
                multiply.draw(GLES20.GL_TRIANGLE_STRIP,4)
                GLES20.glDisableVertexAttribArray(p);GLES20.glDisableVertexAttribArray(c)
                val pixel=ByteBuffer.allocateDirect(4)
                GLES20.glReadPixels(16,16,1,1,GLES20.GL_RGBA,GLES20.GL_UNSIGNED_BYTE,pixel)
                val src=floatArrayOf(.4f,.2f,.1f)
                for(k in 0..2){
                    val expected=src[k]*dest[k]+src[k]*(1f-alpha)+dest[k]*.5f
                    assertEquals("Multiply RGB channel $k, backdrop alpha $alpha",expected,(pixel.get(k).toInt() and 255)/255f,.015f)
                }
                assertEquals(.5f+alpha*.5f,(pixel.get(3).toInt() and 255)/255f,.015f)
                assertEquals(GLES20.GL_NO_ERROR,GLES20.glGetError())
            }
        }finally{
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,0)
            GLES20.glDisable(GLES20.GL_BLEND)
            multiply.release();program.release();pool.releaseAll()
        }
    }

}
