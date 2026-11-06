package thread_local.mono

import org.rustlang.core.Tuple_u64_PtrPtrthread_local_Entry_i32
 import org.rustlang.core.Tuple_u64_bool
 import org.rustlang.core.iter.adapters.enumerate.Enumerate_core_slice_iter_IterMut_MutPtrthread_local_Entry_i32
 import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.mono.Mono_165
 import org.rustlang.core.mono.Mono_aec
 import org.rustlang.core.mono.Mono_caa
 import org.rustlang.core.ops.range.RangeTo_usize
 import org.rustlang.core.option.Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.panicking.panic_const
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.core.slice.iter.IterMut_MutPtrthread_local_Entry_i32
 import org.rustlang.core.sync._rj_c_61746f6d6963
 import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32
 import org.rustlang.core.sync.atomic.Atomic_usize
 import org.rustlang.runtime.SliceView
 import org.rustlang.runtime.Utf8View
 

object Mono_de1 {
     // $VF: synthetic method
    private fun _constant_factory_aa3036c0fcc5b416_0(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        172, 
        44, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_12335daa73f81b52_1(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::335d4f624f3929db", 
        thread_local.mono.Mono_de1._constant_factory_aa3036c0fcc5b416_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_12335daa73f81b52_2(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_de1#12335daa73f81b52", "_constant_factory_12335daa73f81b52_1") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: synthetic method
    private fun _constant_factory_ffc17c7249975ef5_3(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        168, 
        33, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_0a4b83d322923f9a_4(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::6e095647fccabdd8", 
        thread_local.mono.Mono_de1._constant_factory_ffc17c7249975ef5_3(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_0a4b83d322923f9a_5(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_de1#0a4b83d322923f9a", "_constant_factory_0a4b83d322923f9a_4") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: synthetic method
    private fun _constant_factory_a935dbc83eac10fe_6(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        171, 
        35, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_30f39a99b59e98d9_7(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::2e199264f0ae2d63", 
        thread_local.mono.Mono_de1._constant_factory_a935dbc83eac10fe_6(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_30f39a99b59e98d9_8(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_de1#30f39a99b59e98d9", "_constant_factory_30f39a99b59e98d9_7") as org.rustlang.runtime.Pointer?
    }
    
    fun `with_capacity$de1b5fda7a6c5347`(var0: kotlin.Long): thread_local.ThreadLocal_i32 {
        var var0: kotlin.Long = var0
        val var2: String = "org/rustlang/core/PointerCodec_Array63_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_456396c474"
        val var24: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.cellAligned(null, 504, var2, 8)
        var var3: String = "org/rustlang/core/iter/adapters/enumerate/PointerCodec_core_iter_adapters_enumerate_Enumerate_of_core_slice_iter_IterMut_of_MutPtr_to_thread_local_Entry_of_i32_24bytes_c92b827171"
        val var25: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.cellAligned(null, 24, var3, 8)
        val var4: kotlin.Long = org.rustlang.core.convert._rj_c_6e756d.`from$6d107b138267e945`(64.toByte())
        val var6: kotlin.Int = org.rustlang.core._rj_c_6e756d.`leading_zeros$bdfebbe2fd712252`(var0)
        var0 = var6.toLong() and 4294967295L
        var var7: Tuple_u64_bool = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var4, var0)
        var var34: kotlin.Int = var7.field1.toInt()
        var34 = (!var34).toInt()
        if (!var34) {
            val var31: org.rustlang.runtime.Pointer? = thread_local.mono.Mono_de1._constant_shared_0a4b83d322923f9a_5()
            panic_const.panic_const_sub_overflow(var31)
            var3 = "Diverging Rust panic call returned unexpectedly"
            val var33: AssertionError = AssertionError(var3)
            throw var33
        }
        
        var7 = var7
        var0 = var7.field0
        val var40: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.nullPointer(8L)
        var var8: Array<org.rustlang.runtime.Pointer?>? = kotlin.arrayOfNulls<org.rustlang.runtime.Pointer>(63)
        val var41: org.rustlang.runtime.Pointer? = var40
        val var9: Array<org.rustlang.runtime.Pointer?>? = var8
        val var42: org.rustlang.runtime.Pointer? = var41
        org.rustlang.runtime.Pointer.fillArray(var9, var42, true)
        val var43: org.rustlang.runtime.Pointer = var24
        val var44: org.rustlang.runtime.Pointer = var43
        var8 = var8
        var44.set(var8)
        val var59: org.rustlang.runtime.Pointer = var24
        val var60: org.rustlang.runtime.Pointer = var59
        var var61: Array<org.rustlang.runtime.Pointer?> = var60.getObject() as Array<org.rustlang.runtime.Pointer?>
        var61 = org.rustlang.runtime.Pointer.arrayCarrier(var61, "[Lorg/rustlang/runtime/Pointer;") as Array<org.rustlang.runtime.Pointer?>
        var34 = var61.size
        var61 = var61
        val var64: SliceView = SliceView(var61, 0, var34)
        val var65: SliceView = var64
        val var45: RangeTo_usize = RangeTo_usize(var0)
        val var71: org.rustlang.runtime.Pointer? = thread_local.mono.Mono_de1._constant_shared_30f39a99b59e98d9_8()
        val var72: SliceView = org.rustlang.core.mono.Mono_58d.`index_mut$58dd8c8e094763e0`(var65, var45, var71)
        val var73: SliceView = var72
        val var74: IterMut_MutPtrthread_local_Entry_i32 = org.rustlang.core.mono.Mono_01e.`iter_mut$01eebb07b7f6082f`(var73)
        val var75: IterMut_MutPtrthread_local_Entry_i32? = var74
        val var76: Enumerate_core_slice_iter_IterMut_MutPtrthread_local_Entry_i32 = Mono_aec.`enumerate$aec1919660a94276`(var75)
        val var77: Enumerate_core_slice_iter_IterMut_MutPtrthread_local_Entry_i32? = var76
        val var78: Enumerate_core_slice_iter_IterMut_MutPtrthread_local_Entry_i32? = Mono_165.`into_iter$16543f0d70d8a803`(var77)
        val var46: org.rustlang.runtime.Pointer = var25
        val var47: org.rustlang.runtime.Pointer = var46
        val var79: Enumerate_core_slice_iter_IterMut_MutPtrthread_local_Entry_i32? = var78
        val var80: Enumerate_core_slice_iter_IterMut_MutPtrthread_local_Entry_i32? = var79
        var47.set(var80)
        
        while (true) {
            val var81: org.rustlang.runtime.Pointer? = var25
            val var82: Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32? = Mono_caa.`next$caaaf5eb47215aae`(var81)
            val var48: Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32? = var82
            var0 = Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32._unionDiscriminant(var48)
            if (var0 == 0L) {
                val var49: org.rustlang.runtime.Pointer = var24
                val var50: org.rustlang.runtime.Pointer = var49
                var var51: Array<org.rustlang.runtime.Pointer?>? = var50.getObject() as Array<org.rustlang.runtime.Pointer?>?
                var51 = org.rustlang.runtime.Pointer.arrayCarrier(var51, "[Lorg/rustlang/runtime/Pointer;") as Array<org.rustlang.runtime.Pointer?>?
                var51 = var51
                var51 = org.rustlang.runtime.Pointer.copyManagedValue(var51)
                var51 = org.rustlang.runtime.Pointer.arrayCarrier(var51, "[Lorg/rustlang/runtime/Pointer;") as Array<org.rustlang.runtime.Pointer?>?
                val var56: Array<Atomic_MutPtrthread_local_Entry_i32?> = thread_local.ExactTransmute_MutPtrthread_local_Entry_i32Array63_to_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32Array63_f352687edd.transmute(
                var51
                )
                val var69: Atomic_usize = _rj_c_61746f6d6963.`new$b08dfdcb259a35a0`(0L)
                val var57: Array<Atomic_MutPtrthread_local_Entry_i32?>? = var56
                val var70: Atomic_usize? = var69
                return thread_local.ThreadLocal_i32(var57, var70)
            }
            
            if (var0 != 1L) {
                var3 = "Unreachable code reached"
                val var30: RuntimeException = RuntimeException(var3)
                throw var30
            }
            
            val var83: Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32? = var82
            val var84: Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32.Some = var83 as Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32.Some
            val var66: Tuple_u64_PtrPtrthread_local_Entry_i32 = var84.value
            var0 = var66.field0
            val var85: Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32.Some = var84
            val var86: Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32.Some = var85
            val var87: Tuple_u64_PtrPtrthread_local_Entry_i32 = var86.value
            val var88: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.materializeRelative(var87.field1, var87.`field1$rcj$elementOffset`, var87.`field1$rcj$byteOffset`)
            var var37: kotlin.Boolean = Long.compareUnsigned(var0, 64L) < 0
            var37 = var37
            if (!var37) {
                val var26: org.rustlang.runtime.Pointer? = thread_local.mono.Mono_de1._constant_shared_12335daa73f81b52_2()
                panic_const.panic_const_shl_overflow(var26)
                var3 = "Diverging Rust panic call returned unexpectedly"
                val var28: AssertionError = AssertionError(var3)
                throw var28
            }
            
            var0 = 1L shl (var0.toInt() and 63)
            val var67: org.rustlang.runtime.Pointer? = thread_local.mono.Mono_ca0.`allocate_bucket$ca00b263774e031f`(var0)
            val var89: org.rustlang.runtime.Pointer = var88
            val var68: org.rustlang.runtime.Pointer? = var67
            var89.set(var68)
        }
    }
}
