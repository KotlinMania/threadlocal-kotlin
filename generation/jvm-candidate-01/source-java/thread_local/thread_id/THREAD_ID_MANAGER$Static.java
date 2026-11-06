package thread_local.thread_id;

import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align1_u8;
import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align4_u32;
import org.rustlang.core.cell.UnsafeCell_thread_local_thread_id_ThreadIdManager;
import org.rustlang.core.option.Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global.None;
import org.rustlang.core.sync.atomic.Atomic_bool;
import org.rustlang.core.sync.atomic.Atomic_u32;
import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align1_u8;
import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align4_u32;
import org.rustlang.runtime.Pointer;
import org.rustlang.std.sync.poison.Flag;
import org.rustlang.std.sync.poison.mutex.Mutex_thread_local_thread_id_ThreadIdManager;
import org.rustlang.std.sys.sync.mutex.futex.Mutex;

public class THREAD_ID_MANAGER$Static {
   public static final Pointer THREAD_ID_MANAGER = Pointer.cellAligned(
      null, 40, "org/rustlang/std/sync/poison/mutex/PointerCodec_std_sync_poison_mutex_Mutex_of_thread_local_thread_id_ThreadIdManager_40bytes_9c86445160", 8
   );

   // $VF: synthetic method
   private static Mutex_thread_local_thread_id_ThreadIdManager _constant_factory_42b661cec99ce479_0() {
      return new Mutex_thread_local_thread_id_ThreadIdManager(
         new Mutex(new Atomic_u32(new UnsafeCell_core_sync_atomic_private_Align4_u32(new Align4_u32(0)))),
         new Flag(new Atomic_bool(new UnsafeCell_core_sync_atomic_private_Align1_u8(new Align1_u8((byte)0)))),
         new UnsafeCell_thread_local_thread_id_ThreadIdManager(new ThreadIdManager(0L, new None()))
      );
   }

   static {
      THREAD_ID_MANAGER.initializeStatic(_constant_factory_42b661cec99ce479_0());
   }
}
