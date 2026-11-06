package thread_local.thread_id

import org.rustlang.core.cell.Cell_usize
 import org.rustlang.core.cell.UnsafeCell_usize
 import org.rustlang.runtime.MemoryBytes
 import org.rustlang.runtime.RustCopy
 

class PointerCodec_thread_local_thread_id_ThreadGuard_8bytes_85de592606 : RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.thread_id.PointerCodec_thread_local_thread_id_ThreadGuard_8bytes_85de592606()
    }
    
    companion object {
        fun decode(var0: kotlin.ByteArray?): thread_local.thread_id.ThreadGuard {
            return thread_local.thread_id.PointerCodec_thread_local_thread_id_ThreadGuard_8bytes_85de592606.Companion.decodeAt(var0, 0)
        }
        
        fun encode(var0: thread_local.thread_id.ThreadGuard): kotlin.ByteArray {
            val var1: kotlin.ByteArray = kotlin.ByteArray(8)
            org.rustlang.runtime.Pointer.emptyUnionObjectStorage()
            val var2: kotlin.Long = var0.id.value.value
            MemoryBytes.write(var1, 0, 8, var2)
            return var1
        }
        
        fun decodeAt(var0: kotlin.ByteArray?, var1: kotlin.Int): thread_local.thread_id.ThreadGuard {
            org.rustlang.runtime.Pointer.emptyUnionObjectStorage()
            val var2: kotlin.Long = MemoryBytes.read(var0, var1, 8)
            val var4: UnsafeCell_usize = UnsafeCell_usize(var2)
            val var5: Cell_usize = Cell_usize(var4)
            return thread_local.thread_id.ThreadGuard(var5)
        }
        
        fun `bind$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: thread_local.thread_id.ThreadGuard) {
            var var0: org.rustlang.runtime.Pointer = var0
            var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
            val var9: Cell_usize? = var5.id
            var0 = var0
            val var6: String = "org/rustlang/core/cell/PointerCodec_core_cell_Cell_of_usize_8bytes_9b1390268c"
            val var10: Cell_usize? = var9
            var0.bindNestedMemoryView(var10, 0L, 8L, var6)
        }
        
        fun bind(var0: org.rustlang.runtime.Pointer, var1: thread_local.thread_id.ThreadGuard) {
            thread_local.thread_id.PointerCodec_thread_local_thread_id_ThreadGuard_8bytes_85de592606.Companion.`bind$relative`(var0, 0L, 0L, var1)
        }
    }}
