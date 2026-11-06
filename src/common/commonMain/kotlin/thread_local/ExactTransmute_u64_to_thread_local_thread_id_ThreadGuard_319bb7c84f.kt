package thread_local

import org.rustlang.core.cell.Cell_usize
 import org.rustlang.core.cell.UnsafeCell_usize
 import org.rustlang.runtime.MemoryBytes
 import org.rustlang.runtime.RustCopy
 

class ExactTransmute_u64_to_thread_local_thread_id_ThreadGuard_319bb7c84f : RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.ExactTransmute_u64_to_thread_local_thread_id_ThreadGuard_319bb7c84f()
    }
    
    companion object {
        fun transmute(var0: kotlin.Long): thread_local.thread_id.ThreadGuard {
            var var0: kotlin.Long = var0
            val var2: kotlin.ByteArray = kotlin.ByteArray(8)
            val var10000: Array<Object?> = kotlin.arrayOfNulls<Object>(8)
            var0 = var0
            MemoryBytes.write(var2, 0, 8, var0)
            var0 = MemoryBytes.read(var2, 0, 8)
            val var5: UnsafeCell_usize = UnsafeCell_usize(var0)
            val var6: Cell_usize = Cell_usize(var5)
            return thread_local.thread_id.ThreadGuard(var6)
        }
    }}
