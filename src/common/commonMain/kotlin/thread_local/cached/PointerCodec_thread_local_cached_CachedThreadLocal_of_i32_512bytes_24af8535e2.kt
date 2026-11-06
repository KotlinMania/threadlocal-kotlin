package thread_local.cached

import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align8_usize
 import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32
 import org.rustlang.core.sync.atomic.Atomic_usize
 import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align8_usize
 import org.rustlang.runtime.MemoryBytes
 import org.rustlang.runtime.RustCopy
 

class PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2 : RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.cached.PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2()
    }
    
    companion object {
        fun decode(var0: kotlin.ByteArray?): thread_local.cached.CachedThreadLocal_i32 {
            val var10000: Array<Object?> = kotlin.arrayOfNulls<Object>(512)
            val var1: Array<Atomic_MutPtrthread_local_Entry_i32?> = kotlin.arrayOfNulls<Atomic_MutPtrthread_local_Entry_i32>(63)
            val var2: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
            val var3: Array<Atomic_MutPtrthread_local_Entry_i32?> = var1
            org.rustlang.runtime.Pointer.decodeArrayMemory(var0, 0, var3, 8, var2)
            val var4: kotlin.Long = MemoryBytes.read(var0, 504, 8)
            val var6: Align8_usize = Align8_usize(var4)
            val var7: UnsafeCell_core_sync_atomic_private_Align8_usize = UnsafeCell_core_sync_atomic_private_Align8_usize(var6)
            val var8: Atomic_usize = Atomic_usize(var7)
            val var9: thread_local.ThreadLocal_i32 = thread_local.ThreadLocal_i32(var1, var8)
            return thread_local.cached.CachedThreadLocal_i32(var9)
        }
        
        fun encode(var0: thread_local.cached.CachedThreadLocal_i32): kotlin.ByteArray {
            val var1: kotlin.ByteArray = kotlin.ByteArray(512)
            val var10000: Array<Object?> = kotlin.arrayOfNulls<Object>(512)
            val var6: thread_local.ThreadLocal_i32 = var0.inner
            val var2: Array<Atomic_MutPtrthread_local_Entry_i32?>? = var6.buckets
            val var3: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
            org.rustlang.runtime.Pointer.encodeArrayMemory(var2, var1, 0, 8, var3)
            val var4: kotlin.Long = var6.values.v.value._rj_f_30
            MemoryBytes.write(var1, 504, 8, var4)
            return var1
        }
        
        fun `bind$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: thread_local.cached.CachedThreadLocal_i32) {
            var var0: org.rustlang.runtime.Pointer = var0
            var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
            val var9: thread_local.ThreadLocal_i32? = var5.inner
            var0 = var0
            val var6: String = "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
            val var10: thread_local.ThreadLocal_i32? = var9
            var0.bindNestedMemoryView(var10, 0L, 512L, var6)
        }
        
        fun bind(var0: org.rustlang.runtime.Pointer, var1: thread_local.cached.CachedThreadLocal_i32) {
            thread_local.cached.PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2.Companion.`bind$relative`(var0, 0L, 0L, var1)
        }
    }}
