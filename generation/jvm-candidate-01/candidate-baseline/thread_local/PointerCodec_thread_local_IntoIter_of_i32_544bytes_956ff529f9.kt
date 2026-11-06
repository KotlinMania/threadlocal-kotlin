package thread_local

import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align8_usize
 import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32
 import org.rustlang.core.sync.atomic.Atomic_usize
 import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align8_usize
 import org.rustlang.runtime.MemoryBytes
 import org.rustlang.runtime.RustCopy
 

class PointerCodec_thread_local_IntoIter_of_i32_544bytes_956ff529f9 : RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.PointerCodec_thread_local_IntoIter_of_i32_544bytes_956ff529f9()
    }
    
    companion object {
        fun decode(var0: kotlin.ByteArray?): thread_local.IntoIter_i32 {
            val var10000: Array<Object?> = kotlin.arrayOfNulls<Object>(544)
            val var1: Array<Atomic_MutPtrthread_local_Entry_i32?> = kotlin.arrayOfNulls<Atomic_MutPtrthread_local_Entry_i32>(63)
            val var2: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
            val var3: Array<Atomic_MutPtrthread_local_Entry_i32?> = var1
            org.rustlang.runtime.Pointer.decodeArrayMemory(var0, 0, var3, 8, var2)
            var var4: kotlin.Long = MemoryBytes.read(var0, 504, 8)
            val var13: Align8_usize = Align8_usize(var4)
            val var14: UnsafeCell_core_sync_atomic_private_Align8_usize = UnsafeCell_core_sync_atomic_private_Align8_usize(var13)
            val var15: Atomic_usize = Atomic_usize(var14)
            val var16: thread_local.ThreadLocal_i32 = thread_local.ThreadLocal_i32(var1, var15)
            var4 = MemoryBytes.read(var0, 512, 8)
            val var6: kotlin.Long = MemoryBytes.read(var0, 520, 8)
            val var8: kotlin.Long = MemoryBytes.read(var0, 528, 8)
            val var10: kotlin.Long = MemoryBytes.read(var0, 536, 8)
            val var12: thread_local.RawIter = thread_local.RawIter(var4, var6, var8, var10)
            return thread_local.IntoIter_i32(var16, var12)
        }
        
        fun encode(var0: thread_local.IntoIter_i32): kotlin.ByteArray {
            val var1: kotlin.ByteArray = kotlin.ByteArray(544)
            val var10000: Array<Object?> = kotlin.arrayOfNulls<Object>(544)
            val var2: thread_local.ThreadLocal_i32 = var0.thread_local
            val var3: Array<Atomic_MutPtrthread_local_Entry_i32?>? = var2.buckets
            val var4: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
            org.rustlang.runtime.Pointer.encodeArrayMemory(var3, var1, 0, 8, var4)
            var var5: kotlin.Long = var2.values.v.value._rj_f_30
            MemoryBytes.write(var1, 504, 8, var5)
            val var7: thread_local.RawIter = var0.raw
            var5 = var7.yielded
            MemoryBytes.write(var1, 512, 8, var5)
            var5 = var7.bucket
            MemoryBytes.write(var1, 520, 8, var5)
            var5 = var7.bucket_size
            MemoryBytes.write(var1, 528, 8, var5)
            var5 = var7.index
            MemoryBytes.write(var1, 536, 8, var5)
            return var1
        }
        
        fun `bind$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: thread_local.IntoIter_i32) {
            var var0: org.rustlang.runtime.Pointer = var0
            var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
            var var6: thread_local.ThreadLocal_i32? = var5.thread_local
            val var7: org.rustlang.runtime.Pointer = var0
            val var8: String = "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
            var6 = var6
            var7.bindNestedMemoryView(var6, 0L, 512L, var8)
            val var11: thread_local.RawIter? = var5.raw
            var0 = var0
            val var14: String = "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6"
            val var12: thread_local.RawIter? = var11
            var0.bindNestedMemoryView(var12, 512L, 32L, var14)
        }
        
        fun bind(var0: org.rustlang.runtime.Pointer, var1: thread_local.IntoIter_i32) {
            thread_local.PointerCodec_thread_local_IntoIter_of_i32_544bytes_956ff529f9.Companion.`bind$relative`(var0, 0L, 0L, var1)
        }
    }}
