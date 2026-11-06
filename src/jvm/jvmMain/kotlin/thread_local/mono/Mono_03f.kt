package thread_local.mono

object Mono_03f {
    fun `into_iter$03f0fffac6ad71d2$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long): thread_local.cached.CachedIterMut_i32 {
        var var0: org.rustlang.runtime.Pointer? = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        return thread_local.mono.Mono_cd6.`iter_mut$cd6f40a8479f17b4`(var0)
    }
    
    fun `into_iter$03f0fffac6ad71d2`(var0: org.rustlang.runtime.Pointer?): thread_local.cached.CachedIterMut_i32 {
        return thread_local.mono.Mono_03f.`into_iter$03f0fffac6ad71d2$relative`(var0, 0L, 0L)
    }
}
