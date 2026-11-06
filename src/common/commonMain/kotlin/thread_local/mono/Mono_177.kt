package thread_local.mono

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize
 

object Mono_177 {
    fun `size_hint$177f3976fa4daa09$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long): Tuple_u64_org_rustlang_core_option_Option_usize {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        val var5: org.rustlang.runtime.Pointer? = var0.projectStructField("thread_local/IntoIter_i32", "raw", 512L, 32L, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6")
        var0 = var0.projectStructField(
        "thread_local/IntoIter_i32", "thread_local", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
        )
        return thread_local.mono.Mono_7d0.`size_hint_frozen$7d03b7d937a08307`(var5, var0)
    }
    
    fun `size_hint$177f3976fa4daa09`(var0: org.rustlang.runtime.Pointer): Tuple_u64_org_rustlang_core_option_Option_usize {
        return thread_local.mono.Mono_177.`size_hint$177f3976fa4daa09$relative`(var0, 0L, 0L)
    }
}
