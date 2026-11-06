package thread_local.mono

import org.rustlang.core.result.Result_Refi32_Unit
 import threadlocal_jvm_probe.Closure_6d2b31d95fe29559
 

object Mono_650 {
    fun `get_or$650c4793ff7887ca$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long, var5: Closure_6d2b31d95fe29559?): org.rustlang.runtime.Pointer? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var var5: Closure_6d2b31d95fe29559? = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var5 = Closure_6d2b31d95fe29559()
        thread_local.Closure_a7ee33d39c48864b(var5)
        var5 = Closure_6d2b31d95fe29559()
        val var11: thread_local.Closure_a7ee33d39c48864b = thread_local.Closure_a7ee33d39c48864b(var5)
        val var12: Result_Refi32_Unit? = thread_local.mono.Mono_ded.`get_or_try$ded45a1603b24ff0`(var0, var11)
        val var13: Result_Refi32_Unit? = var12
        return thread_local.mono.Mono_379.`unchecked_unwrap_ok$379fc9f66b6381b7`(var13)
    }
    
    fun `get_or$650c4793ff7887ca`(var0: org.rustlang.runtime.Pointer?, var1: Closure_6d2b31d95fe29559?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_650.`get_or$650c4793ff7887ca$relative`(var0, 0L, 0L, var1)
    }
}
