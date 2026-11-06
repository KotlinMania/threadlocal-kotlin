package thread_local.mono

import org.rustlang.core.result.Result_Refi32_Unit
 import threadlocal_jvm_probe.Closure_a93d91db702c4b91
 

object Mono_0dc {
    fun `get_or$0dcd205b05ae8334$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long, var5: Closure_a93d91db702c4b91?): org.rustlang.runtime.Pointer? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var var5: Closure_a93d91db702c4b91? = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var5 = Closure_a93d91db702c4b91()
        thread_local.Closure_1396aaac4f34b104(var5)
        var5 = Closure_a93d91db702c4b91()
        val var11: thread_local.Closure_1396aaac4f34b104 = thread_local.Closure_1396aaac4f34b104(var5)
        val var12: Result_Refi32_Unit? = thread_local.mono.Mono_41e.`get_or_try$41e00b207ad7e726`(var0, var11)
        val var13: Result_Refi32_Unit? = var12
        return thread_local.mono.Mono_379.`unchecked_unwrap_ok$379fc9f66b6381b7`(var13)
    }
    
    fun `get_or$0dcd205b05ae8334`(var0: org.rustlang.runtime.Pointer?, var1: Closure_a93d91db702c4b91?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_0dc.`get_or$0dcd205b05ae8334$relative`(var0, 0L, 0L, var1)
    }
}
