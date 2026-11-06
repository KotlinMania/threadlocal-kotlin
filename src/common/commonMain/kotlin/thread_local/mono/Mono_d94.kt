package thread_local.mono

import org.rustlang.core.option.Option_MutRefi32
 

object Mono_d94 {
    fun `next$d94f880a067a2500$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long): Option_MutRefi32? {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var0 = var0.projectStructField(
        "thread_local/cached/CachedIterMut_i32", "inner", 0L, 40L, "thread_local/PointerCodec_thread_local_IterMut_of_i32_40bytes_8373888953"
        )
        return thread_local.mono.Mono_611.`next$6115c36bbed499d1`(var0)
    }
    
    fun `next$d94f880a067a2500`(var0: org.rustlang.runtime.Pointer): Option_MutRefi32? {
        return thread_local.mono.Mono_d94.`next$d94f880a067a2500$relative`(var0, 0L, 0L)
    }
}
