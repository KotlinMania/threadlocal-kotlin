package thread_local.mono

import org.rustlang.core.result.Result_Refi32_Unit
 import threadlocal_jvm_probe.Closure_0528cb93781be652
 

object Mono_408 {
    fun `get_or$408fe4b147b90125$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long, var5: Closure_0528cb93781be652?): org.rustlang.runtime.Pointer? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var var5: Closure_0528cb93781be652? = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var5 = Closure_0528cb93781be652()
        thread_local.Closure_ba0f57d9a9284cf5(var5)
        var5 = Closure_0528cb93781be652()
        val var11: thread_local.Closure_ba0f57d9a9284cf5 = thread_local.Closure_ba0f57d9a9284cf5(var5)
        val var12: Result_Refi32_Unit? = thread_local.mono.Mono_e39.`get_or_try$e399e93e55200ed6`(var0, var11)
        val var13: Result_Refi32_Unit? = var12
        return thread_local.mono.Mono_379.`unchecked_unwrap_ok$379fc9f66b6381b7`(var13)
    }
    
    fun `get_or$408fe4b147b90125`(var0: org.rustlang.runtime.Pointer?, var1: Closure_0528cb93781be652?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_408.`get_or$408fe4b147b90125$relative`(var0, 0L, 0L, var1)
    }
}
