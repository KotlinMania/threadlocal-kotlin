package thread_local

import org.rustlang.core.Tuple_u64_bool
 import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.panicking.panic_const
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.runtime.Utf8View
 

object thread_local {
     // $VF: synthetic method
    private fun _constant_factory_bf54bb0597387c9f_0(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        421, 
        9, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_2880a8e2d5b92bb2_1(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::b1e92860caf09e7a", 
        thread_local.thread_local._constant_factory_bf54bb0597387c9f_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_2880a8e2d5b92bb2_2(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/thread_local#2880a8e2d5b92bb2", "_constant_factory_2880a8e2d5b92bb2_1") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: synthetic method
    private fun _constant_factory_de9f64b196ed4df2_3(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        422, 
        9, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_3e23d53445ce960d_4(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::eacaafb81a8bd497", 
        thread_local.thread_local._constant_factory_de9f64b196ed4df2_3(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_3e23d53445ce960d_5(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/thread_local#3e23d53445ce960d", "_constant_factory_3e23d53445ce960d_4") as org.rustlang.runtime.Pointer?
    }
    
    fun `next_bucket$15cee23e2554cd31$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long) {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var var5: org.rustlang.runtime.Pointer = var0
        var5 = var5
        val var6: String = "thread_local/RawIter"
        var var32: thread_local.RawIter = var5.getObjectAs(var6) as thread_local.RawIter
        var32 = var32
        var var7: kotlin.Long = var32.bucket_size
        var7 = var7 shl (1 and 63)
        val var34: org.rustlang.runtime.Pointer? = var0
        val var35: org.rustlang.runtime.Pointer? = var34
        val var18: String = "thread_local/RawIter"
        var var19: thread_local.RawIter = var35.getObjectAs(var18) as thread_local.RawIter
        var19 = var19
        var19.bucket_size = var7
        val var21: org.rustlang.runtime.Pointer? = var0
        val var22: org.rustlang.runtime.Pointer? = var21
        var22.commitMemoryView()
        val var23: org.rustlang.runtime.Pointer? = var0
        val var24: org.rustlang.runtime.Pointer? = var23
        val var36: String = "thread_local/RawIter"
        var32 = var24.getObjectAs(var36) as thread_local.RawIter
        var32 = var32
        var7 = var32.bucket
        val var39: Tuple_u64_bool = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var7, 1L)
        var var9: kotlin.Boolean = var39.field1
        var9 = !var9
        if (!var9) {
            var0 = thread_local.thread_local._constant_shared_3e23d53445ce960d_5()
            panic_const.panic_const_add_overflow(var0)
            val var15: String = "Diverging Rust panic call returned unexpectedly"
            val var16: AssertionError = AssertionError(var15)
            throw var16
        }
        
        val var40: Tuple_u64_bool = var39
        var7 = var40.field0
        val var41: org.rustlang.runtime.Pointer? = var0
        val var42: org.rustlang.runtime.Pointer? = var41
        val var25: String = "thread_local/RawIter"
        var19 = var42.getObjectAs(var25) as thread_local.RawIter
        var19 = var19
        var19.bucket = var7
        val var28: org.rustlang.runtime.Pointer? = var0
        val var29: org.rustlang.runtime.Pointer? = var28
        var29.commitMemoryView()
        val var30: org.rustlang.runtime.Pointer? = var0
        val var31: org.rustlang.runtime.Pointer? = var30
        val var43: String = "thread_local/RawIter"
        var32 = var31.getObjectAs(var43) as thread_local.RawIter
        var32 = var32
        var32.index = 0L
        var0 = var0
        var0 = var0
        var0.commitMemoryView()
    }
    
    fun `next_bucket$15cee23e2554cd31`(var0: org.rustlang.runtime.Pointer) {
        thread_local.thread_local.`next_bucket$15cee23e2554cd31$relative`(var0, 0L, 0L)
    }
    
    fun `new$76da5e3022d0afa1`(): thread_local.RawIter {
        return thread_local.RawIter(0L, 0L, 1L, 0L)
    }
}
