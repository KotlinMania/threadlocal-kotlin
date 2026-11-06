package thread_local.thread_id

import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align1_u8
 import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align4_u32
 import org.rustlang.core.cell.UnsafeCell_thread_local_thread_id_ThreadIdManager
 import org.rustlang.core.option.Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global
 import org.rustlang.core.sync.atomic.Atomic_bool
 import org.rustlang.core.sync.atomic.Atomic_u32
 import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align1_u8
 import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align4_u32
 import org.rustlang.std.sync.poison.Flag
 import org.rustlang.std.sync.poison.mutex.Mutex_thread_local_thread_id_ThreadIdManager
 import org.rustlang.std.sys.sync.mutex.futex.Mutex
 

object `THREAD_ID_MANAGER$Static` {
    val THREAD_ID_MANAGER: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.cellAligned(
    null, 40, "org/rustlang/std/sync/poison/mutex/PointerCodec_std_sync_poison_mutex_Mutex_of_thread_local_thread_id_ThreadIdManager_40bytes_9c86445160", 8
    )
    
     // $VF: synthetic method
    private fun _constant_factory_42b661cec99ce479_0(): Mutex_thread_local_thread_id_ThreadIdManager {
        return Mutex_thread_local_thread_id_ThreadIdManager(
        Mutex(Atomic_u32(UnsafeCell_core_sync_atomic_private_Align4_u32(Align4_u32(0)))), 
        Flag(Atomic_bool(UnsafeCell_core_sync_atomic_private_Align1_u8(Align1_u8(0.toByte())))), 
        UnsafeCell_thread_local_thread_id_ThreadIdManager(thread_local.thread_id.ThreadIdManager(0L, Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global.None()))
        )
    }
    
    init {
        thread_local.thread_id.`THREAD_ID_MANAGER$Static`.THREAD_ID_MANAGER.initializeStatic(thread_local.thread_id.`THREAD_ID_MANAGER$Static`._constant_factory_42b661cec99ce479_0())
    }
}
