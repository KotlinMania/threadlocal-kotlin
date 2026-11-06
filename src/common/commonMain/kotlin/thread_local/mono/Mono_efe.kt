package thread_local.mono

import org.rustlang.alloc.boxed.BoxRaw_thread_local_Entry_i32Slice
 import org.rustlang.alloc.boxed.Box_thread_local_Entry_i32Slice_alloc_alloc_Global
 import org.rustlang.core.ptr.non_null.NonNull_thread_local_Entry_i32Slice
 import org.rustlang.runtime.SliceView
 

object Mono_efe {
    fun `deallocate_bucket$efe7474d7c64195b$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: kotlin.Long) {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        val var7: String = "thread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a"
        val var27: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.retype(var0, 8L, var7)
        var0 = var27
        var var20: SliceView? = var0.sliceBackingArray() as SliceView?
        val var28: org.rustlang.runtime.Pointer = var27
        val var8: kotlin.Int = var28.sliceElementOffset()
        var20 = SliceView(var20, var8, var5)
        var20 = var20
        var20 = var20
        val var24: Box_thread_local_Entry_i32Slice_alloc_alloc_Global = org.rustlang.alloc.mono.Mono_067.`from_raw$06704f407417a14d`(var20)
        val var29: Box_thread_local_Entry_i32Slice_alloc_alloc_Global = var24
        val var30: BoxRaw_thread_local_Entry_i32Slice = var29._rj_f_30
        val var31: NonNull_thread_local_Entry_i32Slice = var30.pointer
        val var32: SliceView? = var31.pointer
        val var25: Box_thread_local_Entry_i32Slice_alloc_alloc_Global = var24
        val var9: String = "org/rustlang/core/mono/Mono_252"
        val var10: String = "drop_glue$25298cdab25cf941"
        val var11: String = "(Lorg/rustlang/runtime/SliceView;)V"
        val var12: String = "org/rustlang/alloc/boxed/Box_thread_local_Entry_i32Slice_alloc_alloc_Global"
        val var13: String = "drop"
        val var14: String = "(Lorg/rustlang/alloc/boxed/Box_thread_local_Entry_i32Slice_alloc_alloc_Global;)V"
        val var33: SliceView? = var32
        val var26: Box_thread_local_Entry_i32Slice_alloc_alloc_Global = var25
        org.rustlang.runtime.Pointer.dropBoxWithCleanup(var33, var26, var9, var10, var11, var12, var13, var14)
    }
    
    fun `deallocate_bucket$efe7474d7c64195b`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long) {
        thread_local.mono.Mono_efe.`deallocate_bucket$efe7474d7c64195b$relative`(var0, 0L, 0L, var1)
    }
}
