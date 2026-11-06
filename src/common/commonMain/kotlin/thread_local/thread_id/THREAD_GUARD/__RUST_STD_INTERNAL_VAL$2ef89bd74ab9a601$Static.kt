package thread_local.thread_id.THREAD_GUARD

import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align8_usize
 import org.rustlang.core.marker.PhantomData_core_cell_Cell_thread_local_thread_id_ThreadGuard
 import org.rustlang.core.option.Option_IFnPtr_Pointer_to_void
 import org.rustlang.core.sync.atomic.Atomic_usize
 import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align8_usize
 import org.rustlang.std.sys.thread_local.key.racy.LazyKey
 import org.rustlang.std.sys.thread_local.os.Storage_thread_local_thread_id_ThreadGuard_8
 

object `__RUST_STD_INTERNAL_VAL$2ef89bd74ab9a601$Static` {
    val __RUST_STD_INTERNAL_VAL: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.cellAligned(
    null, 
    16, 
    "org/rustlang/std/sys/thread_local/os/PointerCodec_std_sys_thread_local_os_Storage_of_thread_local_thread_id_ThreadGuard_and_Const_8_16bytes_804b4023a1", 
    8
    )
    
     // $VF: synthetic method
    private fun _constant_factory_7c241bd3fbb8895d_0(): Storage_thread_local_thread_id_ThreadGuard_8 {
        return Storage_thread_local_thread_id_ThreadGuard_8(
        LazyKey(
        Atomic_usize(UnsafeCell_core_sync_atomic_private_Align8_usize(Align8_usize(0L))), 
        Option_IFnPtr_Pointer_to_void.Some(thread_local.`FnPtrImpl_org_rustlang_std_mono_Mono_ac2_destroy_value$ac2a51fb3e51a0eb_FnPtr_Pointer_to_void`())
        ), 
        PhantomData_core_cell_Cell_thread_local_thread_id_ThreadGuard()
        )
    }
    
    init {
        thread_local.thread_id.THREAD_GUARD.`__RUST_STD_INTERNAL_VAL$2ef89bd74ab9a601$Static`.__RUST_STD_INTERNAL_VAL.initializeStatic(thread_local.thread_id.THREAD_GUARD.`__RUST_STD_INTERNAL_VAL$2ef89bd74ab9a601$Static`._constant_factory_7c241bd3fbb8895d_0())
    }
}
