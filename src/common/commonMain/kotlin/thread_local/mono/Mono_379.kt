package thread_local.mono

import org.rustlang.core._rj_c_68696e74
 import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.core.result.Result_Refi32_Unit
 import org.rustlang.runtime.Utf8View
 

object Mono_379 {
     // $VF: synthetic method
    private fun _constant_factory_9e2228ccff13212d_0(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/unreachable.rs"
        )
        ), 
        47, 
        23, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_8f10f8f73f68693a_1(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::21602f5ac594b290", 
        thread_local.mono.Mono_379._constant_factory_9e2228ccff13212d_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_8f10f8f73f68693a_2(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_379#8f10f8f73f68693a", "_constant_factory_8f10f8f73f68693a_1") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: Could not inline inconsistent finally blocks
 // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    fun `unchecked_unwrap_ok$379fc9f66b6381b7`(var0: Result_Refi32_Unit?): org.rustlang.runtime.Pointer? {
        var var0: Result_Refi32_Unit? = var0
        var var1: kotlin.Long = Result_Refi32_Unit._unionDiscriminant(var0)
        if (var1 != 0L) {
            if (var1 == 1L) {
                var var5: Result_Refi32_Unit? = var0
                var var4: Result_Refi32_Unit? = var5
                
                label260@ {
                    try {
                        var51 = thread_local.mono.Mono_379._constant_shared_8f10f8f73f68693a_2()
                    }catch (var38: Throwable) {
                        break@label260 
                    }
                    
                    var var3: Result_Refi32_Unit? = var0
                    var4 = var3
                    
                    try {
                        _rj_c_68696e74.unreachable_unchecked(var51)
                    }finally {
                        break@label260 
                    }
                    
                    var3 = var0
                    var4 = var3
                    
                    try {
                        var43 = "Diverging Rust call returned unexpectedly"
                    }finally {
                        break@label260 
                    }
                    
                    var5 = var0
                    var4 = var5
                    
                    try {
                        var53 = AssertionError(var43)
                    }finally {
                        break@label260 
                    }
                    
                    var0 = var0
                    var4 = var0
                    
                    label232@try {
                        throw var53
                    }finally {
                        break@label232 
                    }
                }
                
                var4 = var4
                var1 = Result_Refi32_Unit._unionDiscriminant(var4)
                val var54: Throwable
                if (var1 != 0L) {
                    var54 = var38
                } else {
                    var54 = var38
                }
                
                val var55: Throwable = var54
                throw var55
            }
        } else {
            val var44: Result_Refi32_Unit? = var0
            var var45: Result_Refi32_Unit = var44 as Result_Refi32_Unit.Ok
            var var49: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.materializeRelative(var45.value, var45.`value$rcj$elementOffset`, var45.`value$rcj$byteOffset`)
            var45 = var45
            var1 = Result_Refi32_Unit._unionDiscriminant(var45)
            val var47: org.rustlang.runtime.Pointer? = var49
            if (var1 == 0L) {
                val var59: org.rustlang.runtime.Pointer? = var47
                return var59
            }
            
            if (var1 == 1L) {
                var49 = var49
                val var58: org.rustlang.runtime.Pointer? = var49
                return var58
            }
        }
        
        val var56: String = "Unreachable code reached"
        val var57: RuntimeException = RuntimeException(var56)
        throw var57
    }
}
