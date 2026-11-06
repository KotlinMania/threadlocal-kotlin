package thread_local.mono

import org.rustlang.core.option.Option_i32
 

object Mono_e69 {
    fun `next$e69969933e54fd94$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long): Option_i32? {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var0 = var0.projectStructField(
        "thread_local/cached/CachedIntoIter_i32", "inner", 0L, 544L, "thread_local/PointerCodec_thread_local_IntoIter_of_i32_544bytes_956ff529f9"
        )
        return thread_local.mono.Mono_660.`next$660cd2a81887648d`(var0)
    }
    
    fun `next$e69969933e54fd94`(var0: org.rustlang.runtime.Pointer): Option_i32? {
        return thread_local.mono.Mono_e69.`next$e69969933e54fd94$relative`(var0, 0L, 0L)
    }
}
