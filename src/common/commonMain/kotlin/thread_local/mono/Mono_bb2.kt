package thread_local.mono

import org.rustlang.core.option.Option_Refi32
 

object Mono_bb2 {
    fun `next$bb2d5cedd3a3adca$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long): Option_Refi32? {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        val var5: org.rustlang.runtime.Pointer? = var0.projectStructField("thread_local/Iter_i32", "raw", 8L, 32L, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6")
        var0 = var0
        val var6: String = "thread_local/Iter_i32"
        var var10: thread_local.Iter_i32 = var0.getObjectAs(var6) as thread_local.Iter_i32
        var10 = var10
        val var12: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.materializeRelative(var10.thread_local, var10.`thread_local$rcj$elementOffset`, var10.`thread_local$rcj$byteOffset`)
        return thread_local.mono.Mono_22d.`next$22d8c19d887ff660`(var5, var12)
    }
    
    fun `next$bb2d5cedd3a3adca`(var0: org.rustlang.runtime.Pointer): Option_Refi32? {
        return thread_local.mono.Mono_bb2.`next$bb2d5cedd3a3adca$relative`(var0, 0L, 0L)
    }
}
