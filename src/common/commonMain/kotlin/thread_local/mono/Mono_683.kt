package thread_local.mono

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize
 

object Mono_683 {
    fun `size_hint$683931d8c61c6d6e$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long): Tuple_u64_org_rustlang_core_option_Option_usize {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        val var5: org.rustlang.runtime.Pointer? = var0.projectStructField("thread_local/IterMut_i32", "raw", 8L, 32L, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6")
        var0 = var0
        val var6: String = "thread_local/IterMut_i32"
        var var10: thread_local.IterMut_i32 = var0.getObjectAs(var6) as thread_local.IterMut_i32
        var10 = var10
        val var12: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.materializeRelative(var10.thread_local, var10.`thread_local$rcj$elementOffset`, var10.`thread_local$rcj$byteOffset`)
        return thread_local.mono.Mono_7d0.`size_hint_frozen$7d03b7d937a08307`(var5, var12)
    }
    
    fun `size_hint$683931d8c61c6d6e`(var0: org.rustlang.runtime.Pointer): Tuple_u64_org_rustlang_core_option_Option_usize {
        return thread_local.mono.Mono_683.`size_hint$683931d8c61c6d6e$relative`(var0, 0L, 0L)
    }
}
