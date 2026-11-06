package thread_local.mono

import org.rustlang.core.Tuple_Ptrorg_rustlang_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread
 import org.rustlang.core.mono.Mono_0cd
 import org.rustlang.core.option.Option_thread_local_thread_id_Thread
 

object Mono_644 {
    fun Closure_63ce051f2942be80(var0: Tuple_Ptrorg_rustlang_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread) {
        val var4: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.materializeRelative(var0.field0, var0.`field0$rcj$elementOffset`, var0.`field0$rcj$byteOffset`)
        var var1: Option_thread_local_thread_id_Thread = Option_thread_local_thread_id_Thread.None()
        var1 = var1
        Mono_0cd.`set$0cd7db7059e687ae`(var4, var1)
    }
}
