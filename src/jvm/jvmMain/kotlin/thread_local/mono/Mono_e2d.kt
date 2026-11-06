package thread_local.mono

object Mono_e2d {
    fun `into_iter$e2d8492cac267d2d`(var0: thread_local.cached.CachedThreadLocal_i32): thread_local.cached.CachedIntoIter_i32 {
        val var2: thread_local.ThreadLocal_i32? = var0.inner
        val var3: thread_local.IntoIter_i32 = thread_local.mono.Mono_da5.`into_iter$da59ff0fd065c41b`(var2)
        val var4: thread_local.IntoIter_i32 = var3
        return thread_local.cached.CachedIntoIter_i32(var4)
    }
}
