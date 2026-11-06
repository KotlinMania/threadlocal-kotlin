package thread_local.mono

import org.rustlang.core.result.Result_Refi32_Unit
 import threadlocal_jvm_probe.Closure_0f8c1a2c99f24853
 

object Mono_5aa {
    fun `get_or$5aa1bceb17247e59$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long, var5: Closure_0f8c1a2c99f24853?): org.rustlang.runtime.Pointer? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var var5: Closure_0f8c1a2c99f24853? = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var5 = Closure_0f8c1a2c99f24853()
        thread_local.Closure_442c63082686f80c(var5)
        var5 = Closure_0f8c1a2c99f24853()
        val var11: thread_local.Closure_442c63082686f80c = thread_local.Closure_442c63082686f80c(var5)
        val var12: Result_Refi32_Unit? = thread_local.mono.Mono_1f1.`get_or_try$1f1debabe7d5a5cb`(var0, var11)
        val var13: Result_Refi32_Unit? = var12
        return thread_local.mono.Mono_379.`unchecked_unwrap_ok$379fc9f66b6381b7`(var13)
    }
    
    fun `get_or$5aa1bceb17247e59`(var0: org.rustlang.runtime.Pointer?, var1: Closure_0f8c1a2c99f24853?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_5aa.`get_or$5aa1bceb17247e59$relative`(var0, 0L, 0L, var1)
    }
}
