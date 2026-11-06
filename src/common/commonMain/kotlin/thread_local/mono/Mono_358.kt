package thread_local.mono

import org.rustlang.core.result.Result_Refi32_Unit
 import threadlocal_jvm_probe.Closure_f2877ad9a9eebfa3
 

object Mono_358 {
    fun `get_or$358333352c4ac464$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long, var5: Closure_f2877ad9a9eebfa3?): org.rustlang.runtime.Pointer? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var var5: Closure_f2877ad9a9eebfa3? = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var5 = Closure_f2877ad9a9eebfa3()
        thread_local.Closure_725caa66ec67483c(var5)
        var5 = Closure_f2877ad9a9eebfa3()
        val var11: thread_local.Closure_725caa66ec67483c = thread_local.Closure_725caa66ec67483c(var5)
        val var12: Result_Refi32_Unit? = thread_local.mono.Mono_ec5.`get_or_try$ec55b9aab7b8653e`(var0, var11)
        val var13: Result_Refi32_Unit? = var12
        return thread_local.mono.Mono_379.`unchecked_unwrap_ok$379fc9f66b6381b7`(var13)
    }
    
    fun `get_or$358333352c4ac464`(var0: org.rustlang.runtime.Pointer?, var1: Closure_f2877ad9a9eebfa3?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_358.`get_or$358333352c4ac464$relative`(var0, 0L, 0L, var1)
    }
}
