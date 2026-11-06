package thread_local.mono

import org.rustlang.core.Tuple_u64_bool
 import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize
 import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.option.Option_usize
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.panicking.panic_const
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.runtime.Utf8View
 

object Mono_7d0 {
     // $VF: synthetic method
    private fun _constant_factory_c84c1b29c67bb3b0_0(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        432, 
        25, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_72180e74c4432f18_1(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::b095627c5122039d", 
        thread_local.mono.Mono_7d0._constant_factory_c84c1b29c67bb3b0_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_72180e74c4432f18_2(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_7d0#72180e74c4432f18", "_constant_factory_72180e74c4432f18_1") as org.rustlang.runtime.Pointer?
    }
    
    fun `size_hint_frozen$7d03b7d937a08307$relative`(
    var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: org.rustlang.runtime.Pointer, var6: kotlin.Long, var8: kotlin.Long
    ): Tuple_u64_org_rustlang_core_option_Option_usize {
        var var0: org.rustlang.runtime.Pointer = var0
        var var5: org.rustlang.runtime.Pointer = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var5 = org.rustlang.runtime.Pointer.materializeRelative(var5, var6, var8)
        var5 = var5.projectStructField(
        "thread_local/ThreadLocal_i32", "values", 504L, 8L, "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_usize_8bytes_e040fd2cd8"
        )
        var5 = var5
        var5 = var5.retype(8L, null)
        var var10: org.rustlang.runtime.Pointer = var5
        var10 = var10.retype(0L, null)
        var var11: kotlin.Long = org.rustlang.runtime.Pointer.addr(var10)
        var11 = var11 and 7L
        var var13: kotlin.Boolean = Long.compareUnsigned(var11, 0L) === 0
        var13 = var13
        if (!var13) {
            val var42: String = "MisalignedPointerDereference (required: const <usize as std::mem::SizedTypeProperties>::ALIGN, found: copy _12)"
            val var43: RuntimeException = RuntimeException(var42)
            throw var43
        } else {
            var10 = var5
            var10 = var10
            var10 = var10.retype(0L, null)
            var11 = org.rustlang.runtime.Pointer.addr(var10)
            var13 = Long.compareUnsigned(var11, 0L) === 0
            var13 = var13 and true
            var13 = var13 xor true
            var13 = var13
            if (!var13) {
                val var40: String = "NullPointerDereference"
                val var41: RuntimeException = RuntimeException(var40)
                throw var41
            } else {
                var5 = var5
                var11 = var5.getI64()
                var11 = var11
                var11 = var11
                var0 = var0
                var0 = var0
                val var30: String = "thread_local/RawIter"
                var var31: thread_local.RawIter = var0.getObjectAs(var30) as thread_local.RawIter
                var31 = var31
                var var14: kotlin.Long = var31.yielded
                val var33: Tuple_u64_bool = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var11, var14)
                var13 = var33.field1
                var13 = !var13
                if (!var13) {
                    val var37: org.rustlang.runtime.Pointer? = thread_local.mono.Mono_7d0._constant_shared_72180e74c4432f18_2()
                    panic_const.panic_const_sub_overflow(var37)
                    val var38: String = "Diverging Rust panic call returned unexpectedly"
                    val var39: AssertionError = AssertionError(var38)
                    throw var39
                } else {
                    val var34: Tuple_u64_bool = var33
                    var14 = var34.field0
                    val var35: Option_usize.Some = Option_usize.Some(var14)
                    val var36: Option_usize = var35
                    return Tuple_u64_org_rustlang_core_option_Option_usize(var14, var36)
                }
            }
        }
    }
    
    fun `size_hint_frozen$7d03b7d937a08307`(var0: org.rustlang.runtime.Pointer, var1: org.rustlang.runtime.Pointer): Tuple_u64_org_rustlang_core_option_Option_usize {
        return thread_local.mono.Mono_7d0.`size_hint_frozen$7d03b7d937a08307$relative`(var0, 0L, 0L, var1, 0L, 0L)
    }
}
