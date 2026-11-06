package thread_local.mono

import org.rustlang.core.option.Option_Refi32
 

object Mono_132 {
    fun `get$132510163cb0f5fd$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long): Option_Refi32? {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var0 = var0.projectStructField(
        "thread_local/cached/CachedThreadLocal_i32", "inner", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
        )
        return thread_local.mono.Mono_d5c.`get$d5c2989ec7628894`(var0)
    }
    
    fun `get$132510163cb0f5fd`(var0: org.rustlang.runtime.Pointer): Option_Refi32? {
        return thread_local.mono.Mono_132.`get$132510163cb0f5fd$relative`(var0, 0L, 0L)
    }
}
