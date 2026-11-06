package thread_local

import org.rustlang.core.result.Result_i32_Unit
 import org.rustlang.runtime.FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit
 import org.rustlang.runtime.RustCopy
 import threadlocal_jvm_probe.Closure_a93d91db702c4b91
 

class Closure_1396aaac4f34b104 (var1: Closure_a93d91db702c4b91?) : FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit, RustCopy {
    var arg0: Closure_a93d91db702c4b91?
    
    init {
        this.arg0 = var1
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.Closure_1396aaac4f34b104(org.rustlang.runtime.Pointer.copyManagedValue(this.arg0) as Closure_a93d91db702c4b91?)
    }
    
    @Override override fun call(): Result_i32_Unit {
        return thread_local.mono.Mono_8d7.Closure_1396aaac4f34b104(this)
    }
    
    companion object {
        fun call(var0: thread_local.Closure_1396aaac4f34b104): Result_i32_Unit {
            return var0.call()
        }
    }}
