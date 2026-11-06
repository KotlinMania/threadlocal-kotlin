package thread_local.mono

object Mono_f85 {
    fun `clear$f8574cee548ed0af$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long) {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var0 = var0.projectStructField(
        "thread_local/cached/CachedThreadLocal_i32", "inner", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
        )
        thread_local.mono.Mono_0d7.`clear$0d795785de6b9a3b`(var0)
    }
    
    fun `clear$f8574cee548ed0af`(var0: org.rustlang.runtime.Pointer) {
        thread_local.mono.Mono_f85.`clear$f8574cee548ed0af$relative`(var0, 0L, 0L)
    }
}
