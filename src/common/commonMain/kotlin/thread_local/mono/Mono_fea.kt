package thread_local.mono

import org.rustlang.core.result.Result_Refi32_RefStr
 import threadlocal_jvm_probe.Closure_fac561dba6447bf5
 

object Mono_fea {
    fun `get_or_try$feafc0e293cbbad6$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: Closure_fac561dba6447bf5?): Result_Refi32_RefStr? {
        var var0: org.rustlang.runtime.Pointer = var0
        var var5: Closure_fac561dba6447bf5? = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var0 = var0.projectStructField(
        "thread_local/cached/CachedThreadLocal_i32", "inner", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
        )
        var5 = Closure_fac561dba6447bf5()
        var5 = var5
        var5 = org.rustlang.runtime.Pointer.copyManagedValue(var5) as Closure_fac561dba6447bf5?
        var5 = var5
        return thread_local.mono.Mono_e6b.`get_or_try$e6b3bae3956ed04e`(var0, var5)
    }
    
    fun `get_or_try$feafc0e293cbbad6`(var0: org.rustlang.runtime.Pointer, var1: Closure_fac561dba6447bf5?): Result_Refi32_RefStr? {
        return thread_local.mono.Mono_fea.`get_or_try$feafc0e293cbbad6$relative`(var0, 0L, 0L, var1)
    }
}
