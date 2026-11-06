package thread_local

import org.rustlang.runtime.FnPtr_Pointer_to_void
 import org.rustlang.runtime.RustCopy
 import org.rustlang.runtime.StaticFunctionPointer
 

class `FnPtrImpl_org_rustlang_std_mono_Mono_69d_destroy_value$69d7ea93d33e031b_FnPtr_Pointer_to_void`

: FnPtr_Pointer_to_void, StaticFunctionPointer, RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.`FnPtrImpl_org_rustlang_std_mono_Mono_69d_destroy_value$69d7ea93d33e031b_FnPtr_Pointer_to_void`()
    }
    
    @Override override fun `call$relative`(var1: org.rustlang.runtime.Pointer?, var2: kotlin.Long, var4: kotlin.Long) {
        var var1: org.rustlang.runtime.Pointer? = var1
        var1 = org.rustlang.runtime.Pointer.materializeRelative(var1, var2, var4)
        org.rustlang.std.mono.Mono_69d.`destroy_value$69d7ea93d33e031b`(var1)
    }
    
    @Override override fun functionPointerIdentity(): String {
        return "org/rustlang/std/mono/Mono_69d::destroy_value$69d7ea93d33e031b:(Lorg/rustlang/runtime/Pointer;)V"
    }
    
    @Override override fun call(var1: org.rustlang.runtime.Pointer?) {
        org.rustlang.std.mono.Mono_69d.`destroy_value$69d7ea93d33e031b`(var1)
    }
    
    companion object {
        fun functionPointerIdentity(var0: thread_local.`FnPtrImpl_org_rustlang_std_mono_Mono_69d_destroy_value$69d7ea93d33e031b_FnPtr_Pointer_to_void`): String {
            return var0.functionPointerIdentity()
        }
        
        fun call(var0: thread_local.`FnPtrImpl_org_rustlang_std_mono_Mono_69d_destroy_value$69d7ea93d33e031b_FnPtr_Pointer_to_void`, var1: org.rustlang.runtime.Pointer?) {
            var0.call(var1)
        }
    }}
