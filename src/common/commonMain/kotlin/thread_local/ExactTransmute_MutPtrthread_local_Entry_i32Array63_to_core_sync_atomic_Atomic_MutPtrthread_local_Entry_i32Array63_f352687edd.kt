package thread_local

import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32
 import org.rustlang.runtime.RustCopy
 

class ExactTransmute_MutPtrthread_local_Entry_i32Array63_to_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32Array63_f352687edd

: RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.ExactTransmute_MutPtrthread_local_Entry_i32Array63_to_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32Array63_f352687edd()
    }
    
    companion object {
        fun transmute(var0: Array<org.rustlang.runtime.Pointer?>?): Array<Atomic_MutPtrthread_local_Entry_i32?> {
            val var1: kotlin.ByteArray = kotlin.ByteArray(504)
            val var10000: Array<Object?> = kotlin.arrayOfNulls<Object>(504)
            val var2: String = "@raw-pointer\n8\nthread_local/Entry_i32\nthread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a"
            org.rustlang.runtime.Pointer.encodeArrayMemory(var0, var1, 0, 8, var2)
            val var5: Array<Atomic_MutPtrthread_local_Entry_i32?> = kotlin.arrayOfNulls<Atomic_MutPtrthread_local_Entry_i32>(63)
            val var4: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
            val var3: Array<Atomic_MutPtrthread_local_Entry_i32?> = var5
            org.rustlang.runtime.Pointer.decodeArrayMemory(var1, 0, var3, 8, var4)
            return var5
        }
    }}
