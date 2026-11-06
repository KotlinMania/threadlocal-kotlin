package thread_local.mono

import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.mono.Mono_31e
 import org.rustlang.core.mono.Mono_a24
 import org.rustlang.core.ops.control_flow.ControlFlow_core_result_Result_Void_RefStr_i32
 import org.rustlang.core.option.Option_Refi32
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.core.result.Result_Refi32_RefStr
 import org.rustlang.core.result.Result_Void_RefStr
 import org.rustlang.runtime.Utf8View
 import threadlocal_jvm_probe.Closure_d77686d0d7cb6b69
 

object Mono_aef {
     // $VF: synthetic method
    private fun _constant_factory_8809e10308edcd72_0(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        212, 
        32, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_3132236d16e2a41b_1(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::9262c06295d33c17", 
        thread_local.mono.Mono_aef._constant_factory_8809e10308edcd72_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_3132236d16e2a41b_2(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_aef#3132236d16e2a41b", "_constant_factory_3132236d16e2a41b_1") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: Could not inline inconsistent finally blocks
 // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    fun `get_or_try$aefaf6f76488cac5$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long, var5: Closure_d77686d0d7cb6b69?): Result_Refi32_RefStr? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var var6: kotlin.Boolean = true
        
        label2232@ {
            try {
                var488 = thread_local._rj_c_7468726561645f6964.get()
            }catch (var482: Throwable) {
                break@label2232 
            }
            
            var6 = true
            
            val var7: thread_local.thread_id.Thread?
            try {
                var7 = var488
            }finally {
                break@label2232 
            }
            
            var7 = var7
            var6 = true
            
            try {
                var7 = org.rustlang.runtime.Pointer.copyManagedValue(var7) as thread_local.thread_id.Thread?
            }finally {
                break@label2232 
            }
            
            var6 = true
            
            try {
                var7 = var7
            }finally {
                break@label2232 
            }
            
            var6 = true
            
            val var8: org.rustlang.runtime.Pointer?
            try {
                var8 = var0
            }finally {
                break@label2232 
            }
            
            var6 = true
            
            try {
                var7 = var7
            }finally {
                break@label2232 
            }
            
            var6 = true
            
            try {
                var508 = thread_local.mono.Mono_dee.`get_inner$deee656b5ea6e8b5`(var8, var7)
            }finally {
                break@label2232 
            }
            
            label2233@ {
                val var524: Option_Refi32? = var508
                var var9: kotlin.Long = Option_Refi32._unionDiscriminant(var524)
                val var11: kotlin.Boolean
                val var525: Result_Refi32_RefStr?
                if (var9 != 1L) {
                    if (var9 != 0L) {
                        break@label2233 
                    }
                    
                    Closure_d77686d0d7cb6b69()
                    var6 = false
                    
                    try {
                        Closure_d77686d0d7cb6b69()
                    }finally {
                        break@label2232 
                    }
                    
                    var6 = false
                    
                    try {
                        var509 = threadlocal_jvm_probe.mono.Mono_ec1.Closure_d77686d0d7cb6b69()
                    }finally {
                        break@label2232 
                    }
                    
                    var6 = false
                    
                    try {
                        var510 = var509
                    }finally {
                        break@label2232 
                    }
                    
                    var6 = false
                    
                    try {
                        var511 = Mono_31e.`branch$31eaf426b34fd52f`(var510)
                    }finally {
                        break@label2232 
                    }
                    
                    var var12: ControlFlow_core_result_Result_Void_RefStr_i32.Continue = var511
                    var9 = ControlFlow_core_result_Result_Void_RefStr_i32._unionDiscriminant(var12)
                    if (var9 == 0L) {
                        var12 = var511
                        var12 = var12 as ControlFlow_core_result_Result_Void_RefStr_i32.Continue
                        val var13: kotlin.Int = var12.value
                        var6 = false
                        
                        try {
                            var492 = var488
                        }finally {
                            break@label2232 
                        }
                        
                        val var493: thread_local.thread_id.Thread? = var492
                        var6 = false
                        
                        try {
                            var494 = org.rustlang.runtime.Pointer.copyManagedValue(var493)
                        }finally {
                            break@label2232 
                        }
                        
                        var6 = false
                        
                        try {
                            var495 = var494 as thread_local.thread_id.Thread?
                        }finally {
                            break@label2232 
                        }
                        
                        var6 = false
                        
                        try {
                            var0 = var0
                        }finally {
                            break@label2232 
                        }
                        
                        var6 = false
                        
                        try {
                            var496 = var495
                        }finally {
                            break@label2232 
                        }
                        
                        var6 = false
                        
                        try {
                            var499 = thread_local.mono.Mono_d8d.`insert$d8d61639eb4ad4ba`(var0, var496, var13)
                        }finally {
                            break@label2232 
                        }
                        
                        val var500: org.rustlang.runtime.Pointer? = var499
                        val var501: Result_Refi32_RefStr.Ok = Result_Refi32_RefStr.Ok(var500)
                        val var502: Result_Refi32_RefStr? = var501
                        val var503: Result_Refi32_RefStr? = var502
                        val var485: Result_Refi32_RefStr? = var503
                        return var485
                    }
                    
                    if (var9 != 1L) {
                        break@label2233 
                    }
                    
                    val var512: ControlFlow_core_result_Result_Void_RefStr_i32? = var511
                    val var513: ControlFlow_core_result_Result_Void_RefStr_i32.Break = var512 as ControlFlow_core_result_Result_Void_RefStr_i32.Break
                    val var514: Result_Void_RefStr? = var513.value
                    val var515: Result_Void_RefStr? = var514
                    var6 = false
                    
                    try {
                        var516 = org.rustlang.runtime.Pointer.copyManagedValue(var515)
                    }finally {
                        break@label2232 
                    }
                    
                    var6 = false
                    
                    try {
                        var517 = var516 as Result_Void_RefStr?
                    }finally {
                        break@label2232 
                    }
                    
                    var6 = false
                    
                    try {
                        var489 = thread_local.mono.Mono_aef._constant_shared_3132236d16e2a41b_2()
                    }finally {
                        break@label2232 
                    }
                    
                    var6 = false
                    
                    try {
                        var490 = Mono_a24.`from_residual$a24d1973db180fa0`(var517, var489)
                    }finally {
                        break@label2232 
                    }
                    
                    val var491: Result_Refi32_RefStr? = var490
                    var525 = var491
                    var11 = false
                } else {
                    val var518: Option_Refi32? = var508
                    val var519: Option_Refi32.Some = var518 as Option_Refi32.Some
                    val var520: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.materializeRelative(var519.value, var519.`value$rcj$elementOffset`, var519.`value$rcj$byteOffset`)
                    val var521: Result_Refi32_RefStr.Ok = Result_Refi32_RefStr.Ok(var520)
                    val var522: Result_Refi32_RefStr? = var521
                    val var523: Result_Refi32_RefStr? = var522
                    var525 = var523
                    var11 = true
                }
                
                val var529: Result_Refi32_RefStr?
                if (var11) {
                    var529 = var525
                } else {
                    var529 = var525
                }
                
                return var529
            }
            
            val var486: String = "Unreachable code reached"
            val var487: RuntimeException = RuntimeException(var486)
            throw var487
        }
        
        val var497: Throwable
        if (var6) {
            var497 = var482
        } else {
            var497 = var482
        }
        
        val var498: Throwable = var497
        throw var498
    }
    
    fun `get_or_try$aefaf6f76488cac5`(var0: org.rustlang.runtime.Pointer?, var1: Closure_d77686d0d7cb6b69?): Result_Refi32_RefStr? {
        return thread_local.mono.Mono_aef.`get_or_try$aefaf6f76488cac5$relative`(var0, 0L, 0L, var1)
    }
}
