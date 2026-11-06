package thread_local.thread_id

import org.rustlang.core.option.Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global
 import org.rustlang.runtime.RustCopy
 import org.rustlang.runtime.RustDrop
 

class ThreadIdManager (var1: kotlin.Long, var3: Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global) : RustDrop, RustCopy {
    var free_from: kotlin.Long
    var free_list: Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global
    
    init {
        this.free_from = var1
        this.free_list = var3
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.thread_id.ThreadIdManager(
        this.free_from, org.rustlang.runtime.Pointer.copyManagedValue(this.free_list) as Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global?
        )
    }
    
    fun free(var1: kotlin.Long) {
        thread_local._rj_c_7468726561645f6964.`free$d24d8729bf389442$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 32, "thread_local/thread_id/PointerCodec_thread_local_thread_id_ThreadIdManager_32bytes_228d364aa6", 8), 
        0L, 
        0L, 
        var1
        )
    }
    
    @Override override fun rustDrop() {
        this.free_list.`_rust_drop_fields$a8fc439a35592a90`()
    }
    
    fun alloc(): kotlin.Long {
        return thread_local._rj_c_7468726561645f6964.`alloc$7c3b8a123abc820d$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 32, "thread_local/thread_id/PointerCodec_thread_local_thread_id_ThreadIdManager_32bytes_228d364aa6", 8), 0L, 0L
        )
    }
    
    fun eq(var1: thread_local.thread_id.ThreadIdManager): kotlin.Boolean {
        return this.free_from == var1.free_from
        && Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global.eq(this.free_list, var1.free_list)
    }
    companion object {
        fun free(var0: thread_local.thread_id.ThreadIdManager, var1: kotlin.Long) {
            var0.free(var1)
        }
        
        fun rustDrop(var0: thread_local.thread_id.ThreadIdManager) {
            var0.rustDrop()
        }
        
        fun alloc(var0: thread_local.thread_id.ThreadIdManager): kotlin.Long {
            return var0.alloc()
        }
        
    }}
