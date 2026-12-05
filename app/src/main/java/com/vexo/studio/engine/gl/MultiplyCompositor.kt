package com.vexo.studio.engine.gl

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Multiply for premultiplied RGBA: Cs*Cd + Cs*(1-Ad) + Cd*(1-As).
 * Isolate one draw batch with normal source-over, then composite it in two passes.
 * The first preserves backdrop alpha; the second uses that original alpha.
 * No readback, destination-texture sampling or feedback loop.
 */
class MultiplyCompositor(private val pool:FboPool){
    private val shader=GlShaderProgram(
        VexoShaders.TEXTURE_VERTEX,
        """precision mediump float;
        varying vec2 vUv;
        uniform sampler2D uTex;
        void main(){gl_FragColor=texture2D(uTex,vUv);}"""
    )
    private fun floats(vararg v:Float)=ByteBuffer.allocateDirect(v.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply{put(v);position(0)}
    private val positions=floats(-1f,-1f,1f,-1f,-1f,1f,1f,1f)
    private val uvs=floats(0f,0f,1f,0f,0f,1f,1f,1f)
    private val identity=FloatArray(16).apply{this[0]=1f;this[5]=1f;this[10]=1f;this[15]=1f}
    private val viewport=IntArray(4)
    private val temp=IntArray(1)
    private fun get(name:Int):Int{GLES20.glGetIntegerv(name,temp,0);return temp[0]}
    fun draw(mode:Int,count:Int){
        val destination=get(GLES20.GL_FRAMEBUFFER_BINDING)
        val program=get(GLES20.GL_CURRENT_PROGRAM)
        val active=get(GLES20.GL_ACTIVE_TEXTURE)
        GLES20.glGetIntegerv(GLES20.GL_VIEWPORT,viewport,0)
        val w=viewport[2];val h=viewport[3]
        if(w<16||h<16){GLES20.glDrawArrays(mode,0,count);return}
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        val texture=get(GLES20.GL_TEXTURE_BINDING_2D)
        GLES20.glActiveTexture(active)
        try{
            val source=pool.obtain("multiply_source",w,h)
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,source.fboId)
            GLES20.glViewport(0,0,w,h)
            GLES20.glClearColor(0f,0f,0f,0f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
            GLES20.glBlendEquation(GLES20.GL_FUNC_ADD)
            GLES20.glBlendFuncSeparate(GLES20.GL_ONE,GLES20.GL_ONE_MINUS_SRC_ALPHA,GLES20.GL_ONE,GLES20.GL_ONE_MINUS_SRC_ALPHA)
            GLES20.glDrawArrays(mode,0,count)
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,destination)
            GLES20.glViewport(viewport[0],viewport[1],w,h)
            shader.use()
            GLES20.glUniformMatrix4fv(shader.uniform("uMvp"),1,false,identity,0)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,source.textureId)
            GLES20.glUniform1i(shader.uniform("uTex"),0)
            val p=shader.attrib("aPos");val u=shader.attrib("aUv")
            positions.position(0);uvs.position(0)
            GLES20.glEnableVertexAttribArray(p);GLES20.glEnableVertexAttribArray(u)
            GLES20.glVertexAttribPointer(p,2,GLES20.GL_FLOAT,false,0,positions)
            GLES20.glVertexAttribPointer(u,2,GLES20.GL_FLOAT,false,0,uvs)
            GLES20.glBlendFuncSeparate(GLES20.GL_DST_COLOR,GLES20.GL_ONE_MINUS_SRC_ALPHA,GLES20.GL_ZERO,GLES20.GL_ONE)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP,0,4)
            GLES20.glBlendFuncSeparate(GLES20.GL_ONE_MINUS_DST_ALPHA,GLES20.GL_ONE,GLES20.GL_ONE,GLES20.GL_ONE_MINUS_SRC_ALPHA)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP,0,4)
            GLES20.glDisableVertexAttribArray(p);GLES20.glDisableVertexAttribArray(u)
        }finally{
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,destination)
            GLES20.glViewport(viewport[0],viewport[1],w,h)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,texture)
            GLES20.glActiveTexture(active)
            GLES20.glUseProgram(program)
            GLES20.glBlendFuncSeparate(GLES20.GL_DST_COLOR,GLES20.GL_ONE_MINUS_SRC_ALPHA,GLES20.GL_ONE,GLES20.GL_ONE_MINUS_SRC_ALPHA)
        }
    }
    fun release(){shader.release()}
}
