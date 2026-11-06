package thread_local.thread_id

import org.rustlang.core.option.Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global
 import org.rustlang.runtime.MemoryBytes
 import org.rustlang.runtime.RustCopy
 

class PointerCodec_thread_local_thread_id_ThreadIdManager_32bytes_228d364aa6 : RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.thread_id.PointerCodec_thread_local_thread_id_ThreadIdManager_32bytes_228d364aa6()
    }
    
    companion object {
        fun decode(var0: kotlin.ByteArray?): thread_local.thread_id.ThreadIdManager {
            val var1: Array<Object?> = kotlin.arrayOfNulls<Object>(32)
            val var2: kotlin.Long = MemoryBytes.read(var0, 24, 8)
            val var4: Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global? = Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global._readUnionStorage(
            var0, var1, 0
            )
            return thread_local.thread_id.ThreadIdManager(var2, var4)
        }
        
        fun encode(var0: thread_local.thread_id.ThreadIdManager): kotlin.ByteArray {
            val var1: kotlin.ByteArray = kotlin.ByteArray(32)
            val var2: Array<Object?> = kotlin.arrayOfNulls<Object>(32)
            val var3: kotlin.Long = var0.free_from
            MemoryBytes.write(var1, 24, 8, var3)
            var0.free_list.`_writeUnionStorage$a8fc439a35592a90`(var1, var2, 0)
            return var1
        }
        
        fun `bind$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: thread_local.thread_id.ThreadIdManager) {
            var var0: org.rustlang.runtime.Pointer = var0
            var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
            val var9: Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global? = var5.free_list
            var0 = var0
            val var6: String = "org/rustlang/core/option/PointerCodec_core_option_Option_of_alloc_collections_binary_heap_BinaryHeap_of_core_cmp_Reverse_of_usize_and_alloc_alloc_Global_24bytes_e0fdb60a23"
            val var10: Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global? = var9
            var0.bindNestedMemoryView(var10, 0L, 24L, var6)
        }
        
        fun bind(var0: org.rustlang.runtime.Pointer, var1: thread_local.thread_id.ThreadIdManager) {
            thread_local.thread_id.PointerCodec_thread_local_thread_id_ThreadIdManager_32bytes_228d364aa6.Companion.`bind$relative`(var0, 0L, 0L, var1)
        }
    }}
