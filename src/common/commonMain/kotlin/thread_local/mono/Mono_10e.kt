package thread_local.mono

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize
 

object Mono_10e {
    fun `size_hint$10e2be5a525af971$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long): Tuple_u64_org_rustlang_core_option_Option_usize {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var0 = var0.projectStructField(
        "thread_local/cached/CachedIterMut_i32", "inner", 0L, 40L, "thread_local/PointerCodec_thread_local_IterMut_of_i32_40bytes_8373888953"
        )
        return thread_local.mono.Mono_683.`size_hint$683931d8c61c6d6e`(var0)
    }
    
    fun `size_hint$10e2be5a525af971`(var0: org.rustlang.runtime.Pointer): Tuple_u64_org_rustlang_core_option_Option_usize {
        return thread_local.mono.Mono_10e.`size_hint$10e2be5a525af971$relative`(var0, 0L, 0L)
    }
}
