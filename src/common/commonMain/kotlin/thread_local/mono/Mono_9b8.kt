package thread_local.mono

import org.rustlang.core.Tuple_u64_Ptrorg_rustlang_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32
 import org.rustlang.core.iter.adapters.enumerate.Enumerate_core_slice_iter_IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32
 import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.mono.Mono_1aa
 import org.rustlang.core.option.Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.panicking.panic_const
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.core.slice.iter.IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32
 import org.rustlang.runtime.SliceView
 import org.rustlang.runtime.Utf8View
 

object Mono_9b8 {
     // $VF: synthetic method
    private fun _constant_factory_ba3eec8c4fd0e13b_0(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        143, 
        36, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_33c589c3b0d7c0c6_1(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::09ecd3051cdc4eb6", 
        thread_local.mono.Mono_9b8._constant_factory_ba3eec8c4fd0e13b_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_33c589c3b0d7c0c6_2(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_9b8#33c589c3b0d7c0c6", "_constant_factory_33c589c3b0d7c0c6_1") as org.rustlang.runtime.Pointer?
    }
    
    fun `drop$9b84d6cd92dcc863$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long) {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var var5: String = "org/rustlang/core/iter/adapters/enumerate/PointerCodec_271279573f"
        val var45: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.cellAligned(null, 24, var5, 8)
        var0 = var0.projectStructField(
        "thread_local/ThreadLocal_i32", 
        "buckets", 
        0L, 
        504L, 
        "org/rustlang/core/PointerCodec_Array63_of_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_7bcf98f08f"
        )
        val var6: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
        val var51: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.retype(var0, 8L, var6)
        val var52: org.rustlang.runtime.Pointer? = var51
        val var53: SliceView = SliceView(var52, 0, 63L)
        val var54: SliceView = var53
        val var7: kotlin.Int = var54.length
        val var21: SliceView = var54
        var var22: SliceView? = var21.array as SliceView?
        val var55: SliceView = var54
        val var8: kotlin.Int = var55.offset
        var22 = SliceView(var22, var8, var7)
        var22 = var22
        val var25: IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 = org.rustlang.core.mono.Mono_892.`iter_mut$892ae537d18b4fc5`(var22)
        val var26: IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 = var25
        val var27: Enumerate_core_slice_iter_IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 = Mono_1aa.`enumerate$1aacd7e3aa326576`(var26)
        val var28: Enumerate_core_slice_iter_IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 = var27
        val var29: Enumerate_core_slice_iter_IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 = org.rustlang.core.mono.Mono_620.`into_iter$6203a9485d89b921`(var28)
        val var56: org.rustlang.runtime.Pointer = var45
        val var57: org.rustlang.runtime.Pointer = var56
        val var30: Enumerate_core_slice_iter_IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 = var29
        val var31: Enumerate_core_slice_iter_IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 = var30
        var57.set(var31)
        
        while (true) {
            val var32: org.rustlang.runtime.Pointer = var45
            val var33: Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32? = org.rustlang.core.mono.Mono_4d3.`next$4d330684f6be036f`(var32)
            val var58: Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32? = var33
            var var9: kotlin.Long = Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32._unionDiscriminant(var58)
            if (var9 == 0L) {
                return 
            }
            
            if (var9 != 1L) {
                var5 = "Unreachable code reached"
                val var50: RuntimeException = RuntimeException(var5)
                throw var50
            }
            
            val var34: Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32? = var33
            val var35: Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32.Some = var34 as Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32.Some
            val var59: Tuple_u64_Ptrorg_rustlang_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 = var35.value
            var9 = var59.field0
            val var36: Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32.Some = var35
            val var37: Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32.Some = var36
            val var38: Tuple_u64_Ptrorg_rustlang_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 = var37.value
            val var39: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.materializeRelative(var38.field1, var38.`field1$rcj$elementOffset`, var38.`field1$rcj$byteOffset`)
            val var40: org.rustlang.runtime.Pointer = org.rustlang.core.mono.Mono_3c4.`get_mut$3c4274efb5a8a428`(var39)
            val var41: org.rustlang.runtime.Pointer = var40
            val var42: org.rustlang.runtime.Pointer = var41.getObject() as org.rustlang.runtime.Pointer
            val var43: org.rustlang.runtime.Pointer = var42
            var var61: kotlin.Boolean = Long.compareUnsigned(var9, 64L) < 0
            var61 = var61
            if (!var61) {
                val var46: org.rustlang.runtime.Pointer? = thread_local.mono.Mono_9b8._constant_shared_33c589c3b0d7c0c6_2()
                panic_const.panic_const_shl_overflow(var46)
                var5 = "Diverging Rust panic call returned unexpectedly"
                val var48: AssertionError = AssertionError(var5)
                throw var48
            }
            
            var9 = 1L shl (var9.toInt() and 63)
            val var60: org.rustlang.runtime.Pointer? = var43
            var61 = org.rustlang.runtime.Pointer.is_null(var60)
            if (!var61) {
                val var44: org.rustlang.runtime.Pointer = var43
                thread_local.mono.Mono_efe.`deallocate_bucket$efe7474d7c64195b`(var44, var9)
            }
        }
    }
    
    fun `drop$9b84d6cd92dcc863`(var0: org.rustlang.runtime.Pointer) {
        thread_local.mono.Mono_9b8.`drop$9b84d6cd92dcc863$relative`(var0, 0L, 0L)
    }
}
