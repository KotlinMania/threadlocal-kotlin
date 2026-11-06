package thread_local.mono

import org.rustlang.core.Tuple_u64_bool
 import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.mono.Mono_a0e
 import org.rustlang.core.mono.Mono_d7d
 import org.rustlang.core.option.Option_Refi32
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.panicking.panic_const
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.core.sync._rj_c_61746f6d6963
 import org.rustlang.runtime.SliceView
 import org.rustlang.runtime.Utf8View
 

object Mono_22d {
     // $VF: synthetic method
    private fun _constant_factory_1d8191e58eb469ba_0(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        382, 
        25, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_101c2e4b4d24a681_1(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::82b76cd01726951f", 
        thread_local.mono.Mono_22d._constant_factory_1d8191e58eb469ba_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_101c2e4b4d24a681_2(): org.rustlang.runtime.Pointer {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_22d#101c2e4b4d24a681", "_constant_factory_101c2e4b4d24a681_1") as org.rustlang.runtime.Pointer
    }
    
     // $VF: synthetic method
    private fun _constant_factory_c1fafcbfe2190048_3(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        380, 
        21, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_1fefc51271964ead_4(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::5c2bbc5da7b141b5", 
        thread_local.mono.Mono_22d._constant_factory_c1fafcbfe2190048_3(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_1fefc51271964ead_5(): org.rustlang.runtime.Pointer {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_22d#1fefc51271964ead", "_constant_factory_1fefc51271964ead_4") as org.rustlang.runtime.Pointer
    }
    
     // $VF: synthetic method
    private fun _constant_factory_1a68058a5d2316a0_6(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        374, 
        35, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_d9559ff3b01899ad_7(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::5cf49a0c4f627fcd", 
        thread_local.mono.Mono_22d._constant_factory_1a68058a5d2316a0_6(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_d9559ff3b01899ad_8(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_22d#d9559ff3b01899ad", "_constant_factory_d9559ff3b01899ad_7") as org.rustlang.runtime.Pointer?
    }
    
    fun `next$22d8c19d887ff660$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: org.rustlang.runtime.Pointer, var6: kotlin.Long, var8: kotlin.Long): Option_Refi32? {
        var var0: org.rustlang.runtime.Pointer = var0
        var var5: org.rustlang.runtime.Pointer = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var5 = org.rustlang.runtime.Pointer.materializeRelative(var5, var6, var8)
        
        while (true) {
            var var10: org.rustlang.runtime.Pointer = var0
            var10 = var10
            val var11: String = "thread_local/RawIter"
            var var51: thread_local.RawIter = var10.getObjectAs(var11) as thread_local.RawIter
            var51 = var51
            var var12: kotlin.Long = var51.bucket
            var var14: kotlin.Int = (Long.compareUnsigned(var12, 63L) < 0).toInt()
            if (!var14) {
                val var84: Option_Refi32.None = Option_Refi32.None()
                val var85: Option_Refi32? = var84
                val var86: Option_Refi32? = var85
                val var202: Option_Refi32? = var86
                return var202
            }
            
            val var53: org.rustlang.runtime.Pointer = var5
            val var54: org.rustlang.runtime.Pointer? = var53.projectStructField(
            "thread_local/ThreadLocal_i32", 
            "buckets", 
            0L, 
            504L, 
            "org/rustlang/core/PointerCodec_Array63_of_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_7bcf98f08f"
            )
            var var15: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
            val var90: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.retype(var54, 8L, var15)
            val var91: org.rustlang.runtime.Pointer? = var90
            val var92: SliceView = SliceView(var91, 0, 63L)
            val var93: SliceView = var92
            var14 = var93.length
            val var55: SliceView = var93
            var var56: thread_local.RawIter = var55.array as thread_local.RawIter
            val var94: SliceView = var93
            val var16: kotlin.Int = var94.offset
            var56 = SliceView(var56, var16, var14)
            var56 = var56
            val var95: org.rustlang.runtime.Pointer = var0
            val var96: org.rustlang.runtime.Pointer = var95
            val var17: String = "thread_local/RawIter"
            var var135: thread_local.RawIter = var96.getObjectAs(var17) as thread_local.RawIter
            var135 = var135
            var12 = var135.bucket
            val var137: org.rustlang.runtime.Pointer? = thread_local.mono.Mono_22d._constant_shared_d9559ff3b01899ad_8()
            val var138: org.rustlang.runtime.Pointer? = Mono_a0e.`get_unchecked$a0ef3c9948713653`(var56, var12, var137)
            val var59: org.rustlang.core.sync.atomic.Ordering.Acquire = org.rustlang.core.sync.atomic.Ordering.Acquire()
            val var60: org.rustlang.core.sync.atomic.Ordering? = var59
            val var139: org.rustlang.runtime.Pointer? = var138
            val var140: org.rustlang.runtime.Pointer = org.rustlang.core.mono.Mono_527.`load$52790acf7ab5121f`(var139, var60)
            val var61: org.rustlang.runtime.Pointer? = var140
            var var110: kotlin.Boolean = org.rustlang.runtime.Pointer.is_null(var61)
            if (!var110) {
                while (true) {
                    val var62: org.rustlang.runtime.Pointer = var0
                    val var63: org.rustlang.runtime.Pointer = var62
                    var15 = "thread_local/RawIter"
                    var var98: thread_local.RawIter = var63.getObjectAs(var15) as thread_local.RawIter
                    var98 = var98
                    var12 = var98.index
                    val var100: org.rustlang.runtime.Pointer = var0
                    val var101: org.rustlang.runtime.Pointer = var100
                    val var64: String = "thread_local/RawIter"
                    var56 = var101.getObjectAs(var64) as thread_local.RawIter
                    var56 = var56
                    var var18: kotlin.Long = var56.bucket_size
                    var110 = Long.compareUnsigned(var12, var18) < 0
                    if (!var110) {
                        break
                    }
                    
                    val var67: org.rustlang.runtime.Pointer = var0
                    val var68: org.rustlang.runtime.Pointer = var67
                    val var102: String = "thread_local/RawIter"
                    var98 = var68.getObjectAs(var102) as thread_local.RawIter
                    var98 = var98
                    var18 = var98.index
                    val var105: org.rustlang.runtime.Pointer = var140
                    val var106: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.add(var105, var18)
                    val var69: org.rustlang.runtime.Pointer = var106
                    val var70: org.rustlang.runtime.Pointer = var69
                    val var71: org.rustlang.runtime.Pointer? = var70.retype(0L, null)
                    var18 = org.rustlang.runtime.Pointer.addr(var71)
                    var18 = var18 and 3L
                    var110 = Long.compareUnsigned(var18, 0L) === 0
                    var110 = var110
                    if (!var110) {
                        val var48: String = "MisalignedPointerDereference (required: const <thread_local::Entry<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _40)"
                        val var49: RuntimeException = RuntimeException(var48)
                        throw var49
                    }
                    
                    val var72: org.rustlang.runtime.Pointer = var106
                    val var73: org.rustlang.runtime.Pointer = var72
                    val var74: org.rustlang.runtime.Pointer? = var73.retype(0L, null)
                    var18 = org.rustlang.runtime.Pointer.addr(var74)
                    var110 = Long.compareUnsigned(var18, 0L) === 0
                    var110 = var110 and true
                    var110 = var110 xor true
                    var110 = var110
                    if (!var110) {
                        val var46: String = "NullReferenceConstructed"
                        val var47: RuntimeException = RuntimeException(var46)
                        throw var47
                    }
                    
                    val entryx: org.rustlang.runtime.Pointer = var106
                    val var75: org.rustlang.runtime.Pointer = var0
                    val var76: org.rustlang.runtime.Pointer = var75
                    val var20: String = "thread_local/RawIter"
                    var var163: thread_local.RawIter = var76.getObjectAs(var20) as thread_local.RawIter
                    var163 = var163
                    var18 = var163.index
                    val var165: Tuple_u64_bool = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var18, 1L)
                    var110 = var165.field1
                    var110 = !var110
                    if (!var110) {
                        var10 = thread_local.mono.Mono_22d._constant_shared_1fefc51271964ead_5()
                        panic_const.panic_const_add_overflow(var10)
                        val var44: String = "Diverging Rust panic call returned unexpectedly"
                        val var45: AssertionError = AssertionError(var44)
                        throw var45
                    }
                    
                    val var166: Tuple_u64_bool = var165
                    var18 = var166.field0
                    val var167: org.rustlang.runtime.Pointer = var0
                    val var168: org.rustlang.runtime.Pointer = var167
                    val var77: String = "thread_local/RawIter"
                    var56 = var168.getObjectAs(var77) as thread_local.RawIter
                    var56 = var56
                    var56.index = var18
                    val var80: org.rustlang.runtime.Pointer = var0
                    val var81: org.rustlang.runtime.Pointer = var80
                    var81.commitMemoryView()
                    val var82: org.rustlang.runtime.Pointer = entryx
                    val var83: org.rustlang.runtime.Pointer = var82
                    val var169: String = "thread_local/Entry_i32"
                    var var21: String = "present"
                    var var22: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1"
                    val var192: org.rustlang.runtime.Pointer? = var83.projectStructField(var169, var21, 4L, 1L, var22)
                    val var170: org.rustlang.core.sync.atomic.Ordering.Acquire = org.rustlang.core.sync.atomic.Ordering.Acquire()
                    val var171: org.rustlang.core.sync.atomic.Ordering? = var170
                    var110 = _rj_c_61746f6d6963.`load$08fdb5e1d00f4180`(var192, var171)
                    if (var110) {
                        val var141: org.rustlang.runtime.Pointer = var0
                        val var142: org.rustlang.runtime.Pointer = var141
                        var21 = "thread_local/RawIter"
                        var var173: thread_local.RawIter = var142.getObjectAs(var21) as thread_local.RawIter
                        var173 = var173
                        var18 = var173.yielded
                        val var175: Tuple_u64_bool = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var18, 1L)
                        var110 = var175.field1
                        var110 = !var110
                        if (!var110) {
                            var10 = thread_local.mono.Mono_22d._constant_shared_101c2e4b4d24a681_2()
                            panic_const.panic_const_add_overflow(var10)
                            val var41: String = "Diverging Rust panic call returned unexpectedly"
                            val var42: AssertionError = AssertionError(var41)
                            throw var42
                        }
                        
                        val var176: Tuple_u64_bool = var175
                        var18 = var176.field0
                        val var177: org.rustlang.runtime.Pointer = var0
                        val var178: org.rustlang.runtime.Pointer = var177
                        val var143: String = "thread_local/RawIter"
                        var135 = var178.getObjectAs(var143) as thread_local.RawIter
                        var135 = var135
                        var135.yielded = var18
                        val var146: org.rustlang.runtime.Pointer = var0
                        val var147: org.rustlang.runtime.Pointer = var146
                        var147.commitMemoryView()
                        val var108: org.rustlang.runtime.Pointer = entryx
                        val var109: org.rustlang.runtime.Pointer = var108
                        val var148: String = "thread_local/Entry_i32"
                        val var179: String = "value"
                        var22 = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014"
                        val var194: org.rustlang.runtime.Pointer? = var109.projectStructField(var148, var179, 0L, 4L, var22)
                        val var195: org.rustlang.runtime.Pointer = org.rustlang.core.mono.Mono_5d8.`get$5d807bea8679399c`(var194)
                        val var180: org.rustlang.runtime.Pointer = var195
                        val var181: org.rustlang.runtime.Pointer = var180
                        val var182: org.rustlang.runtime.Pointer? = var181.retype(0L, null)
                        var18 = org.rustlang.runtime.Pointer.addr(var182)
                        var18 = var18 and 3L
                        var110 = Long.compareUnsigned(var18, 0L) === 0
                        var110 = var110
                        if (!var110) {
                            val var38: String = "MisalignedPointerDereference (required: const <std::mem::MaybeUninit<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _35)"
                            val var39: RuntimeException = RuntimeException(var38)
                            throw var39
                        }
                        
                        val var183: org.rustlang.runtime.Pointer = var195
                        val var184: org.rustlang.runtime.Pointer = var183
                        val var185: org.rustlang.runtime.Pointer? = var184.retype(0L, null)
                        var18 = org.rustlang.runtime.Pointer.addr(var185)
                        var110 = Long.compareUnsigned(var18, 0L) === 0
                        var110 = var110 and true
                        var110 = var110 xor true
                        var110 = var110
                        if (!var110) {
                            val var36: String = "NullReferenceConstructed"
                            val var37: RuntimeException = RuntimeException(var36)
                            throw var37
                        }
                        
                        val var196: org.rustlang.runtime.Pointer? = var195
                        val var197: org.rustlang.runtime.Pointer = Mono_d7d.`as_ptr$d7d94733bfac9df3`(var196)
                        val var186: org.rustlang.runtime.Pointer = var197
                        val var187: org.rustlang.runtime.Pointer = var186
                        val var188: org.rustlang.runtime.Pointer? = var187.retype(0L, null)
                        var18 = org.rustlang.runtime.Pointer.addr(var188)
                        var18 = var18 and 3L
                        var110 = Long.compareUnsigned(var18, 0L) === 0
                        var110 = var110
                        if (!var110) {
                            val var34: String = "MisalignedPointerDereference (required: const <T as std::mem::SizedTypeProperties>::ALIGN, found: copy _30)"
                            val var35: RuntimeException = RuntimeException(var34)
                            throw var35
                        }
                        
                        val var189: org.rustlang.runtime.Pointer = var197
                        val var190: org.rustlang.runtime.Pointer = var189
                        val var191: org.rustlang.runtime.Pointer? = var190.retype(0L, null)
                        var18 = org.rustlang.runtime.Pointer.addr(var191)
                        var110 = Long.compareUnsigned(var18, 0L) === 0
                        var110 = var110 and true
                        var110 = var110 xor true
                        var110 = var110
                        if (!var110) {
                            val var32: String = "NullReferenceConstructed"
                            val var33: RuntimeException = RuntimeException(var32)
                            throw var33
                        }
                        
                        val var198: org.rustlang.runtime.Pointer? = var197
                        val var199: Option_Refi32.Some = Option_Refi32.Some(var198)
                        val var200: Option_Refi32? = var199
                        val var201: Option_Refi32? = var200
                        val var31: Option_Refi32? = var201
                        return var31
                    }
                }
            }
            
            var10 = var0
            thread_local.thread_local.`next_bucket$15cee23e2554cd31`(var10)
        }
    }
    
    fun `next$22d8c19d887ff660`(var0: org.rustlang.runtime.Pointer, var1: org.rustlang.runtime.Pointer): Option_Refi32? {
        return thread_local.mono.Mono_22d.`next$22d8c19d887ff660$relative`(var0, 0L, 0L, var1, 0L, 0L)
    }
}
