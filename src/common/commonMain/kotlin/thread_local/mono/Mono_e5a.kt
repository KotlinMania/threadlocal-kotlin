package thread_local.mono

import org.rustlang.core.Tuple_Ptrthread_local_thread_id_ThreadGuard
 

object Mono_e5a {
    fun Closure_1d613c4c37d881a7(var0: thread_local.Closure_1d613c4c37d881a7, var1: Tuple_Ptrthread_local_thread_id_ThreadGuard) {
        val var7: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.materializeRelative(var1.field0, var1.`field0$rcj$elementOffset`, var1.`field0$rcj$byteOffset`)
        val var8: org.rustlang.runtime.Pointer? = var7.projectStructField(
        "thread_local/thread_id/ThreadGuard", "id", 0L, 8L, "org/rustlang/core/cell/PointerCodec_core_cell_Cell_of_usize_8bytes_9b1390268c"
        )
        val var6: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.materializeRelative(var0.arg0, var0.`arg0$rcj$elementOffset`, var0.`arg0$rcj$byteOffset`)
        var var2: kotlin.Long = var6.getI64()
        var2 = var2
        var2 = var2
        org.rustlang.core.mono.Mono_cef.`set$cef39895eb2c8d21`(var8, var2)
    }
}
