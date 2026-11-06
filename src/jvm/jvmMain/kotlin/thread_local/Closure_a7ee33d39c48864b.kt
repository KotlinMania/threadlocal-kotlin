package thread_local

import org.rustlang.core.result.Result_i32_Unit
 import org.rustlang.runtime.FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit
 import org.rustlang.runtime.RustCopy
 import threadlocal_jvm_probe.Closure_6d2b31d95fe29559
 

class Closure_a7ee33d39c48864b (var1: Closure_6d2b31d95fe29559?) : FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit, RustCopy {
    var arg0: Closure_6d2b31d95fe29559?
    
    init {
        this.arg0 = var1
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.Closure_a7ee33d39c48864b(org.rustlang.runtime.Pointer.copyManagedValue(this.arg0) as Closure_6d2b31d95fe29559?)
    }
    
    @Override override fun call(): Result_i32_Unit {
        return thread_local.mono.Mono_793.Closure_a7ee33d39c48864b(this)
    }
    
    companion object {
        fun call(var0: thread_local.Closure_a7ee33d39c48864b): Result_i32_Unit {
            return var0.call()
        }
    }}
