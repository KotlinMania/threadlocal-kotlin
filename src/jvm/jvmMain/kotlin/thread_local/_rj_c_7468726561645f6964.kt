package thread_local

import org.rustlang.core.Tuple_u64_bool
 import org.rustlang.core.cmp.Reverse_usize
 import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.mono.Mono_0cd
 import org.rustlang.core.mono.Mono_1cd
 import org.rustlang.core.mono.Mono_5a8
 import org.rustlang.core.mono.Mono_a4d
 import org.rustlang.core.option.Option_MutRefalloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global
 import org.rustlang.core.option.Option_core_cmp_Reverse_usize
 import org.rustlang.core.option.Option_thread_local_thread_id_Thread
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.panicking.panic_const
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.core.result.Result_22e160a123
 import org.rustlang.runtime.Utf8View
 import org.rustlang.std.sync.poison.mutex.MutexGuard_thread_local_thread_id_ThreadIdManager
 import org.rustlang.std.thread.local.LocalKey_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread
 import org.rustlang.std.thread.local.LocalKey_thread_local_thread_id_ThreadGuard
 

object _rj_c_7468726561645f6964 {
     // $VF: synthetic method
    private fun _constant_factory_f1f14682d4a9579f_0(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
        )
        ), 
        171, 
        35, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_d2584e9bc2e39b7b_1(): org.rustlang.runtime.Pointer {
        return org.rustlang.runtime.Pointer.constantCell(
        "thread_local::constant::455e031b839e597a", 
        thread_local._rj_c_7468726561645f6964._constant_factory_f1f14682d4a9579f_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_d2584e9bc2e39b7b_2(): org.rustlang.runtime.Pointer {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/thread_id#d2584e9bc2e39b7b", "_constant_factory_d2584e9bc2e39b7b_1") as org.rustlang.runtime.Pointer
    }
    
     // $VF: Could not inline inconsistent finally blocks
 // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    fun `get_slow$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long): thread_local.thread_id.Thread? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var var5: String = "thread_local/thread_id/PointerCodec_thread_local_thread_id_Thread_32bytes_68081f0212"
        val var77: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.cellAligned(null, 32, var5, 8)
        var var6: String = "org/rustlang/std/sync/poison/mutex/PointerCodec_std_sync_poison_mutex_MutexGuard_of_thread_local_thread_id_ThreadIdManager_16bytes_1b80ede757"
        val var84: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.cellAligned(null, 16, var6, 8)
        var var7: org.rustlang.runtime.Pointer = thread_local.thread_id.`THREAD_ID_MANAGER$Static`.THREAD_ID_MANAGER
        val var88: Result_22e160a123 = org.rustlang.std.mono.Mono_62c.`lock$62c4ac45e49a5d29`(var7)
        val var89: Result_22e160a123 = var88
        var var8: org.rustlang.runtime.Pointer = thread_local._rj_c_7468726561645f6964._constant_shared_d2584e9bc2e39b7b_2()
        val var101: MutexGuard_thread_local_thread_id_ThreadIdManager? = Mono_1cd.`unwrap$1cd24c667936c569`(var89, var8)
        var7 = var84
        var7 = var7
        val var102: MutexGuard_thread_local_thread_id_ThreadIdManager? = var101
        var7.set(var102)
        var8 = var84
        
        label288@ {
            label292@ {
                try {
                    var8 = org.rustlang.std.mono.Mono_8f3.`deref_mut$8f37c5551df36218`(var8)
                }catch (var72: Throwable) {
                    break@label292 
                }
                
                try {
                    var8 = var8
                }finally {
                    break@label292 
                }
                
                val var9: kotlin.Long
                try {
                    var9 = thread_local._rj_c_7468726561645f6964.`alloc$7c3b8a123abc820d`(var8)
                }finally {
                    break@label292 
                }
                
                try {
                    var106 = thread_local.thread_id.Thread._rj_m_6e6577(var9)
                }finally {
                    break@label292 
                }
                
                try {
                    var7 = var77
                }finally {
                    break@label292 
                }
                
                var7 = var7
                
                try {
                    var107 = var106
                }finally {
                    break@label292 
                }
                
                val var108: thread_local.thread_id.Thread? = var107
                
                label267@try {
                    var7.set(var108)
                    break@label288 
                }finally {
                    break@label267 
                }
            }
            
            val var85: org.rustlang.runtime.Pointer = var84
            val var86: org.rustlang.runtime.Pointer = var85
            var5 = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager"
            var var79: MutexGuard_thread_local_thread_id_ThreadIdManager? = var86.getObjectAs(var5) as MutexGuard_thread_local_thread_id_ThreadIdManager?
            var79 = var79
            var6 = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager"
            val var74: String = "drop"
            val var94: String = "(Lorg/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager;)V"
            val var12: String = "_rust_drop_fields"
            var79 = var79
            org.rustlang.runtime.Pointer.dropAdtWithCleanup(var79, var6, var74, var94, var12)
            throw var72
        }
        
        var8 = var84
        var8 = var8
        val var95: String = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager"
        var var96: MutexGuard_thread_local_thread_id_ThreadIdManager? = var8.getObjectAs(var95) as MutexGuard_thread_local_thread_id_ThreadIdManager?
        var96 = var96
        val var111: String = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager"
        val var11: String = "drop"
        val var112: String = "(Lorg/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager;)V"
        var var13: String = "_rust_drop_fields"
        var96 = var96
        org.rustlang.runtime.Pointer.dropAdtWithCleanup(var96, var111, var11, var112, var13)
        val var99: org.rustlang.runtime.Pointer = var77
        val var100: org.rustlang.runtime.Pointer = var99
        var13 = "thread_local/thread_id/Thread"
        var var114: thread_local.thread_id.Thread? = var100.getObjectCopyAs(var13) as thread_local.thread_id.Thread?
        var114 = var114
        val var116: Option_thread_local_thread_id_Thread.Some = Option_thread_local_thread_id_Thread.Some(var114)
        val var117: Option_thread_local_thread_id_Thread = var116
        var0 = var0
        Mono_0cd.`set$0cd7db7059e687ae`(var0, var117)
        var0 = org.rustlang.runtime.Pointer.constantCell(
        "thread_local::constant::273df3ed63869aa2", 
        LocalKey_thread_local_thread_id_ThreadGuard(
        thread_local.ClosureFnPtrImpl_Closure_91aff550a94c4b8c_FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard_to_Pointer()
        ), 
        8L, 
        "org/rustlang/std/thread/local/PointerCodec_std_thread_local_LocalKey_of_thread_local_thread_id_ThreadGuard_8bytes_e84687e1d0", 
        8L
        )
        val var118: org.rustlang.runtime.Pointer = var77
        val var119: org.rustlang.runtime.Pointer? = var118.projectStructField("thread_local/thread_id/Thread", "id", 0L, 8L, null)
        val var120: thread_local.Closure_1d613c4c37d881a7 = thread_local.Closure_1d613c4c37d881a7(var119)
        org.rustlang.std.mono.Mono_2a7.`with$2a7d767976d90d94`(var0, var120)
        val var82: org.rustlang.runtime.Pointer = var77
        val var83: org.rustlang.runtime.Pointer = var82
        val var121: String = "thread_local/thread_id/Thread"
        var114 = var83.getObjectAs(var121) as thread_local.thread_id.Thread?
        return var114
    }
    
    fun get_slow(var0: org.rustlang.runtime.Pointer?): thread_local.thread_id.Thread? {
        return thread_local._rj_c_7468726561645f6964.`get_slow$relative`(var0, 0L, 0L)
    }
    
     // $VF: synthetic method
    private fun _constant_factory_5663d90cfef2274e_3(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
        )
        ), 
        67, 
        52, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_71adf25fb93955ef_4(): org.rustlang.runtime.Pointer {
        return org.rustlang.runtime.Pointer.constantCell(
        "thread_local::constant::034ef0584a5784f3", 
        thread_local._rj_c_7468726561645f6964._constant_factory_5663d90cfef2274e_3(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_71adf25fb93955ef_5(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/thread_id#71adf25fb93955ef", "_constant_factory_71adf25fb93955ef_4") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: synthetic method
    private fun _constant_factory_50dc3e7c5661cc84_6(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
        )
        ), 
        67, 
        22, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_45b9a08a9c5062fa_7(): org.rustlang.runtime.Pointer {
        return org.rustlang.runtime.Pointer.constantCell(
        "thread_local::constant::a65df20b308d5211", 
        thread_local._rj_c_7468726561645f6964._constant_factory_50dc3e7c5661cc84_6(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_45b9a08a9c5062fa_8(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/thread_id#45b9a08a9c5062fa", "_constant_factory_45b9a08a9c5062fa_7") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: synthetic method
    private fun _constant_factory_50dc3e7c5661cc84_9(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
        )
        ), 
        67, 
        22, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_45b9a08a9c5062fa_10(): org.rustlang.runtime.Pointer {
        return org.rustlang.runtime.Pointer.constantCell(
        "thread_local::constant::a65df20b308d5211", 
        thread_local._rj_c_7468726561645f6964._constant_factory_50dc3e7c5661cc84_9(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_45b9a08a9c5062fa_11(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/thread_id#45b9a08a9c5062fa", "_constant_factory_45b9a08a9c5062fa_10") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: synthetic method
    private fun _constant_factory_ebb97e095edddec6_12(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
        )
        ), 
        68, 
        27, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_4c72da3287cd0521_13(): org.rustlang.runtime.Pointer {
        return org.rustlang.runtime.Pointer.constantCell(
        "thread_local::constant::97e5e97d72647ccb", 
        thread_local._rj_c_7468726561645f6964._constant_factory_ebb97e095edddec6_12(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_4c72da3287cd0521_14(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/thread_id#4c72da3287cd0521", "_constant_factory_4c72da3287cd0521_13") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: synthetic method
    private fun _constant_factory_dbe5a55222e51e36_15(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
        )
        ), 
        69, 
        26, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_990c57b52013d192_16(): org.rustlang.runtime.Pointer {
        return org.rustlang.runtime.Pointer.constantCell(
        "thread_local::constant::d5ef01fe2e226d7b", 
        thread_local._rj_c_7468726561645f6964._constant_factory_dbe5a55222e51e36_15(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_990c57b52013d192_17(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/thread_id#990c57b52013d192", "_constant_factory_990c57b52013d192_16") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: synthetic method
    private fun _constant_factory_705a83d5f8ac3327_18(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
        )
        ), 
        69, 
        21, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_c6cc38a8d5a48d2a_19(): org.rustlang.runtime.Pointer {
        return org.rustlang.runtime.Pointer.constantCell(
        "thread_local::constant::73843db4863293a2", 
        thread_local._rj_c_7468726561645f6964._constant_factory_705a83d5f8ac3327_18(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_c6cc38a8d5a48d2a_20(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/thread_id#c6cc38a8d5a48d2a", "_constant_factory_c6cc38a8d5a48d2a_19") as org.rustlang.runtime.Pointer?
    }
    
    fun `new$8743d761975e57b3`(var0: kotlin.Long): thread_local.thread_id.Thread {
        var var2: kotlin.Long = org.rustlang.core.convert._rj_c_6e756d.`from$6d107b138267e945`(64.toByte())
        var var4: Tuple_u64_bool = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var0, 1L)
        var var5: kotlin.Int = var4.field1.toInt()
        var5 = (!var5).toInt()
        if (!var5) {
            val var43: org.rustlang.runtime.Pointer? = thread_local._rj_c_7468726561645f6964._constant_shared_71adf25fb93955ef_5()
            panic_const.panic_const_add_overflow(var43)
            val var44: String = "Diverging Rust panic call returned unexpectedly"
            val var45: AssertionError = AssertionError(var44)
            throw var45
        } else {
            var4 = var4
            var var6: kotlin.Long = var4.field0
            var5 = org.rustlang.core._rj_c_6e756d.`leading_zeros$bdfebbe2fd712252`(var6)
            var6 = var5.toLong() and 4294967295L
            var4 = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var2, var6)
            var var48: kotlin.Boolean = var4.field1
            var48 = !var48
            if (!var48) {
                val var40: org.rustlang.runtime.Pointer? = thread_local._rj_c_7468726561645f6964._constant_shared_45b9a08a9c5062fa_8()
                panic_const.panic_const_sub_overflow(var40)
                val var41: String = "Diverging Rust panic call returned unexpectedly"
                val var42: AssertionError = AssertionError(var41)
                throw var42
            } else {
                var4 = var4
                var6 = var4.field0
                var4 = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var6, 1L)
                var48 = var4.field1
                var48 = !var48
                if (!var48) {
                    val var37: org.rustlang.runtime.Pointer? = thread_local._rj_c_7468726561645f6964._constant_shared_45b9a08a9c5062fa_11()
                    panic_const.panic_const_sub_overflow(var37)
                    val var38: String = "Diverging Rust panic call returned unexpectedly"
                    val var39: AssertionError = AssertionError(var38)
                    throw var39
                } else {
                    var4 = var4
                    var6 = var4.field0
                    var48 = Long.compareUnsigned(var6, 64L) < 0
                    var48 = var48
                    if (!var48) {
                        val var34: org.rustlang.runtime.Pointer? = thread_local._rj_c_7468726561645f6964._constant_shared_4c72da3287cd0521_14()
                        panic_const.panic_const_shl_overflow(var34)
                        val var35: String = "Diverging Rust panic call returned unexpectedly"
                        val var36: AssertionError = AssertionError(var35)
                        throw var36
                    } else {
                        var2 = 1L shl (var6.toInt() and 63)
                        var4 = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var2, 1L)
                        var48 = var4.field1
                        var48 = !var48
                        if (!var48) {
                            val var31: org.rustlang.runtime.Pointer? = thread_local._rj_c_7468726561645f6964._constant_shared_990c57b52013d192_17()
                            panic_const.panic_const_sub_overflow(var31)
                            val var32: String = "Diverging Rust panic call returned unexpectedly"
                            val var33: AssertionError = AssertionError(var32)
                            throw var33
                        } else {
                            var4 = var4
                            var var8: kotlin.Long = var4.field0
                            var4 = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var0, var8)
                            var48 = var4.field1
                            var48 = !var48
                            if (!var48) {
                                val var28: org.rustlang.runtime.Pointer? = thread_local._rj_c_7468726561645f6964._constant_shared_c6cc38a8d5a48d2a_20()
                                panic_const.panic_const_sub_overflow(var28)
                                val var29: String = "Diverging Rust panic call returned unexpectedly"
                                val var30: AssertionError = AssertionError(var29)
                                throw var30
                            } else {
                                var4 = var4
                                var8 = var4.field0
                                return thread_local.thread_id.Thread(var0, var6, var2, var8)
                            }
                        }
                    }
                }
            }
        }
    }
    
    fun `free$d24d8729bf389442$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: kotlin.Long) {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var0 = var0
        val var7: String = "thread_local/thread_id/ThreadIdManager"
        val var8: String = "free_list"
        val var9: String = "org/rustlang/core/option/PointerCodec_core_option_Option_of_alloc_collections_binary_heap_BinaryHeap_of_core_cmp_Reverse_of_usize_and_alloc_alloc_Global_24bytes_e0fdb60a23"
        val var16: org.rustlang.runtime.Pointer? = var0.projectStructField(var7, var8, 0L, 24L, var9)
        val var17: org.rustlang.runtime.Pointer? = Mono_a4d.`get_or_insert_with$a4df0bf9782deb96`(var16)
        val var15: Reverse_usize = Reverse_usize(var5)
        val var18: org.rustlang.runtime.Pointer? = var17
        org.rustlang.alloc.mono.Mono_708.`push$7088a1eead3233bf`(var18, var15)
    }
    
    fun `free$d24d8729bf389442`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long) {
        thread_local._rj_c_7468726561645f6964.`free$d24d8729bf389442$relative`(var0, 0L, 0L, var1)
    }
    
     // $VF: synthetic method
    private fun _constant_factory_c6775cab21ed7702_21(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
        )
        ), 
        38, 
        13, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_49cf2e0074979cf9_22(): org.rustlang.runtime.Pointer {
        return org.rustlang.runtime.Pointer.constantCell(
        "thread_local::constant::b0911a94dd48b367", 
        thread_local._rj_c_7468726561645f6964._constant_factory_c6775cab21ed7702_21(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_49cf2e0074979cf9_23(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/thread_id#49cf2e0074979cf9", "_constant_factory_49cf2e0074979cf9_22") as org.rustlang.runtime.Pointer?
    }
    
    fun `alloc$7c3b8a123abc820d$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long): kotlin.Long {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        val var5: org.rustlang.runtime.Pointer = var0
        val var6: String = "thread_local/thread_id/ThreadIdManager"
        var var7: String = "free_list"
        var var8: String = "org/rustlang/core/option/PointerCodec_core_option_Option_of_alloc_collections_binary_heap_BinaryHeap_of_core_cmp_Reverse_of_usize_and_alloc_alloc_Global_24bytes_e0fdb60a23"
        val var45: org.rustlang.runtime.Pointer? = var5.projectStructField(var6, var7, 0L, 24L, var8)
        val var46: Option_MutRefalloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global = org.rustlang.core.mono.Mono_6f4.`as_mut$6f4a8801a34aded6`(var45)
        val var47: Option_MutRefalloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global = var46
        val var28: thread_local.Closure_f293328e47475626 = thread_local.Closure_f293328e47475626()
        val var29: Option_core_cmp_Reverse_usize? = Mono_5a8.`and_then$5a8a8811cd1e406f`(var47, var28)
        val var48: Option_core_cmp_Reverse_usize? = var29
        var var9: kotlin.Long = Option_core_cmp_Reverse_usize._unionDiscriminant(var48)
        val var11: kotlin.Long
        if (var9 != 1L) {
            if (var9 != 0L) {
                val var26: String = "Unreachable code reached"
                val var27: RuntimeException = RuntimeException(var26)
                throw var27
            }
            
            val var30: org.rustlang.runtime.Pointer? = var0
            val var31: org.rustlang.runtime.Pointer? = var30
            var8 = "thread_local/thread_id/ThreadIdManager"
            var var50: thread_local.thread_id.ThreadIdManager = var31.getObjectAs(var8) as thread_local.thread_id.ThreadIdManager
            var50 = var50
            var9 = var50.free_from
            val var52: org.rustlang.runtime.Pointer? = var0
            val var53: org.rustlang.runtime.Pointer? = var52
            var7 = "thread_local/thread_id/ThreadIdManager"
            var var33: thread_local.thread_id.ThreadIdManager = var53.getObjectAs(var7) as thread_local.thread_id.ThreadIdManager
            var33 = var33
            var var13: kotlin.Long = var33.free_from
            val var35: Tuple_u64_bool = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var13, 1L)
            var var15: kotlin.Boolean = var35.field1
            var15 = !var15
            if (!var15) {
                var0 = thread_local._rj_c_7468726561645f6964._constant_shared_49cf2e0074979cf9_23()
                panic_const.panic_const_add_overflow(var0)
                val var24: String = "Diverging Rust panic call returned unexpectedly"
                val var25: AssertionError = AssertionError(var24)
                throw var25
            }
            
            val var36: Tuple_u64_bool = var35
            var13 = var36.field0
            val var37: org.rustlang.runtime.Pointer? = var0
            val var38: org.rustlang.runtime.Pointer? = var37
            val var54: String = "thread_local/thread_id/ThreadIdManager"
            var50 = var38.getObjectAs(var54) as thread_local.thread_id.ThreadIdManager
            var50 = var50
            var50.free_from = var13
            var0 = var0
            var0 = var0
            var0.commitMemoryView()
            var11 = var9
        } else {
            val var39: Option_core_cmp_Reverse_usize? = var29
            val var40: Option_core_cmp_Reverse_usize.Some = var39 as Option_core_cmp_Reverse_usize.Some
            val var41: Reverse_usize? = var40.value
            val var42: Reverse_usize? = var41
            var idx: Reverse_usize = org.rustlang.runtime.Pointer.copyManagedValue(var42) as Reverse_usize
            idx = idx
            var9 = idx._rj_f_30
            var11 = var9
        }
        
        return var11
    }
    
    fun `alloc$7c3b8a123abc820d`(var0: org.rustlang.runtime.Pointer): kotlin.Long {
        return thread_local._rj_c_7468726561645f6964.`alloc$7c3b8a123abc820d$relative`(var0, 0L, 0L)
    }
    
     // $VF: synthetic method
    private fun _constant_factory_f88cb785903f29e8_24(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
        )
        ), 
        152, 
        17, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_164ff77180631e7b_25(): org.rustlang.runtime.Pointer {
        return org.rustlang.runtime.Pointer.constantCell(
        "thread_local::constant::12ed5046dc1cc5d5", 
        thread_local._rj_c_7468726561645f6964._constant_factory_f88cb785903f29e8_24(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_164ff77180631e7b_26(): org.rustlang.runtime.Pointer {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/thread_id#164ff77180631e7b", "_constant_factory_164ff77180631e7b_25") as org.rustlang.runtime.Pointer
    }
    
     // $VF: Could not inline inconsistent finally blocks
 // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    fun `drop$a66a2d97788e8f25$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long) {
        var var0: org.rustlang.runtime.Pointer = var0
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var var5: String = "org/rustlang/std/sync/poison/mutex/PointerCodec_std_sync_poison_mutex_MutexGuard_of_thread_local_thread_id_ThreadIdManager_16bytes_1b80ede757"
        val var41: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.cellAligned(null, 16, var5, 8)
        var var6: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.constantCell(
        "thread_local::constant::64a9cbaae537b5d2", 
        LocalKey_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread(thread_local.ClosureFnPtrImpl_3f7db6a8a3()), 
        8L, 
        "org/rustlang/std/thread/local/PointerCodec_std_thread_local_LocalKey_of_core_cell_Cell_of_core_option_Option_of_thread_local_thread_id_Thread_8bytes_767e188c76", 
        8L
        )
        val var7: thread_local.Closure_63ce051f2942be80 = thread_local.Closure_63ce051f2942be80()
        org.rustlang.std.mono.Mono_ac9.`try_with$ac99d2e7646ca5f2`(var6, var7)
        val var55: org.rustlang.runtime.Pointer? = thread_local.thread_id.`THREAD_ID_MANAGER$Static`.THREAD_ID_MANAGER
        val var56: Result_22e160a123 = org.rustlang.std.mono.Mono_62c.`lock$62c4ac45e49a5d29`(var55)
        val var57: Result_22e160a123 = var56
        var6 = thread_local._rj_c_7468726561645f6964._constant_shared_164ff77180631e7b_26()
        val var46: MutexGuard_thread_local_thread_id_ThreadIdManager? = Mono_1cd.`unwrap$1cd24c667936c569`(var57, var6)
        val var58: org.rustlang.runtime.Pointer = var41
        val var59: org.rustlang.runtime.Pointer = var58
        val var47: MutexGuard_thread_local_thread_id_ThreadIdManager? = var46
        var59.set(var47)
        var6 = var41
        
        label131@ {
            label135@ {
                try {
                    var6 = org.rustlang.std.mono.Mono_8f3.`deref_mut$8f37c5551df36218`(var6)
                }catch (var33: Throwable) {
                    break@label135 
                }
                
                var0 = var0
                var0 = var0.projectStructField(
                "thread_local/thread_id/ThreadGuard", "id", 0L, 8L, "org/rustlang/core/cell/PointerCodec_core_cell_Cell_of_usize_8bytes_9b1390268c"
                )
                
                val var8: kotlin.Long
                try {
                    var8 = org.rustlang.core.mono.Mono_3f9.`get$3f9deba4689970a5`(var0)
                }finally {
                    break@label135 
                }
                
                try {
                    var6 = var6
                }finally {
                    break@label135 
                }
                
                label120@try {
                    thread_local._rj_c_7468726561645f6964.`free$d24d8729bf389442`(var6, var8)
                    break@label131 
                }finally {
                    break@label120 
                }
            }
            
            val var42: org.rustlang.runtime.Pointer = var41
            val var43: org.rustlang.runtime.Pointer = var42
            val var11: String = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager"
            var var63: MutexGuard_thread_local_thread_id_ThreadIdManager? = var43.getObjectAs(var11) as MutexGuard_thread_local_thread_id_ThreadIdManager?
            var63 = var63
            var5 = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager"
            val var10: String = "drop"
            val var60: String = "(Lorg/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager;)V"
            val var51: String = "_rust_drop_fields"
            var63 = var63
            org.rustlang.runtime.Pointer.dropAdtWithCleanup(var63, var5, var10, var60, var51)
            throw var33
        }
        
        var6 = var41
        var6 = var6
        val var37: String = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager"
        var var38: MutexGuard_thread_local_thread_id_ThreadIdManager? = var6.getObjectAs(var37) as MutexGuard_thread_local_thread_id_ThreadIdManager?
        var38 = var38
        val var54: String = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager"
        val var61: String = "drop"
        val var62: String = "(Lorg/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager;)V"
        val var66: String = "_rust_drop_fields"
        var38 = var38
        org.rustlang.runtime.Pointer.dropAdtWithCleanup(var38, var54, var61, var62, var66)
    }
    
    fun `drop$a66a2d97788e8f25`(var0: org.rustlang.runtime.Pointer) {
        thread_local._rj_c_7468726561645f6964.`drop$a66a2d97788e8f25$relative`(var0, 0L, 0L)
    }
    
    fun get(): thread_local.thread_id.Thread? {
        val var0: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::64a9cbaae537b5d2", 
        LocalKey_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread(thread_local.ClosureFnPtrImpl_3f7db6a8a3()), 
        8L, 
        "org/rustlang/std/thread/local/PointerCodec_std_thread_local_LocalKey_of_core_cell_Cell_of_core_option_Option_of_thread_local_thread_id_Thread_8bytes_767e188c76", 
        8L
        )
        val var1: thread_local.Closure_483d68dab6e326be = thread_local.Closure_483d68dab6e326be()
        return org.rustlang.std.mono.Mono_f79.`with$f7970ef2626d49b3`(var0, var1)
    }
}
