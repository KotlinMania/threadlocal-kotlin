package thread_local.mono

object Mono_a22 {
    fun `get_or$a225181ddc273ad1$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long): org.rustlang.runtime.Pointer? {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var0 = var0.projectStructField(
        "thread_local/cached/CachedThreadLocal_i32", "inner", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
        )
        return thread_local.mono.Mono_5ef.`get_or$5ef977f5c7fc3cbb`(var0)
    }
    
    fun `get_or$a225181ddc273ad1`(var0: org.rustlang.runtime.Pointer): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_a22.`get_or$a225181ddc273ad1$relative`(var0, 0L, 0L)
    }
}
