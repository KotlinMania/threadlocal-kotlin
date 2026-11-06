package thread_local

class Closure_442c63082686f80c (var1: Closure_0f8c1a2c99f24853?) : FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit, RustCopy {
    var arg0: Closure_0f8c1a2c99f24853?
    
    init {
        this.arg0 = var1
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.Closure_442c63082686f80c(org.rustlang.runtime.Pointer.copyManagedValue(this.arg0) as Closure_0f8c1a2c99f24853?)
    }
    
    @Override override fun call(): Result_i32_Unit {
        return thread_local.mono.Mono_a02.Closure_442c63082686f80c(this)
    }
    
    companion object {
        fun call(var0: thread_local.Closure_442c63082686f80c): Result_i32_Unit {
            return var0.call()
        }
    }}
