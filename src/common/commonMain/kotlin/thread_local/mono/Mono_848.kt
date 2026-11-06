package thread_local.mono

object Mono_848 {
    fun `into_iter$848a34c3bd549b56$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long): thread_local.IterMut_i32 {
        var var0: org.rustlang.runtime.Pointer? = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        return thread_local.mono.Mono_97a.`iter_mut$97a3aed9ea8876ca`(var0)
    }
    
    fun `into_iter$848a34c3bd549b56`(var0: org.rustlang.runtime.Pointer?): thread_local.IterMut_i32 {
        return thread_local.mono.Mono_848.`into_iter$848a34c3bd549b56$relative`(var0, 0L, 0L)
    }
}
