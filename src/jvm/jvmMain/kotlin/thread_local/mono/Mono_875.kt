package thread_local.mono

import org.rustlang.core.Tuple_Ptrorg_rustlang_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread
 import org.rustlang.core.option.Option_thread_local_thread_id_Thread
 

object Mono_875 {
    fun Closure_483d68dab6e326be(var0: Tuple_Ptrorg_rustlang_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread): thread_local.thread_id.Thread? {
        val var8: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.materializeRelative(var0.field0, var0.`field0$rcj$elementOffset`, var0.`field0$rcj$byteOffset`)
        var var1: Option_thread_local_thread_id_Thread.Some = org.rustlang.core.mono.Mono_fb7.`get$fb7fe610d91df1b7`(var8)
        val var2: Option_thread_local_thread_id_Thread? = var1
        val var3: kotlin.Long = Option_thread_local_thread_id_Thread._unionDiscriminant(var2)
        val var22: thread_local.thread_id.Thread?
        if (var3 != 1L) {
            if (var3 != 0L) {
                val var23: String = "Unreachable code reached"
                val var24: RuntimeException = RuntimeException(var23)
                throw var24
            }
            
            val var9: org.rustlang.runtime.Pointer? = var8
            val var10: thread_local.thread_id.Thread? = thread_local._rj_c_7468726561645f6964.get_slow(var9)
            val var11: thread_local.thread_id.Thread? = var10
            var22 = var11
        } else {
            var1 = var1
            var1 = var1 as Option_thread_local_thread_id_Thread.Some
            val var14: thread_local.thread_id.Thread? = var1.value
            val var15: thread_local.thread_id.Thread? = var14
            var threadx: thread_local.thread_id.Thread? = org.rustlang.runtime.Pointer.copyManagedValue(var15) as thread_local.thread_id.Thread?
            threadx = threadx
            threadx = threadx
            threadx = org.rustlang.runtime.Pointer.copyManagedValue(threadx) as thread_local.thread_id.Thread?
            threadx = threadx
            threadx = threadx
            var22 = threadx
        }
        
        return var22
    }
}
