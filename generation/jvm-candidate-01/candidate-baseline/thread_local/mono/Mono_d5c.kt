package thread_local.mono

import org.rustlang.core.option.Option_Refi32
 

object Mono_d5c {
    fun `get$d5c2989ec7628894$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long): Option_Refi32? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var var5: thread_local.thread_id.Thread? = thread_local._rj_c_7468726561645f6964.get()
        var0 = var0
        var5 = var5
        return thread_local.mono.Mono_dee.`get_inner$deee656b5ea6e8b5`(var0, var5)
    }
    
    fun `get$d5c2989ec7628894`(var0: org.rustlang.runtime.Pointer?): Option_Refi32? {
        return thread_local.mono.Mono_d5c.`get$d5c2989ec7628894$relative`(var0, 0L, 0L)
    }
}
