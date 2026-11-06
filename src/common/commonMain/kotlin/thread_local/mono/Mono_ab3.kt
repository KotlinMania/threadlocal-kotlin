package thread_local.mono

object Mono_ab3 {
    fun `get_or_default$ab34643c012fd504$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long): org.rustlang.runtime.Pointer? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        return thread_local.mono.Mono_a22.`get_or$a225181ddc273ad1`(var0)
    }
    
    fun `get_or_default$ab34643c012fd504`(var0: org.rustlang.runtime.Pointer?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_ab3.`get_or_default$ab34643c012fd504$relative`(var0, 0L, 0L)
    }
}
