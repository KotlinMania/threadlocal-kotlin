package thread_local.mono

import org.rustlang.core.Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread
 import org.rustlang.core.option.Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread
 

object Mono_0d7 {
     // $VF: Could not inline inconsistent finally blocks
 // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    fun `clear$0d795785de6b9a3b$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long) {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var var5: thread_local.ThreadLocal_i32 = thread_local.mono.Mono_a23.`new$a23c7d19b8e6075f`()
        var var6: thread_local.ThreadLocal_i32? = var5
        var var7: thread_local.ThreadLocal_i32? = var6
        
        label477@ {
            label481@ {
                try {
                    var110 = var0
                }catch (var104: Throwable) {
                    break@label481 
                }
                
                val var111: org.rustlang.runtime.Pointer = var110
                var var8: thread_local.ThreadLocal_i32? = var5
                var7 = var8
                
                try {
                    var116 = "thread_local/ThreadLocal_i32"
                }finally {
                    break@label481 
                }
                
                var var9: thread_local.ThreadLocal_i32? = var5
                var7 = var9
                
                try {
                    var9 = var111.getObjectAs(var116) as thread_local.ThreadLocal_i32?
                }finally {
                    break@label481 
                }
                
                var8 = var5
                var7 = var8
                
                try {
                    var8 = var9
                }finally {
                    break@label481 
                }
                
                var9 = var5
                var7 = var9
                
                try {
                    var122 = "thread_local/ThreadLocal_i32"
                }finally {
                    break@label481 
                }
                
                var6 = var5
                var7 = var6
                
                try {
                    var113 = "drop"
                }finally {
                    break@label481 
                }
                
                val var10: thread_local.ThreadLocal_i32? = var5
                var7 = var10
                
                try {
                    var123 = "(Lthread_local/ThreadLocal_i32;)V"
                }finally {
                    break@label481 
                }
                
                val var11: thread_local.ThreadLocal_i32? = var5
                var7 = var11
                
                try {
                    var124 = "_rust_drop_fields"
                }finally {
                    break@label481 
                }
                
                var8 = var8
                val var12: thread_local.ThreadLocal_i32? = var5
                var7 = var12
                
                label444@try {
                    org.rustlang.runtime.Pointer.dropAdtWithCleanup(var8, var122, var113, var123, var124)
                    break@label477 
                }finally {
                    break@label444 
                }
            }
            
            var0 = var0
            var0 = var0
            var7 = var7
            var7 = var7
            var0.set(var7)
            throw var104
        }
        
        var var125: org.rustlang.runtime.Pointer = var0
        var125 = var125
        var5 = var5
        var5 = var5
        var125.set(var5)
    }
    
    fun `clear$0d795785de6b9a3b`(var0: org.rustlang.runtime.Pointer) {
        thread_local.mono.Mono_0d7.`clear$0d795785de6b9a3b$relative`(var0, 0L, 0L)
    }
    
    fun Closure_b275bb3698bd9482(
    var0: Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread
    ): org.rustlang.runtime.Pointer? {
        val var5: Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread? = var0.field0
        val var1: org.rustlang.runtime.Pointer? = thread_local.thread_id.THREAD.`__RUST_STD_INTERNAL_VAL$fdae8e654b9477a5$Static`.__RUST_STD_INTERNAL_VAL
        val var6: Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread? = var5
        var var7: Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread? = org.rustlang.runtime.Pointer.copyManagedValue(
        var6
        ) as Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread?
        var7 = var7
        val var2: thread_local.Closure_fff852e3be0243b9 = thread_local.Closure_fff852e3be0243b9()
        return org.rustlang.std.mono.Mono_784.`get$7841bcb4dc3a67a1`(var1, var7, var2)
    }
}
