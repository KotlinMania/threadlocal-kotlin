package thread_local.mono

import org.rustlang.core.mono.Mono_9e1
 import org.rustlang.core.sync._rj_c_61746f6d6963
 

object Mono_397 {
    fun `drop$3971486a5e41e0b1$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long) {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        val var5: org.rustlang.runtime.Pointer = var0
        var var6: String = "thread_local/Entry_i32"
        var var7: String = "present"
        var var8: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1"
        val var31: org.rustlang.runtime.Pointer? = var5.projectStructField(var6, var7, 4L, 1L, var8)
        val var32: org.rustlang.runtime.Pointer = _rj_c_61746f6d6963.`get_mut$1fae68cc10e00c77`(var31)
        val var33: org.rustlang.runtime.Pointer = var32
        var var9: kotlin.Boolean = var33.getBoolean()
        if (var9) {
            var0 = var0
            var0 = var0
            var8 = "thread_local/Entry_i32"
            var7 = "value"
            var6 = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014"
            val var17: org.rustlang.runtime.Pointer? = var0.projectStructField(var8, var7, 0L, 4L, var6)
            val var18: org.rustlang.runtime.Pointer = org.rustlang.core.mono.Mono_5d8.`get$5d807bea8679399c`(var17)
            val var25: org.rustlang.runtime.Pointer = var18
            val var26: org.rustlang.runtime.Pointer = var25
            val var27: org.rustlang.runtime.Pointer? = var26.retype(0L, null)
            var var10: kotlin.Long = org.rustlang.runtime.Pointer.addr(var27)
            var10 = var10 and 3L
            var9 = Long.compareUnsigned(var10, 0L) === 0
            var9 = var9
            if (!var9) {
                var6 = "MisalignedPointerDereference (required: const <std::mem::MaybeUninit<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _11)"
                val var23: RuntimeException = RuntimeException(var6)
                throw var23
            }
            
            val var28: org.rustlang.runtime.Pointer = var18
            val var29: org.rustlang.runtime.Pointer = var28
            val var30: org.rustlang.runtime.Pointer? = var29.retype(0L, null)
            var10 = org.rustlang.runtime.Pointer.addr(var30)
            var9 = Long.compareUnsigned(var10, 0L) === 0
            var9 = var9 and true
            var9 = var9 xor true
            var9 = var9
            if (!var9) {
                var6 = "NullReferenceConstructed"
                val var21: RuntimeException = RuntimeException(var6)
                throw var21
            }
            
            val var19: org.rustlang.runtime.Pointer = var18
            Mono_9e1.`as_mut_ptr$9e10da048e984fe3`(var19)
        }
    }
    
    fun `drop$3971486a5e41e0b1`(var0: org.rustlang.runtime.Pointer) {
        thread_local.mono.Mono_397.`drop$3971486a5e41e0b1$relative`(var0, 0L, 0L)
    }
}
