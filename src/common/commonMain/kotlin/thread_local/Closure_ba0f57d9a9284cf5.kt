package thread_local

import org.rustlang.core.result.Result_i32_Unit
 import org.rustlang.runtime.FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit
 import org.rustlang.runtime.RustCopy
 import threadlocal_jvm_probe.Closure_0528cb93781be652
 

class Closure_ba0f57d9a9284cf5 (var1: Closure_0528cb93781be652?) : FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit, RustCopy {
    var arg0: Closure_0528cb93781be652?
    
    init {
        this.arg0 = var1
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.Closure_ba0f57d9a9284cf5(org.rustlang.runtime.Pointer.copyManagedValue(this.arg0) as Closure_0528cb93781be652?)
    }
    
    @Override override fun call(): Result_i32_Unit {
        return thread_local.mono.Mono_2c0.Closure_ba0f57d9a9284cf5(this)
    }
    
    companion object {
        fun call(var0: thread_local.Closure_ba0f57d9a9284cf5): Result_i32_Unit {
            return var0.call()
        }
    }}
