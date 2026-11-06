package thread_local.mono

import threadlocal_jvm_probe.Closure_f2877ad9a9eebfa3
 

object Mono_27a {
    fun `get_or$27a6104b285fbbb9$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: Closure_f2877ad9a9eebfa3?): org.rustlang.runtime.Pointer? {
        var var0: org.rustlang.runtime.Pointer = var0
        var var5: Closure_f2877ad9a9eebfa3? = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var0 = var0.projectStructField(
        "thread_local/cached/CachedThreadLocal_i32", "inner", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
        )
        var5 = Closure_f2877ad9a9eebfa3()
        var5 = var5
        var5 = org.rustlang.runtime.Pointer.copyManagedValue(var5) as Closure_f2877ad9a9eebfa3?
        var5 = var5
        return thread_local.mono.Mono_358.`get_or$358333352c4ac464`(var0, var5)
    }
    
    fun `get_or$27a6104b285fbbb9`(var0: org.rustlang.runtime.Pointer, var1: Closure_f2877ad9a9eebfa3?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_27a.`get_or$27a6104b285fbbb9$relative`(var0, 0L, 0L, var1)
    }
}
