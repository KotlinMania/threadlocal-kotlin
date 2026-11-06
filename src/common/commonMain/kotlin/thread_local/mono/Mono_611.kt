package thread_local.mono

import org.rustlang.core.mono.Mono_69b
 import org.rustlang.core.option.Option_MutRefi32
 import org.rustlang.core.option.Option_MutRefthread_local_Entry_i32
 

object Mono_611 {
    fun `next$6115c36bbed499d1$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long): Option_MutRefi32 {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        val var5: org.rustlang.runtime.Pointer? = var0.projectStructField("thread_local/IterMut_i32", "raw", 8L, 32L, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6")
        var0 = var0
        val var6: String = "thread_local/IterMut_i32"
        var var11: thread_local.IterMut_i32 = var0.getObjectAs(var6) as thread_local.IterMut_i32
        var11 = var11
        val var13: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.materializeRelative(var11.thread_local, var11.`thread_local$rcj$elementOffset`, var11.`thread_local$rcj$byteOffset`)
        val var14: Option_MutRefthread_local_Entry_i32? = thread_local.mono.Mono_7c6.`next_mut$7c6fe8fa3b86e509`(var5, var13)
        val var15: Option_MutRefthread_local_Entry_i32? = var14
        val var10: thread_local.Closure_eb645039637dbe3e = thread_local.Closure_eb645039637dbe3e()
        return Mono_69b.`map$69bfea5ed2480ac9`(var15, var10)
    }
    
    fun `next$6115c36bbed499d1`(var0: org.rustlang.runtime.Pointer): Option_MutRefi32 {
        return thread_local.mono.Mono_611.`next$6115c36bbed499d1$relative`(var0, 0L, 0L)
    }
}
