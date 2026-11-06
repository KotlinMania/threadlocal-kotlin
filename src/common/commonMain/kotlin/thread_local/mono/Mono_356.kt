package thread_local.mono

import org.rustlang.core.Tuple_u64
 import org.rustlang.core.Tuple_u64_bool
 import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize
 import org.rustlang.core.cell.UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32
 import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.mem.maybe_uninit.MaybeUninit_i32
 import org.rustlang.core.mono.Mono_b6a
 import org.rustlang.core.option.Option_usize
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.panicking.panic_const
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.core.sync._rj_c_61746f6d6963
 import org.rustlang.core.sync.atomic.Atomic_bool
 import org.rustlang.runtime.Utf8View
 

object Mono_356 {
     // $VF: synthetic method
    private fun _constant_factory_b5fec59f3ac5bc15_0(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        428, 
        10, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_de82226aaf028705_1(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::0b4c8dda8bb34cf8", 
        thread_local.mono.Mono_356._constant_factory_b5fec59f3ac5bc15_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_de82226aaf028705_2(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_356#de82226aaf028705", "_constant_factory_de82226aaf028705_1") as org.rustlang.runtime.Pointer?
    }
    
    fun `size_hint$35660d1c100e3ec9$relative`(
    var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: org.rustlang.runtime.Pointer, var6: kotlin.Long, var8: kotlin.Long
    ): Tuple_u64_org_rustlang_core_option_Option_usize {
        var var0: org.rustlang.runtime.Pointer = var0
        var var5: org.rustlang.runtime.Pointer = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var5 = org.rustlang.runtime.Pointer.materializeRelative(var5, var6, var8)
        var5 = var5.projectStructField(
        "thread_local/ThreadLocal_i32", "values", 504L, 8L, "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_usize_8bytes_e040fd2cd8"
        )
        var var10: org.rustlang.core.sync.atomic.Ordering = org.rustlang.core.sync.atomic.Ordering.Acquire()
        var10 = var10
        val var11: kotlin.Long = _rj_c_61746f6d6963.`load$aea8bf5ee1419748`(var5, var10)
        var0 = var0
        var0 = var0
        val var26: String = "thread_local/RawIter"
        var var27: thread_local.RawIter = var0.getObjectAs(var26) as thread_local.RawIter
        var27 = var27
        var var13: kotlin.Long = var27.yielded
        val var29: Tuple_u64_bool = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var11, var13)
        var var15: kotlin.Boolean = var29.field1
        var15 = !var15
        if (!var15) {
            val var33: org.rustlang.runtime.Pointer? = thread_local.mono.Mono_356._constant_shared_de82226aaf028705_2()
            panic_const.panic_const_sub_overflow(var33)
            val var34: String = "Diverging Rust panic call returned unexpectedly"
            val var35: AssertionError = AssertionError(var34)
            throw var35
        } else {
            val var30: Tuple_u64_bool = var29
            var13 = var30.field0
            val var31: Option_usize.None = Option_usize.None()
            val var32: Option_usize = var31
            return Tuple_u64_org_rustlang_core_option_Option_usize(var13, var32)
        }
    }
    
    fun `size_hint$35660d1c100e3ec9`(var0: org.rustlang.runtime.Pointer, var1: org.rustlang.runtime.Pointer): Tuple_u64_org_rustlang_core_option_Option_usize {
        return thread_local.mono.Mono_356.`size_hint$35660d1c100e3ec9$relative`(var0, 0L, 0L, var1, 0L, 0L)
    }
    
    fun Closure_6c7f5cac53b0af1e(var0: Tuple_u64?): thread_local.Entry_i32 {
        val var3: Atomic_bool = _rj_c_61746f6d6963.`new$27525842a0f3be47`(false)
        var var1: MaybeUninit_i32 = org.rustlang.core.mono.Mono_ea4.`uninit$ea4195ee9043af34`()
        var1 = var1
        val var6: UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32 = Mono_b6a.`new$b6a994d954c8b392`(var1)
        val var4: Atomic_bool = var3
        val var7: UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32 = var6
        return thread_local.Entry_i32(var4, var7)
    }
}
