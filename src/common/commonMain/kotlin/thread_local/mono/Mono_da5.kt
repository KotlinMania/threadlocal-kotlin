package thread_local.mono

object Mono_da5 {
     // $VF: Could not inline inconsistent finally blocks
 // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    fun `into_iter$da59ff0fd065c41b`(var0: thread_local.ThreadLocal_i32?): thread_local.IntoIter_i32 {
        var var0: thread_local.ThreadLocal_i32? = var0
        var var1: thread_local.RawIter?
        try {
            var1 = thread_local.thread_local.`new$76da5e3022d0afa1`()
        }catch (var9: Throwable) {
            var0 = var0
            val var2: String = "thread_local/ThreadLocal_i32"
            val var3: String = "drop"
            val var4: String = "(Lthread_local/ThreadLocal_i32;)V"
            val var5: String = "_rust_drop_fields"
            var0 = var0
            org.rustlang.runtime.Pointer.dropAdtWithCleanup(var0, var2, var3, var4, var5)
            throw var9
        }
        
        val var13: thread_local.ThreadLocal_i32? = var0
        var1 = var1
        return thread_local.IntoIter_i32(var13, var1)
    }
}
