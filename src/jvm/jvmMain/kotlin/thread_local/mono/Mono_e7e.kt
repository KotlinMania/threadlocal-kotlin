package thread_local.mono

import org.rustlang.core.Tuple_Ptrthread_local_Entry_i32
 import org.rustlang.core.mono.Mono_9e1
 

object Mono_e7e {
    fun Closure_eb645039637dbe3e(var0: Tuple_Ptrthread_local_Entry_i32): org.rustlang.runtime.Pointer {
        val var9: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.materializeRelative(var0.field0, var0.`field0$rcj$elementOffset`, var0.`field0$rcj$byteOffset`)
        val var10: org.rustlang.runtime.Pointer = var9
        val var1: String = "thread_local/Entry_i32"
        val var2: String = "value"
        var var3: String = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014"
        val var23: org.rustlang.runtime.Pointer? = var10.projectStructField(var1, var2, 0L, 4L, var3)
        val var24: org.rustlang.runtime.Pointer = org.rustlang.core.mono.Mono_5d8.`get$5d807bea8679399c`(var23)
        val var11: org.rustlang.runtime.Pointer = var24
        val var12: org.rustlang.runtime.Pointer = var11
        val var13: org.rustlang.runtime.Pointer? = var12.retype(0L, null)
        var var4: kotlin.Long = org.rustlang.runtime.Pointer.addr(var13)
        var4 = var4 and 3L
        var var6: kotlin.Boolean = Long.compareUnsigned(var4, 0L) === 0
        var6 = var6
        if (!var6) {
            var3 = "MisalignedPointerDereference (required: const <std::mem::MaybeUninit<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _13)"
            val var34: RuntimeException = RuntimeException(var3)
            throw var34
        } else {
            val var14: org.rustlang.runtime.Pointer = var24
            val var15: org.rustlang.runtime.Pointer = var14
            val var16: org.rustlang.runtime.Pointer? = var15.retype(0L, null)
            var4 = org.rustlang.runtime.Pointer.addr(var16)
            var6 = Long.compareUnsigned(var4, 0L) === 0
            var6 = var6 and true
            var6 = var6 xor true
            var6 = var6
            if (!var6) {
                var3 = "NullReferenceConstructed"
                val var32: RuntimeException = RuntimeException(var3)
                throw var32
            } else {
                val var25: org.rustlang.runtime.Pointer = var24
                val var26: org.rustlang.runtime.Pointer = Mono_9e1.`as_mut_ptr$9e10da048e984fe3`(var25)
                val var17: org.rustlang.runtime.Pointer = var26
                val var18: org.rustlang.runtime.Pointer = var17
                val var19: org.rustlang.runtime.Pointer? = var18.retype(0L, null)
                var4 = org.rustlang.runtime.Pointer.addr(var19)
                var4 = var4 and 3L
                var6 = Long.compareUnsigned(var4, 0L) === 0
                var6 = var6
                if (!var6) {
                    var3 = "MisalignedPointerDereference (required: const <T as std::mem::SizedTypeProperties>::ALIGN, found: copy _8)"
                    val var30: RuntimeException = RuntimeException(var3)
                    throw var30
                } else {
                    val var20: org.rustlang.runtime.Pointer = var26
                    val var21: org.rustlang.runtime.Pointer = var20
                    val var22: org.rustlang.runtime.Pointer? = var21.retype(0L, null)
                    var4 = org.rustlang.runtime.Pointer.addr(var22)
                    var6 = Long.compareUnsigned(var4, 0L) === 0
                    var6 = var6 and true
                    var6 = var6 xor true
                    var6 = var6
                    if (!var6) {
                        var3 = "NullReferenceConstructed"
                        val var28: RuntimeException = RuntimeException(var3)
                        throw var28
                    } else {
                        return var26
                    }
                }
            }
        }
    }
}
