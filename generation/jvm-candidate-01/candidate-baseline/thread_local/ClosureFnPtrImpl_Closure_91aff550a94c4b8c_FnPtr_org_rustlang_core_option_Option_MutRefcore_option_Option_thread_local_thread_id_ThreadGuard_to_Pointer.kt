package thread_local

import org.rustlang.core.Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard
 import org.rustlang.core.option.Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard
 import org.rustlang.runtime.FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard_to_Pointer
 import org.rustlang.runtime.RustCopy
 

class ClosureFnPtrImpl_Closure_91aff550a94c4b8c_FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard_to_Pointer

: FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard_to_Pointer, RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.ClosureFnPtrImpl_Closure_91aff550a94c4b8c_FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard_to_Pointer()
    }
    
    @Override override fun call(var1: Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_937.Closure_91aff550a94c4b8c(Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard(var1))
    }
    
    companion object {
        fun call(
        var0: thread_local.ClosureFnPtrImpl_Closure_91aff550a94c4b8c_FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard_to_Pointer, 
        var1: Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard?
        ): org.rustlang.runtime.Pointer? {
            return var0.call(var1)
        }
    }}
