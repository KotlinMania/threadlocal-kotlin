package thread_local.mono

import org.rustlang.core.result.Result_Refi32_Unit
 

object Mono_5ef {
    fun `get_or$5ef977f5c7fc3cbb$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long): org.rustlang.runtime.Pointer? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        thread_local.Closure_b3ae6de6e859fd10()
        val var5: thread_local.Closure_b3ae6de6e859fd10 = thread_local.Closure_b3ae6de6e859fd10()
        val var8: Result_Refi32_Unit? = thread_local.mono.Mono_c9a.`get_or_try$c9a58c29864aa788`(var0, var5)
        val var9: Result_Refi32_Unit? = var8
        return thread_local.mono.Mono_379.`unchecked_unwrap_ok$379fc9f66b6381b7`(var9)
    }
    
    fun `get_or$5ef977f5c7fc3cbb`(var0: org.rustlang.runtime.Pointer?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_5ef.`get_or$5ef977f5c7fc3cbb$relative`(var0, 0L, 0L)
    }
}
