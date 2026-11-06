package thread_local.mono

import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.ops.control_flow.ControlFlow_core_result_Result_Void_Unit_i32
 import org.rustlang.core.option.Option_Refi32
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.core.result.Result_Refi32_Unit
 import org.rustlang.core.result.Result_Void_Unit
 import org.rustlang.runtime.Utf8View
 

object Mono_c9a {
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
        thread_local.mono.Mono_c9a._constant_factory_8809e10308edcd72_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_3132236d16e2a41b_2(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_c9a#3132236d16e2a41b", "_constant_factory_3132236d16e2a41b_1") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: Could not inline inconsistent finally blocks
 // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    fun `get_or_try$c9a58c29864aa788$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long, var5: thread_local.Closure_b3ae6de6e859fd10?): Result_Refi32_Unit? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var var6: kotlin.Boolean = true
        
        label2576@ {
            try {
                var578 = thread_local._rj_c_7468726561645f6964.get()
            }catch (var572: Throwable) {
                break@label2576 
            }
            
            var6 = true
            
            val var7: thread_local.thread_id.Thread?
            try {
                var7 = var578
            }finally {
                break@label2576 
            }
            
            var7 = var7
            var6 = true
            
            try {
                var7 = org.rustlang.runtime.Pointer.copyManagedValue(var7) as thread_local.thread_id.Thread?
            }finally {
                break@label2576 
            }
            
            var6 = true
            
            try {
                var7 = var7
            }finally {
                break@label2576 
            }
            
            var6 = true
            
            val var8: org.rustlang.runtime.Pointer?
            try {
                var8 = var0
            }finally {
                break@label2576 
            }
            
            var6 = true
            
            try {
                var7 = var7
            }finally {
                break@label2576 
            }
            
            var6 = true
            
            try {
                var594 = thread_local.mono.Mono_dee.`get_inner$deee656b5ea6e8b5`(var8, var7)
            }finally {
                break@label2576 
            }
            
            label2577@ {
                val var617: Option_Refi32? = var594
                var var9: kotlin.Long = Option_Refi32._unionDiscriminant(var617)
                val var11: kotlin.Boolean
                val var618: Result_Refi32_Unit?
                if (var9 != 1L) {
                    if (var9 != 0L) {
                        break@label2577 
                    }
                    
                    thread_local.Closure_b3ae6de6e859fd10()
                    var6 = false
                    
                    try {
                        var595 = thread_local.Closure_b3ae6de6e859fd10()
                    }finally {
                        break@label2576 
                    }
                    
                    var6 = false
                    
                    try {
                        var596 = thread_local.mono.Mono_be5.Closure_b3ae6de6e859fd10(var595)
                    }finally {
                        break@label2576 
                    }
                    
                    var6 = false
                    
                    try {
                        var597 = var596
                    }finally {
                        break@label2576 
                    }
                    
                    var6 = false
                    
                    try {
                        var598 = org.rustlang.core.mono.Mono_7ed.`branch$7ed1277c2905b80c`(var597)
                    }finally {
                        break@label2576 
                    }
                    
                    var var12: ControlFlow_core_result_Result_Void_Unit_i32.Continue = var598
                    var9 = ControlFlow_core_result_Result_Void_Unit_i32._unionDiscriminant(var12)
                    if (var9 == 0L) {
                        var12 = var598
                        var12 = var12 as ControlFlow_core_result_Result_Void_Unit_i32.Continue
                        val var13: kotlin.Int = var12.value
                        var6 = false
                        
                        try {
                            var580 = var578
                        }finally {
                            break@label2576 
                        }
                        
                        val var581: thread_local.thread_id.Thread? = var580
                        var6 = false
                        
                        try {
                            var582 = org.rustlang.runtime.Pointer.copyManagedValue(var581)
                        }finally {
                            break@label2576 
                        }
                        
                        var6 = false
                        
                        try {
                            var583 = var582 as thread_local.thread_id.Thread?
                        }finally {
                            break@label2576 
                        }
                        
                        var6 = false
                        
                        try {
                            var0 = var0
                        }finally {
                            break@label2576 
                        }
                        
                        var6 = false
                        
                        try {
                            var584 = var583
                        }finally {
                            break@label2576 
                        }
                        
                        var6 = false
                        
                        try {
                            var585 = thread_local.mono.Mono_d8d.`insert$d8d61639eb4ad4ba`(var0, var584, var13)
                        }finally {
                            break@label2576 
                        }
                        
                        val var586: org.rustlang.runtime.Pointer? = var585
                        val var587: Result_Refi32_Unit.Ok = Result_Refi32_Unit.Ok(var586)
                        val var588: Result_Refi32_Unit? = var587
                        val var589: Result_Refi32_Unit? = var588
                        val var575: Result_Refi32_Unit? = var589
                        return var575
                    }
                    
                    if (var9 != 1L) {
                        break@label2577 
                    }
                    
                    val var599: ControlFlow_core_result_Result_Void_Unit_i32? = var598
                    val var600: ControlFlow_core_result_Result_Void_Unit_i32.Break = var599 as ControlFlow_core_result_Result_Void_Unit_i32.Break
                    val var601: Result_Void_Unit? = var600.value
                    var6 = false
                    
                    try {
                        var602 = Result_Void_Unit.Err()
                    }finally {
                        break@label2576 
                    }
                    
                    val var603: Result_Void_Unit.Err? = var602
                    var6 = false
                    
                    try {
                        var604 = org.rustlang.runtime.Pointer.copyManagedValue(var603)
                    }finally {
                        break@label2576 
                    }
                    
                    var6 = false
                    
                    try {
                        var605 = var604 as Result_Void_Unit.Err?
                    }finally {
                        break@label2576 
                    }
                    
                    var6 = false
                    
                    try {
                        var579 = thread_local.mono.Mono_c9a._constant_shared_3132236d16e2a41b_2()
                    }finally {
                        break@label2576 
                    }
                    
                    var6 = false
                    
                    try {
                        var606 = var605
                    }finally {
                        break@label2576 
                    }
                    
                    var6 = false
                    
                    try {
                        var607 = org.rustlang.core.mono.Mono_e18.`from_residual$e18aeed064bc5725`(var606, var579)
                    }finally {
                        break@label2576 
                    }
                    
                    val var608: Result_Refi32_Unit? = var607
                    var618 = var608
                    var11 = false
                } else {
                    val var611: Option_Refi32? = var594
                    val var612: Option_Refi32.Some = var611 as Option_Refi32.Some
                    val var613: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.materializeRelative(var612.value, var612.`value$rcj$elementOffset`, var612.`value$rcj$byteOffset`)
                    val var614: Result_Refi32_Unit.Ok = Result_Refi32_Unit.Ok(var613)
                    val var615: Result_Refi32_Unit? = var614
                    val var616: Result_Refi32_Unit? = var615
                    var618 = var616
                    var11 = true
                }
                
                val var622: Result_Refi32_Unit?
                if (var11) {
                    var622 = var618
                } else {
                    var622 = var618
                }
                
                return var622
            }
            
            val var576: String = "Unreachable code reached"
            val var577: RuntimeException = RuntimeException(var576)
            throw var577
        }
        
        var var609: Throwable
        if (var6) {
            var609 = var572
        } else {
            var609 = var572
        }
        
        var609 = var609
        throw var609
    }
    
    fun `get_or_try$c9a58c29864aa788`(var0: org.rustlang.runtime.Pointer?, var1: thread_local.Closure_b3ae6de6e859fd10?): Result_Refi32_Unit? {
        return thread_local.mono.Mono_c9a.`get_or_try$c9a58c29864aa788$relative`(var0, 0L, 0L, var1)
    }
}
