package thread_local.mono

import org.rustlang.core.Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard
 import org.rustlang.core.option.Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard
 

object Mono_937 {
    fun Closure_91aff550a94c4b8c(var0: Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard): org.rustlang.runtime.Pointer? {
        val var5: Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard? = var0.field0
        val var1: org.rustlang.runtime.Pointer? = thread_local.thread_id.THREAD_GUARD.`__RUST_STD_INTERNAL_VAL$2ef89bd74ab9a601$Static`.__RUST_STD_INTERNAL_VAL
        val var6: Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard? = var5
        var var7: Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard? = org.rustlang.runtime.Pointer.copyManagedValue(
        var6
        ) as Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard?
        var7 = var7
        val var2: thread_local.Closure_de005189e784e5f8 = thread_local.Closure_de005189e784e5f8()
        return org.rustlang.std.mono.Mono_545.`get$5456aac2b7d5ba19`(var1, var7, var2)
    }
}
