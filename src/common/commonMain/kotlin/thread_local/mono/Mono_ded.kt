package thread_local.mono

import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.ops.control_flow.ControlFlow_core_result_Result_Void_Unit_i32
 import org.rustlang.core.option.Option_Refi32
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.core.result.Result_Refi32_Unit
 import org.rustlang.core.result.Result_Void_Unit
 import org.rustlang.runtime.Utf8View
 import threadlocal_jvm_probe.Closure_6d2b31d95fe29559
 

object Mono_ded {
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
        thread_local.mono.Mono_ded._constant_factory_8809e10308edcd72_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_3132236d16e2a41b_2(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_ded#3132236d16e2a41b", "_constant_factory_3132236d16e2a41b_1") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: Could not inline inconsistent finally blocks
 // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    fun `get_or_try$ded45a1603b24ff0$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long, var5: thread_local.Closure_a7ee33d39c48864b?): Result_Refi32_Unit? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var var6: kotlin.Boolean = true
        
        label2757@ {
            try {
                var626 = thread_local._rj_c_7468726561645f6964.get()
            }catch (var620: Throwable) {
                break@label2757 
            }
            
            var6 = true
            
            val var7: thread_local.thread_id.Thread?
            try {
                var7 = var626
            }finally {
                break@label2757 
            }
            
            var7 = var7
            var6 = true
            
            try {
                var7 = org.rustlang.runtime.Pointer.copyManagedValue(var7) as thread_local.thread_id.Thread?
            }finally {
                break@label2757 
            }
            
            var6 = true
            
            try {
                var7 = var7
            }finally {
                break@label2757 
            }
            
            var6 = true
            
            val var8: org.rustlang.runtime.Pointer?
            try {
                var8 = var0
            }finally {
                break@label2757 
            }
            
            var6 = true
            
            try {
                var7 = var7
            }finally {
                break@label2757 
            }
            
            var6 = true
            
            try {
                var642 = thread_local.mono.Mono_dee.`get_inner$deee656b5ea6e8b5`(var8, var7)
            }finally {
                break@label2757 
            }
            
            label2758@ {
                val var667: Option_Refi32? = var642
                var var9: kotlin.Long = Option_Refi32._unionDiscriminant(var667)
                val var11: kotlin.Boolean
                val var668: Result_Refi32_Unit?
                if (var9 != 1L) {
                    if (var9 != 0L) {
                        break@label2758 
                    }
                    
                    val var643: Closure_6d2b31d95fe29559 = Closure_6d2b31d95fe29559()
                    thread_local.Closure_a7ee33d39c48864b(var643)
                    var6 = false
                    
                    try {
                        var644 = Closure_6d2b31d95fe29559()
                    }finally {
                        break@label2757 
                    }
                    
                    var6 = false
                    
                    try {
                        var645 = thread_local.Closure_a7ee33d39c48864b(var644)
                    }finally {
                        break@label2757 
                    }
                    
                    var6 = false
                    
                    try {
                        var646 = thread_local.mono.Mono_793.Closure_a7ee33d39c48864b(var645)
                    }finally {
                        break@label2757 
                    }
                    
                    var6 = false
                    
                    try {
                        var647 = var646
                    }finally {
                        break@label2757 
                    }
                    
                    var6 = false
                    
                    try {
                        var648 = org.rustlang.core.mono.Mono_7ed.`branch$7ed1277c2905b80c`(var647)
                    }finally {
                        break@label2757 
                    }
                    
                    var var12: ControlFlow_core_result_Result_Void_Unit_i32.Continue = var648
                    var9 = ControlFlow_core_result_Result_Void_Unit_i32._unionDiscriminant(var12)
                    if (var9 == 0L) {
                        var12 = var648
                        var12 = var12 as ControlFlow_core_result_Result_Void_Unit_i32.Continue
                        val var13: kotlin.Int = var12.value
                        var6 = false
                        
                        try {
                            var628 = var626
                        }finally {
                            break@label2757 
                        }
                        
                        val var629: thread_local.thread_id.Thread? = var628
                        var6 = false
                        
                        try {
                            var630 = org.rustlang.runtime.Pointer.copyManagedValue(var629)
                        }finally {
                            break@label2757 
                        }
                        
                        var6 = false
                        
                        try {
                            var631 = var630 as thread_local.thread_id.Thread?
                        }finally {
                            break@label2757 
                        }
                        
                        var6 = false
                        
                        try {
                            var0 = var0
                        }finally {
                            break@label2757 
                        }
                        
                        var6 = false
                        
                        try {
                            var632 = var631
                        }finally {
                            break@label2757 
                        }
                        
                        var6 = false
                        
                        try {
                            var633 = thread_local.mono.Mono_d8d.`insert$d8d61639eb4ad4ba`(var0, var632, var13)
                        }finally {
                            break@label2757 
                        }
                        
                        val var634: org.rustlang.runtime.Pointer? = var633
                        val var635: Result_Refi32_Unit.Ok = Result_Refi32_Unit.Ok(var634)
                        val var636: Result_Refi32_Unit? = var635
                        val var637: Result_Refi32_Unit? = var636
                        val var623: Result_Refi32_Unit? = var637
                        return var623
                    }
                    
                    if (var9 != 1L) {
                        break@label2758 
                    }
                    
                    val var649: ControlFlow_core_result_Result_Void_Unit_i32? = var648
                    val var650: ControlFlow_core_result_Result_Void_Unit_i32.Break = var649 as ControlFlow_core_result_Result_Void_Unit_i32.Break
                    val var651: Result_Void_Unit? = var650.value
                    var6 = false
                    
                    try {
                        var652 = Result_Void_Unit.Err()
                    }finally {
                        break@label2757 
                    }
                    
                    val var653: Result_Void_Unit.Err? = var652
                    var6 = false
                    
                    try {
                        var654 = org.rustlang.runtime.Pointer.copyManagedValue(var653)
                    }finally {
                        break@label2757 
                    }
                    
                    var6 = false
                    
                    try {
                        var655 = var654 as Result_Void_Unit.Err?
                    }finally {
                        break@label2757 
                    }
                    
                    var6 = false
                    
                    try {
                        var627 = thread_local.mono.Mono_ded._constant_shared_3132236d16e2a41b_2()
                    }finally {
                        break@label2757 
                    }
                    
                    var6 = false
                    
                    try {
                        var656 = var655
                    }finally {
                        break@label2757 
                    }
                    
                    var6 = false
                    
                    try {
                        var657 = org.rustlang.core.mono.Mono_e18.`from_residual$e18aeed064bc5725`(var656, var627)
                    }finally {
                        break@label2757 
                    }
                    
                    val var658: Result_Refi32_Unit? = var657
                    var668 = var658
                    var11 = false
                } else {
                    val var661: Option_Refi32? = var642
                    val var662: Option_Refi32.Some = var661 as Option_Refi32.Some
                    val var663: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.materializeRelative(var662.value, var662.`value$rcj$elementOffset`, var662.`value$rcj$byteOffset`)
                    val var664: Result_Refi32_Unit.Ok = Result_Refi32_Unit.Ok(var663)
                    val var665: Result_Refi32_Unit? = var664
                    val var666: Result_Refi32_Unit? = var665
                    var668 = var666
                    var11 = true
                }
                
                val var672: Result_Refi32_Unit?
                if (var11) {
                    var672 = var668
                } else {
                    var672 = var668
                }
                
                return var672
            }
            
            val var624: String = "Unreachable code reached"
            val var625: RuntimeException = RuntimeException(var624)
            throw var625
        }
        
        var var659: Throwable
        if (var6) {
            var659 = var620
        } else {
            var659 = var620
        }
        
        var659 = var659
        throw var659
    }
    
    fun `get_or_try$ded45a1603b24ff0`(var0: org.rustlang.runtime.Pointer?, var1: thread_local.Closure_a7ee33d39c48864b?): Result_Refi32_Unit? {
        return thread_local.mono.Mono_ded.`get_or_try$ded45a1603b24ff0$relative`(var0, 0L, 0L, var1)
    }
}
