package thread_local

import org.rustlang.core.Tuple_Ptrthread_local_thread_id_ThreadGuard
 import org.rustlang.runtime.FnPtr_Pointer_to_void
 import org.rustlang.runtime.RustCopy
 

class Closure_1d613c4c37d881a7 : FnPtr_Pointer_to_void, RustCopy {
    var arg0: org.rustlang.runtime.Pointer?
     // $VF: synthetic field
    var `arg0$rcj$elementOffset`: kotlin.Long = 0
     // $VF: synthetic field
    var `arg0$rcj$byteOffset`: kotlin.Long = 0
    
    constructor(var1: org.rustlang.runtime.Pointer?) {
        this.arg0 = var1
    }
    
     // $VF: synthetic method
    constructor(var1: org.rustlang.runtime.Pointer?, var2: kotlin.Long, var4: kotlin.Long) {
        this.arg0 = var1
        this.`arg0$rcj$elementOffset` = var2
        this.`arg0$rcj$byteOffset` = var4
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.Closure_1d613c4c37d881a7(org.rustlang.runtime.Pointer.materializeRelative(this.arg0, this.`arg0$rcj$elementOffset`, this.`arg0$rcj$byteOffset`))
    }
    
    @Override override fun call(var1: org.rustlang.runtime.Pointer?) {
        val var2: Tuple_Ptrthread_local_thread_id_ThreadGuard = Tuple_Ptrthread_local_thread_id_ThreadGuard(var1)
        thread_local.mono.Mono_e5a.Closure_1d613c4c37d881a7(this, var2)
    }
    
    companion object {
        fun call(var0: thread_local.Closure_1d613c4c37d881a7, var1: org.rustlang.runtime.Pointer?) {
            var0.call(var1)
        }
    }}
