package thread_local.mono

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize
 

object Mono_011 {
    fun `size_hint$01110f0f45978904$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long): Tuple_u64_org_rustlang_core_option_Option_usize {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var0 = var0.projectStructField(
        "thread_local/cached/CachedIntoIter_i32", "inner", 0L, 544L, "thread_local/PointerCodec_thread_local_IntoIter_of_i32_544bytes_956ff529f9"
        )
        return thread_local.mono.Mono_177.`size_hint$177f3976fa4daa09`(var0)
    }
    
    fun `size_hint$01110f0f45978904`(var0: org.rustlang.runtime.Pointer): Tuple_u64_org_rustlang_core_option_Option_usize {
        return thread_local.mono.Mono_011.`size_hint$01110f0f45978904$relative`(var0, 0L, 0L)
    }
}
