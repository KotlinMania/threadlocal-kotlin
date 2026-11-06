package thread_local

import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align8_usize
 import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32
 import org.rustlang.core.sync.atomic.Atomic_usize
 import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align8_usize
 import org.rustlang.runtime.MemoryBytes
 import org.rustlang.runtime.RustCopy
 

class PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc : RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc()
    }
    
    companion object {
        fun decode(var0: kotlin.ByteArray?): thread_local.ThreadLocal_i32 {
            val var10000: Array<Object?> = kotlin.arrayOfNulls<Object>(512)
            val var1: Array<Atomic_MutPtrthread_local_Entry_i32?> = kotlin.arrayOfNulls<Atomic_MutPtrthread_local_Entry_i32>(63)
            val var2: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
            val var3: Array<Atomic_MutPtrthread_local_Entry_i32?> = var1
            org.rustlang.runtime.Pointer.decodeArrayMemory(var0, 0, var3, 8, var2)
            val var4: kotlin.Long = MemoryBytes.read(var0, 504, 8)
            val var6: Align8_usize = Align8_usize(var4)
            val var7: UnsafeCell_core_sync_atomic_private_Align8_usize = UnsafeCell_core_sync_atomic_private_Align8_usize(var6)
            val var8: Atomic_usize = Atomic_usize(var7)
            return thread_local.ThreadLocal_i32(var1, var8)
        }
        
        fun encode(var0: thread_local.ThreadLocal_i32): kotlin.ByteArray {
            val var1: kotlin.ByteArray = kotlin.ByteArray(512)
            val var10000: Array<Object?> = kotlin.arrayOfNulls<Object>(512)
            val var2: Array<Atomic_MutPtrthread_local_Entry_i32?>? = var0.buckets
            val var3: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
            org.rustlang.runtime.Pointer.encodeArrayMemory(var2, var1, 0, 8, var3)
            val var4: kotlin.Long = var0.values.v.value._rj_f_30
            MemoryBytes.write(var1, 504, 8, var4)
            return var1
        }
        
        fun `bind$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: thread_local.ThreadLocal_i32) {
            var var0: org.rustlang.runtime.Pointer = var0
            var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
            var var6: Array<Atomic_MutPtrthread_local_Entry_i32?>? = var5.buckets
            val var7: org.rustlang.runtime.Pointer = var0
            val var8: String = "org/rustlang/core/PointerCodec_Array63_of_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_7bcf98f08f"
            var6 = var6
            var7.bindNestedMemoryView(var6, 0L, 504L, var8)
            val var11: Atomic_usize? = var5.values
            var0 = var0
            val var14: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_usize_8bytes_e040fd2cd8"
            val var12: Atomic_usize? = var11
            var0.bindNestedMemoryView(var12, 504L, 8L, var14)
        }
        
        fun bind(var0: org.rustlang.runtime.Pointer, var1: thread_local.ThreadLocal_i32) {
            thread_local.PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc.Companion.`bind$relative`(var0, 0L, 0L, var1)
        }
    }}
