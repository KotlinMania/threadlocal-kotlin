package thread_local.mono

import org.rustlang.alloc.boxed.Box_thread_local_Entry_i32Slice_alloc_alloc_Global
 import org.rustlang.core.iter.adapters.map.Map_core_ops_range_Range_usize_Closure_6c7f5cac53b0af1e
 import org.rustlang.core.mono.Mono_f46
 import org.rustlang.runtime.SliceView
 

object Mono_ca0 {
    fun `allocate_bucket$ca00b263774e031f`(var0: kotlin.Long): org.rustlang.runtime.Pointer? {
        val var2: org.rustlang.core.ops.range.Range_usize = org.rustlang.core.ops.range.Range_usize(0L, var0)
        val var3: thread_local.Closure_6c7f5cac53b0af1e = thread_local.Closure_6c7f5cac53b0af1e()
        val var8: Map_core_ops_range_Range_usize_Closure_6c7f5cac53b0af1e = org.rustlang.core.mono.Mono_d5e.`map$d5e7f6135ae44939`(var2, var3)
        val var9: Map_core_ops_range_Range_usize_Closure_6c7f5cac53b0af1e = var8
        val var10: Box_thread_local_Entry_i32Slice_alloc_alloc_Global? = Mono_f46.`collect$f46851974933e5df`(var9)
        val var11: Box_thread_local_Entry_i32Slice_alloc_alloc_Global? = var10
        val var12: SliceView? = org.rustlang.alloc.mono.Mono_a0b.`into_raw$a0b15016f9c32355`(var11)
        val var13: SliceView? = var12
        val var6: String = "thread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a"
        val var14: SliceView? = var13
        val var15: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.fromSlice(var14, 8L, var6)
        val var16: org.rustlang.runtime.Pointer = var15
        val var7: String = "thread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a"
        return var16.retype(8L, var7)
    }
}
