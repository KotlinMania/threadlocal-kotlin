package thread_local.cached

import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align8_usize
 import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32
 import org.rustlang.core.sync.atomic.Atomic_usize
 import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align8_usize
 import org.rustlang.runtime.MemoryBytes
 import org.rustlang.runtime.RustCopy
 

class PointerCodec_thread_local_cached_CachedIntoIter_of_i32_544bytes_64982065d1 : RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.cached.PointerCodec_thread_local_cached_CachedIntoIter_of_i32_544bytes_64982065d1()
    }
    
    companion object {
        fun decode(var0: kotlin.ByteArray?): thread_local.cached.CachedIntoIter_i32 {
            val var10000: Array<Object?> = kotlin.arrayOfNulls<Object>(544)
            val var1: Array<Atomic_MutPtrthread_local_Entry_i32?> = kotlin.arrayOfNulls<Atomic_MutPtrthread_local_Entry_i32>(63)
            val var2: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
            val var3: Array<Atomic_MutPtrthread_local_Entry_i32?> = var1
            org.rustlang.runtime.Pointer.decodeArrayMemory(var0, 0, var3, 8, var2)
            var var4: kotlin.Long = MemoryBytes.read(var0, 504, 8)
            val var14: Align8_usize = Align8_usize(var4)
            val var15: UnsafeCell_core_sync_atomic_private_Align8_usize = UnsafeCell_core_sync_atomic_private_Align8_usize(var14)
            val var16: Atomic_usize = Atomic_usize(var15)
            val var17: thread_local.ThreadLocal_i32 = thread_local.ThreadLocal_i32(var1, var16)
            var4 = MemoryBytes.read(var0, 512, 8)
            val var6: kotlin.Long = MemoryBytes.read(var0, 520, 8)
            val var8: kotlin.Long = MemoryBytes.read(var0, 528, 8)
            val var10: kotlin.Long = MemoryBytes.read(var0, 536, 8)
            val var12: thread_local.RawIter = thread_local.RawIter(var4, var6, var8, var10)
            val var13: thread_local.IntoIter_i32 = thread_local.IntoIter_i32(var17, var12)
            return thread_local.cached.CachedIntoIter_i32(var13)
        }
        
        fun encode(var0: thread_local.cached.CachedIntoIter_i32): kotlin.ByteArray {
            val var1: kotlin.ByteArray = kotlin.ByteArray(544)
            val var10000: Array<Object?> = kotlin.arrayOfNulls<Object>(544)
            val var7: thread_local.IntoIter_i32 = var0.inner
            val var2: thread_local.ThreadLocal_i32 = var7.thread_local
            val var3: Array<Atomic_MutPtrthread_local_Entry_i32?>? = var2.buckets
            val var4: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
            org.rustlang.runtime.Pointer.encodeArrayMemory(var3, var1, 0, 8, var4)
            var var5: kotlin.Long = var2.values.v.value._rj_f_30
            MemoryBytes.write(var1, 504, 8, var5)
            val var8: thread_local.RawIter = var7.raw
            var5 = var8.yielded
            MemoryBytes.write(var1, 512, 8, var5)
            var5 = var8.bucket
            MemoryBytes.write(var1, 520, 8, var5)
            var5 = var8.bucket_size
            MemoryBytes.write(var1, 528, 8, var5)
            var5 = var8.index
            MemoryBytes.write(var1, 536, 8, var5)
            return var1
        }
        
        fun `bind$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: thread_local.cached.CachedIntoIter_i32) {
            var var0: org.rustlang.runtime.Pointer = var0
            var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
            val var9: thread_local.IntoIter_i32? = var5.inner
            var0 = var0
            val var6: String = "thread_local/PointerCodec_thread_local_IntoIter_of_i32_544bytes_956ff529f9"
            val var10: thread_local.IntoIter_i32? = var9
            var0.bindNestedMemoryView(var10, 0L, 544L, var6)
        }
        
        fun bind(var0: org.rustlang.runtime.Pointer, var1: thread_local.cached.CachedIntoIter_i32) {
            thread_local.cached.PointerCodec_thread_local_cached_CachedIntoIter_of_i32_544bytes_64982065d1.Companion.`bind$relative`(var0, 0L, 0L, var1)
        }
    }}
