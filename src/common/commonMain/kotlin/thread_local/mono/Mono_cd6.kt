package thread_local.mono

object Mono_cd6 {
    fun `iter_mut$cd6f40a8479f17b4$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long): thread_local.cached.CachedIterMut_i32 {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var0 = var0.projectStructField(
        "thread_local/cached/CachedThreadLocal_i32", "inner", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
        )
        val var8: thread_local.IterMut_i32 = thread_local.mono.Mono_97a.`iter_mut$97a3aed9ea8876ca`(var0)
        val var9: thread_local.IterMut_i32 = var8
        return thread_local.cached.CachedIterMut_i32(var9)
    }
    
    fun `iter_mut$cd6f40a8479f17b4`(var0: org.rustlang.runtime.Pointer): thread_local.cached.CachedIterMut_i32 {
        return thread_local.mono.Mono_cd6.`iter_mut$cd6f40a8479f17b4$relative`(var0, 0L, 0L)
    }
}
