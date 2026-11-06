package thread_local.thread_id.THREAD

import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align8_usize
 import org.rustlang.core.marker.PhantomData_core_cell_Cell_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread
 import org.rustlang.core.option.Option_IFnPtr_Pointer_to_void
 import org.rustlang.core.sync.atomic.Atomic_usize
 import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align8_usize
 import org.rustlang.std.sys.thread_local.key.racy.LazyKey
 import org.rustlang.std.sys.thread_local.os.Storage_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread_8
 

object `__RUST_STD_INTERNAL_VAL$fdae8e654b9477a5$Static` {
    val __RUST_STD_INTERNAL_VAL: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.cellAligned(
    null, 
    16, 
    "org/rustlang/std/sys/thread_local/os/PointerCodec_std_sys_thread_local_os_Storage_of_core_cell_Cell_of_core_option_Option_of_thread_local_thread_id_Thread_and_Const_8_16bytes_79cb2b0518", 
    8
    )
    
     // $VF: synthetic method
    private fun _constant_factory_07f1e5ce9aaedaa5_0(): Storage_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread_8 {
        return Storage_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread_8(
        LazyKey(
        Atomic_usize(UnsafeCell_core_sync_atomic_private_Align8_usize(Align8_usize(0L))), 
        Option_IFnPtr_Pointer_to_void.Some(thread_local.`FnPtrImpl_org_rustlang_std_mono_Mono_69d_destroy_value$69d7ea93d33e031b_FnPtr_Pointer_to_void`())
        ), 
        PhantomData_core_cell_Cell_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread()
        )
    }
    
    init {
        thread_local.thread_id.THREAD.`__RUST_STD_INTERNAL_VAL$fdae8e654b9477a5$Static`.__RUST_STD_INTERNAL_VAL.initializeStatic(thread_local.thread_id.THREAD.`__RUST_STD_INTERNAL_VAL$fdae8e654b9477a5$Static`._constant_factory_07f1e5ce9aaedaa5_0())
    }
}
