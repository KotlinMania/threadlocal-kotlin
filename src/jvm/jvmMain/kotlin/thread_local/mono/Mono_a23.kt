package thread_local.mono

import org.rustlang.core.sync._rj_c_61746f6d6963
 import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32
 import org.rustlang.core.sync.atomic.Atomic_usize
 

object Mono_a23 {
    fun `new$a23c7d19b8e6075f`(): thread_local.ThreadLocal_i32 {
        var var0: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.nullPointer(8L)
        var var1: Array<org.rustlang.runtime.Pointer?> = kotlin.arrayOfNulls<org.rustlang.runtime.Pointer>(63)
        var0 = var0
        val var2: Array<org.rustlang.runtime.Pointer?> = var1
        var0 = var0
        org.rustlang.runtime.Pointer.fillArray(var2, var0, true)
        var1 = var1
        var var9: Array<org.rustlang.runtime.Pointer?>? = org.rustlang.runtime.Pointer.copyManagedValue(var1) as Array<org.rustlang.runtime.Pointer?>?
        var9 = org.rustlang.runtime.Pointer.arrayCarrier(var9, "[Lorg/rustlang/runtime/Pointer;") as Array<org.rustlang.runtime.Pointer?>?
        val var11: Array<Atomic_MutPtrthread_local_Entry_i32?> = thread_local.ExactTransmute_MutPtrthread_local_Entry_i32Array63_to_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32Array63_f352687edd.transmute(
        var9
        )
        val var6: Atomic_usize = _rj_c_61746f6d6963.`new$b08dfdcb259a35a0`(0L)
        val var12: Array<Atomic_MutPtrthread_local_Entry_i32?> = var11
        val var7: Atomic_usize = var6
        return thread_local.ThreadLocal_i32(var12, var7)
    }
}
