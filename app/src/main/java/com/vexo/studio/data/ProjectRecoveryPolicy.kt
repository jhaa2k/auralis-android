package com.vexo.studio.data

import java.io.ByteArrayOutputStream
import java.io.InputStream
import com.vexo.studio.model.VexoProject

internal object ProjectRecoveryPolicy {
    fun readBounded(input:InputStream,maxBytes:Int):ByteArray {
        require(maxBytes>0)
        val out=ByteArrayOutputStream(minOf(maxBytes,8192))
        val buffer=ByteArray(8192)
        var total=0
        while(true){
            val n=input.read(buffer,0,minOf(buffer.size,(maxBytes-total).coerceAtLeast(1)))
            if(n<0)break
            if(n==0){
                val single=input.read()
                if(single<0)break
                require(total<maxBytes){"Project too large"}
                out.write(single);total++
            }else{
                require(n<=maxBytes-total){"Project too large"}
                out.write(buffer,0,n);total+=n
            }
        }
        return out.toByteArray()
    }

    /** A crash between primary save and autosave update must not restore an older draft. */
    fun activeVersion(activeId:String?,draft:VexoProject?,saved:VexoProject?):VexoProject? {
        val d=draft?.takeIf{it.id==activeId}
        val s=saved?.takeIf{it.id==activeId}
        return when{
            d==null->s
            s==null->d
            d.updatedAtMs>=s.updatedAtMs->d
            else->s
        }
    }
}
