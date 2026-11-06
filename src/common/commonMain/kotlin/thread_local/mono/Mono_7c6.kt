package thread_local.mono

import org.rustlang.core.Tuple_u64_bool
 import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.mono.Mono_591
 import org.rustlang.core.option.Option_MutRefthread_local_Entry_i32
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.panicking.panic_const
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.core.sync._rj_c_61746f6d6963
 import org.rustlang.runtime.SliceView
 import org.rustlang.runtime.Utf8View
 

object Mono_7c6 {
     // $VF: synthetic method
    private fun _constant_factory_e3750fd358db464b_0(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        409, 
        25, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_3959e57c080ec5b1_1(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::f665d320d60e99c6", 
        thread_local.mono.Mono_7c6._constant_factory_e3750fd358db464b_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_3959e57c080ec5b1_2(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_7c6#3959e57c080ec5b1", "_constant_factory_3959e57c080ec5b1_1") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: synthetic method
    private fun _constant_factory_79404a70821bc639_3(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        407, 
        21, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_bbdba35e9d058b62_4(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::70b6dbd7a81830cc", 
        thread_local.mono.Mono_7c6._constant_factory_79404a70821bc639_3(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_bbdba35e9d058b62_5(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_7c6#bbdba35e9d058b62", "_constant_factory_bbdba35e9d058b62_4") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: synthetic method
    private fun _constant_factory_407850fb09f64b75_6(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        401, 
        35, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_75920c67f44ebf21_7(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::eedd98a83aa0b258", 
        thread_local.mono.Mono_7c6._constant_factory_407850fb09f64b75_6(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_75920c67f44ebf21_8(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_7c6#75920c67f44ebf21", "_constant_factory_75920c67f44ebf21_7") as org.rustlang.runtime.Pointer?
    }
    
    fun `next_mut$7c6fe8fa3b86e509$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: org.rustlang.runtime.Pointer, var6: kotlin.Long, var8: kotlin.Long): Option_MutRefthread_local_Entry_i32? {
        var var0: org.rustlang.runtime.Pointer = var0
        var var5: org.rustlang.runtime.Pointer = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var5 = org.rustlang.runtime.Pointer.materializeRelative(var5, var6, var8)
        var var10: org.rustlang.runtime.Pointer = var5.projectStructField(
        "thread_local/ThreadLocal_i32", "values", 504L, 8L, "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_usize_8bytes_e040fd2cd8"
        )
        var10 = _rj_c_61746f6d6963.`get_mut$65ebb7cb44b2afbc`(var10)
        var10 = var10
        var var11: kotlin.Long = var10.getI64()
        var11 = var11
        var11 = var11
        var10 = var0
        var10 = var10
        val var13: String = "thread_local/RawIter"
        var var81: thread_local.RawIter = var10.getObjectAs(var13) as thread_local.RawIter
        var81 = var81
        var var14: kotlin.Long = var81.yielded
        var var16: kotlin.Int = (Long.compareUnsigned(var11, var14) === 0).toInt()
        if (var16) {
            val var29: Option_MutRefthread_local_Entry_i32.None = Option_MutRefthread_local_Entry_i32.None()
            val var30: Option_MutRefthread_local_Entry_i32? = var29
            val var31: Option_MutRefthread_local_Entry_i32? = var30
            val var161: Option_MutRefthread_local_Entry_i32? = var31
            return var161
        }
        
        while (true) {
            val var83: org.rustlang.runtime.Pointer = var5
            val var84: org.rustlang.runtime.Pointer = var83.projectStructField(
            "thread_local/ThreadLocal_i32", 
            "buckets", 
            0L, 
            504L, 
            "org/rustlang/core/PointerCodec_Array63_of_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_7bcf98f08f"
            )
            val var36: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
            var10 = org.rustlang.runtime.Pointer.retype(var84, 8L, var36)
            var10 = var10
            val var39: SliceView = SliceView(var10, 0, 63L)
            val var40: SliceView = var39
            var16 = var40.length
            val var85: SliceView = var40
            var var86: thread_local.RawIter = var85.array as thread_local.RawIter
            val var41: SliceView = var40
            val var17: kotlin.Int = var41.offset
            var86 = SliceView(var86, var17, var16)
            var86 = var86
            var10 = var0
            var10 = var10
            val var18: String = "thread_local/RawIter"
            var var127: thread_local.RawIter = var10.getObjectAs(var18) as thread_local.RawIter
            var127 = var127
            var14 = var127.bucket
            val var129: org.rustlang.runtime.Pointer? = thread_local.mono.Mono_7c6._constant_shared_75920c67f44ebf21_8()
            val var130: org.rustlang.runtime.Pointer? = Mono_591.`get_unchecked_mut$5913d6da93d1d047`(var86, var14, var129)
            val var131: org.rustlang.runtime.Pointer? = var130
            val var132: org.rustlang.runtime.Pointer = org.rustlang.core.mono.Mono_3c4.`get_mut$3c4274efb5a8a428`(var131)
            val var133: org.rustlang.runtime.Pointer = var132
            val var134: org.rustlang.runtime.Pointer = var133.getObject() as org.rustlang.runtime.Pointer
            val var135: org.rustlang.runtime.Pointer = var134
            var var114: kotlin.Boolean = org.rustlang.runtime.Pointer.is_null(var135)
            if (!var114) {
                while (true) {
                    val var89: org.rustlang.runtime.Pointer = var0
                    val var90: org.rustlang.runtime.Pointer = var89
                    val var44: String = "thread_local/RawIter"
                    var var45: thread_local.RawIter = var90.getObjectAs(var44) as thread_local.RawIter
                    var45 = var45
                    var14 = var45.index
                    val var47: org.rustlang.runtime.Pointer = var0
                    val var48: org.rustlang.runtime.Pointer = var47
                    val var91: String = "thread_local/RawIter"
                    var86 = var48.getObjectAs(var91) as thread_local.RawIter
                    var86 = var86
                    var11 = var86.bucket_size
                    var114 = Long.compareUnsigned(var14, var11) < 0
                    if (!var114) {
                        break
                    }
                    
                    val var94: org.rustlang.runtime.Pointer = var0
                    val var95: org.rustlang.runtime.Pointer = var94
                    val var49: String = "thread_local/RawIter"
                    var45 = var95.getObjectAs(var49) as thread_local.RawIter
                    var45 = var45
                    var11 = var45.index
                    val var52: org.rustlang.runtime.Pointer = var135
                    val var53: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.add(var52, var11)
                    val var96: org.rustlang.runtime.Pointer = var53
                    val var97: org.rustlang.runtime.Pointer = var96
                    val var98: org.rustlang.runtime.Pointer? = var97.retype(0L, null)
                    var11 = org.rustlang.runtime.Pointer.addr(var98)
                    var11 = var11 and 3L
                    var114 = Long.compareUnsigned(var11, 0L) === 0
                    var114 = var114
                    if (!var114) {
                        val var67: String = "MisalignedPointerDereference (required: const <thread_local::Entry<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _28)"
                        val var68: RuntimeException = RuntimeException(var67)
                        throw var68
                    }
                    
                    val var99: org.rustlang.runtime.Pointer = var53
                    val var100: org.rustlang.runtime.Pointer = var99
                    val var101: org.rustlang.runtime.Pointer? = var100.retype(0L, null)
                    var11 = org.rustlang.runtime.Pointer.addr(var101)
                    var114 = Long.compareUnsigned(var11, 0L) === 0
                    var114 = var114 and true
                    var114 = var114 xor true
                    var114 = var114
                    if (!var114) {
                        val var65: String = "NullReferenceConstructed"
                        val var66: RuntimeException = RuntimeException(var65)
                        throw var66
                    }
                    
                    val entryx: org.rustlang.runtime.Pointer = var53
                    val var102: org.rustlang.runtime.Pointer = var0
                    val var103: org.rustlang.runtime.Pointer = var102
                    val var19: String = "thread_local/RawIter"
                    var var144: thread_local.RawIter = var103.getObjectAs(var19) as thread_local.RawIter
                    var144 = var144
                    var11 = var144.index
                    val var146: Tuple_u64_bool = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var11, 1L)
                    var114 = var146.field1
                    var114 = !var114
                    if (!var114) {
                        val var62: org.rustlang.runtime.Pointer? = thread_local.mono.Mono_7c6._constant_shared_bbdba35e9d058b62_5()
                        panic_const.panic_const_add_overflow(var62)
                        val var63: String = "Diverging Rust panic call returned unexpectedly"
                        val var64: AssertionError = AssertionError(var63)
                        throw var64
                    }
                    
                    val var147: Tuple_u64_bool = var146
                    var11 = var147.field0
                    val var148: org.rustlang.runtime.Pointer = var0
                    val var149: org.rustlang.runtime.Pointer = var148
                    val var104: String = "thread_local/RawIter"
                    var86 = var149.getObjectAs(var104) as thread_local.RawIter
                    var86 = var86
                    var86.index = var11
                    val var107: org.rustlang.runtime.Pointer = var0
                    val var108: org.rustlang.runtime.Pointer = var107
                    var108.commitMemoryView()
                    val var109: org.rustlang.runtime.Pointer = entryx
                    val var110: org.rustlang.runtime.Pointer = var109
                    val var150: String = "thread_local/Entry_i32"
                    val var20: String = "present"
                    var var21: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1"
                    val var151: org.rustlang.runtime.Pointer = var110.projectStructField(var150, var20, 4L, 1L, var21)
                    val var152: org.rustlang.runtime.Pointer = _rj_c_61746f6d6963.`get_mut$1fae68cc10e00c77`(var151)
                    val var153: org.rustlang.runtime.Pointer = var152
                    var114 = var153.getBoolean()
                    if (var114) {
                        val var136: org.rustlang.runtime.Pointer = var0
                        val var137: org.rustlang.runtime.Pointer = var136
                        var21 = "thread_local/RawIter"
                        var var155: thread_local.RawIter = var137.getObjectAs(var21) as thread_local.RawIter
                        var155 = var155
                        var11 = var155.yielded
                        val var157: Tuple_u64_bool = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var11, 1L)
                        var114 = var157.field1
                        var114 = !var114
                        if (!var114) {
                            val var59: org.rustlang.runtime.Pointer? = thread_local.mono.Mono_7c6._constant_shared_3959e57c080ec5b1_2()
                            panic_const.panic_const_add_overflow(var59)
                            val var60: String = "Diverging Rust panic call returned unexpectedly"
                            val var61: AssertionError = AssertionError(var60)
                            throw var61
                        }
                        
                        val var158: Tuple_u64_bool = var157
                        var11 = var158.field0
                        val var159: org.rustlang.runtime.Pointer = var0
                        val var160: org.rustlang.runtime.Pointer = var159
                        val var138: String = "thread_local/RawIter"
                        var127 = var160.getObjectAs(var138) as thread_local.RawIter
                        var127 = var127
                        var127.yielded = var11
                        val var141: org.rustlang.runtime.Pointer = var0
                        val var142: org.rustlang.runtime.Pointer = var141
                        var142.commitMemoryView()
                        val var55: org.rustlang.runtime.Pointer? = entryx
                        val var56: Option_MutRefthread_local_Entry_i32.Some = Option_MutRefthread_local_Entry_i32.Some(var55)
                        val var57: Option_MutRefthread_local_Entry_i32? = var56
                        val var58: Option_MutRefthread_local_Entry_i32? = var57
                        val var143: Option_MutRefthread_local_Entry_i32? = var58
                        return var143
                    }
                }
            }
            
            var10 = var0
            thread_local.thread_local.`next_bucket$15cee23e2554cd31`(var10)
        }
    }
    
    fun `next_mut$7c6fe8fa3b86e509`(var0: org.rustlang.runtime.Pointer, var1: org.rustlang.runtime.Pointer): Option_MutRefthread_local_Entry_i32? {
        return thread_local.mono.Mono_7c6.`next_mut$7c6fe8fa3b86e509$relative`(var0, 0L, 0L, var1, 0L, 0L)
    }
}
