package thread_local.mono

object Mono_3fa {
    fun `iter$3fa1352d063bdd82$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long): thread_local.Iter_i32 {
        var var0: org.rustlang.runtime.Pointer? = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var var5: thread_local.RawIter = thread_local.thread_local.`new$76da5e3022d0afa1`()
        var0 = var0
        var5 = var5
        return thread_local.Iter_i32(var0, var5)
    }
    
    fun `iter$3fa1352d063bdd82`(var0: org.rustlang.runtime.Pointer?): thread_local.Iter_i32 {
        return thread_local.mono.Mono_3fa.`iter$3fa1352d063bdd82$relative`(var0, 0L, 0L)
    }
}
