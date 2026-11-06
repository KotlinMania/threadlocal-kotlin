package thread_local.mono

object Mono_311 {
    fun `get_or_default$311576e6b87bd0f5$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long): org.rustlang.runtime.Pointer? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        return thread_local.mono.Mono_5ef.`get_or$5ef977f5c7fc3cbb`(var0)
    }
    
    fun `get_or_default$311576e6b87bd0f5`(var0: org.rustlang.runtime.Pointer?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_311.`get_or_default$311576e6b87bd0f5$relative`(var0, 0L, 0L)
    }
}
