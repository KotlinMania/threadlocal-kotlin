package thread_local

import org.rustlang.core.result.Result_i32_Unit
 import org.rustlang.runtime.FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit
 import org.rustlang.runtime.RustCopy
 import threadlocal_jvm_probe.Closure_f2877ad9a9eebfa3
 

class Closure_725caa66ec67483c (var1: Closure_f2877ad9a9eebfa3?) : FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit, RustCopy {
    var arg0: Closure_f2877ad9a9eebfa3?
    
    init {
        this.arg0 = var1
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.Closure_725caa66ec67483c(org.rustlang.runtime.Pointer.copyManagedValue(this.arg0) as Closure_f2877ad9a9eebfa3?)
    }
    
    @Override override fun call(): Result_i32_Unit {
        return thread_local.mono.Mono_9be.Closure_725caa66ec67483c(this)
    }
    
    companion object {
        fun call(var0: thread_local.Closure_725caa66ec67483c): Result_i32_Unit {
            return var0.call()
        }
    }}
