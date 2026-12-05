package com.vexo.studio.data

/** .vex is the preset suffix and .vexo is the project suffix.
 * Decoding remains content-based, including older .vixo archives and supported Avee imports.
 */
object VixoFileName {
    const val EXTENSION = ".vex"
    fun create(raw:String):String = withExtension(raw,EXTENSION,"Vexo Project")
    fun project(raw:String):String = withExtension(raw,".vexo","Vexo Project")
    private fun withExtension(raw:String,extension:String,fallback:String):String {
        var name=raw.trim()
        for(ext in listOf(".vexo",".vixo",".vix",".vex",".viz")){
            if(name.endsWith(ext,ignoreCase=true)){name=name.dropLast(ext.length);break}
        }
        name=name.map{c->if(c.isISOControl()||c in "/\\:*?\"<>|") '_' else c}.joinToString("").trim().trim('.')
        while(name.toByteArray(Charsets.UTF_8).size>200){
            name=name.substring(0,name.length-Character.charCount(name.codePointBefore(name.length)))
        }
        return name.ifBlank{fallback}+extension
    }
}
