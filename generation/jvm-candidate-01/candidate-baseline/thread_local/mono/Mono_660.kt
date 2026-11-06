package thread_local.mono

import org.rustlang.core.mono.Mono_0ed
 import org.rustlang.core.option.Option_MutRefthread_local_Entry_i32
 import org.rustlang.core.option.Option_i32
 

object Mono_660 {
    fun `next$660cd2a81887648d$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long): Option_i32 {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        val var5: org.rustlang.runtime.Pointer? = var0.projectStructField("thread_local/IntoIter_i32", "raw", 512L, 32L, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6")
        var0 = var0.projectStructField(
        "thread_local/IntoIter_i32", "thread_local", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
        )
        val var9: Option_MutRefthread_local_Entry_i32? = thread_local.mono.Mono_7c6.`next_mut$7c6fe8fa3b86e509`(var5, var0)
        val var10: Option_MutRefthread_local_Entry_i32? = var9
        val var11: thread_local.Closure_2743e0ba66dc2141 = thread_local.Closure_2743e0ba66dc2141()
        return Mono_0ed.`map$0ed1e32f0524267e`(var10, var11)
    }
    
    fun `next$660cd2a81887648d`(var0: org.rustlang.runtime.Pointer): Option_i32 {
        return thread_local.mono.Mono_660.`next$660cd2a81887648d$relative`(var0, 0L, 0L)
    }
}
