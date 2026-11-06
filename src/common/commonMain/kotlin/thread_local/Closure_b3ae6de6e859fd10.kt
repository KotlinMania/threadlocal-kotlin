package thread_local

import org.rustlang.core.result.Result_i32_Unit
 import org.rustlang.runtime.FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit
 import org.rustlang.runtime.RustCopy
 

class Closure_b3ae6de6e859fd10 : FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit, RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.Closure_b3ae6de6e859fd10()
    }
    
    @Override override fun call(): Result_i32_Unit {
        return thread_local.mono.Mono_be5.Closure_b3ae6de6e859fd10(this)
    }
    
    companion object {
        fun call(var0: thread_local.Closure_b3ae6de6e859fd10): Result_i32_Unit {
            return var0.call()
        }
    }}
