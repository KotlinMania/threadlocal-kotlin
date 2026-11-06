package thread_local

import org.rustlang.core.Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread
 import org.rustlang.core.option.Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread
 import org.rustlang.runtime.FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread_to_Pointer
 import org.rustlang.runtime.RustCopy
 

class ClosureFnPtrImpl_3f7db6a8a3

: FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread_to_Pointer, RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.ClosureFnPtrImpl_3f7db6a8a3()
    }
    
    @Override override fun call(var1: Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_0d7.Closure_b275bb3698bd9482(
        Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread(var1)
        )
    }
    
    companion object {
        fun call(
        var0: thread_local.ClosureFnPtrImpl_3f7db6a8a3, var1: Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread?
        ): org.rustlang.runtime.Pointer? {
            return var0.call(var1)
        }
    }}
