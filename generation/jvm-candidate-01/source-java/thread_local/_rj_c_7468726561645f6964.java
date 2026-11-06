package thread_local;

import org.rustlang.alloc.mono.Mono_708;
import org.rustlang.core.Tuple_u64_bool;
import org.rustlang.core.cmp.Reverse_usize;
import org.rustlang.core.convert._rj_c_6e756d;
import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.mono.Mono_0cd;
import org.rustlang.core.mono.Mono_1cd;
import org.rustlang.core.mono.Mono_3f9;
import org.rustlang.core.mono.Mono_5a8;
import org.rustlang.core.mono.Mono_6f4;
import org.rustlang.core.mono.Mono_a4d;
import org.rustlang.core.option.Option_MutRefalloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global;
import org.rustlang.core.option.Option_core_cmp_Reverse_usize;
import org.rustlang.core.option.Option_thread_local_thread_id_Thread;
import org.rustlang.core.option.Option_thread_local_thread_id_Thread.Some;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.panicking.panic_const;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.core.result.Result_22e160a123;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.Utf8View;
import org.rustlang.std.mono.Mono_2a7;
import org.rustlang.std.mono.Mono_62c;
import org.rustlang.std.mono.Mono_8f3;
import org.rustlang.std.mono.Mono_ac9;
import org.rustlang.std.mono.Mono_f79;
import org.rustlang.std.sync.poison.mutex.MutexGuard_thread_local_thread_id_ThreadIdManager;
import org.rustlang.std.thread.local.LocalKey_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread;
import org.rustlang.std.thread.local.LocalKey_thread_local_thread_id_ThreadGuard;
import thread_local.thread_id.THREAD_ID_MANAGER$Static;
import thread_local.thread_id.Thread;
import thread_local.thread_id.ThreadIdManager;

public class _rj_c_7468726561645f6964 {
   // $VF: synthetic method
   private static Location _constant_factory_f1f14682d4a9579f_0() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
            )
         ),
         171,
         35,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_d2584e9bc2e39b7b_1() {
      return Pointer.constantCell(
         "thread_local::constant::455e031b839e597a",
         _constant_factory_f1f14682d4a9579f_0(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_d2584e9bc2e39b7b_2() {
      return (Pointer)Pointer.sharedConstant("thread_local/thread_id#d2584e9bc2e39b7b", "_constant_factory_d2584e9bc2e39b7b_1");
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static Thread get_slow$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      String var5 = "thread_local/thread_id/PointerCodec_thread_local_thread_id_Thread_32bytes_68081f0212";
      Pointer var77 = Pointer.cellAligned(null, 32, var5, 8);
      String var6 = "org/rustlang/std/sync/poison/mutex/PointerCodec_std_sync_poison_mutex_MutexGuard_of_thread_local_thread_id_ThreadIdManager_16bytes_1b80ede757";
      Pointer var84 = Pointer.cellAligned(null, 16, var6, 8);
      Pointer var7 = THREAD_ID_MANAGER$Static.THREAD_ID_MANAGER;
      Result_22e160a123 var88 = Mono_62c.lock$62c4ac45e49a5d29(var7);
      Result_22e160a123 var89 = var88;
      Pointer var8 = _constant_shared_d2584e9bc2e39b7b_2();
      MutexGuard_thread_local_thread_id_ThreadIdManager var101 = Mono_1cd.unwrap$1cd24c667936c569(var89, var8);
      var7 = var84;
      var7 = var7;
      MutexGuard_thread_local_thread_id_ThreadIdManager var102 = var101;
      var7.set(var102);
      var8 = var84;

      label288: {
         label292: {
            try {
               var8 = Mono_8f3.deref_mut$8f37c5551df36218(var8);
            } catch (Throwable var72) {
               break label292;
            }

            try {
               var8 = var8;
            } finally {
               break label292;
            }

            long var9;
            try {
               var9 = alloc$7c3b8a123abc820d(var8);
            } finally {
               break label292;
            }

            try {
               var106 = Thread._rj_m_6e6577(var9);
            } finally {
               break label292;
            }

            try {
               var7 = var77;
            } finally {
               break label292;
            }

            var7 = var7;

            try {
               var107 = var106;
            } finally {
               break label292;
            }

            Thread var108 = var107;

            label267:
            try {
               var7.set(var108);
               break label288;
            } finally {
               break label267;
            }
         }

         Pointer var85 = var84;
         Pointer var86 = var85;
         var5 = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager";
         MutexGuard_thread_local_thread_id_ThreadIdManager var79 = (MutexGuard_thread_local_thread_id_ThreadIdManager)var86.getObjectAs(var5);
         var79 = var79;
         var6 = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager";
         String var74 = "drop";
         String var94 = "(Lorg/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager;)V";
         String var12 = "_rust_drop_fields";
         var79 = var79;
         Pointer.dropAdtWithCleanup(var79, var6, var74, var94, var12);
         throw var72;
      }

      var8 = var84;
      var8 = var8;
      String var95 = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager";
      MutexGuard_thread_local_thread_id_ThreadIdManager var96 = (MutexGuard_thread_local_thread_id_ThreadIdManager)var8.getObjectAs(var95);
      var96 = var96;
      String var111 = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager";
      String var11 = "drop";
      String var112 = "(Lorg/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager;)V";
      String var13 = "_rust_drop_fields";
      var96 = var96;
      Pointer.dropAdtWithCleanup(var96, var111, var11, var112, var13);
      Pointer var99 = var77;
      Pointer var100 = var99;
      var13 = "thread_local/thread_id/Thread";
      Thread var114 = (Thread)var100.getObjectCopyAs(var13);
      var114 = var114;
      Some var116 = new Some(var114);
      Option_thread_local_thread_id_Thread var117 = var116;
      var0 = var0;
      Mono_0cd.set$0cd7db7059e687ae(var0, var117);
      var0 = Pointer.constantCell(
         "thread_local::constant::273df3ed63869aa2",
         new LocalKey_thread_local_thread_id_ThreadGuard(
            new ClosureFnPtrImpl_Closure_91aff550a94c4b8c_FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard_to_Pointer()
         ),
         8L,
         "org/rustlang/std/thread/local/PointerCodec_std_thread_local_LocalKey_of_thread_local_thread_id_ThreadGuard_8bytes_e84687e1d0",
         8L
      );
      Pointer var118 = var77;
      Pointer var119 = var118.projectStructField("thread_local/thread_id/Thread", "id", 0L, 8L, null);
      Closure_1d613c4c37d881a7 var120 = new Closure_1d613c4c37d881a7(var119);
      Mono_2a7.with$2a7d767976d90d94(var0, var120);
      Pointer var82 = var77;
      Pointer var83 = var82;
      String var121 = "thread_local/thread_id/Thread";
      var114 = (Thread)var83.getObjectAs(var121);
      return var114;
   }

   public static Thread get_slow(Pointer var0) {
      return get_slow$relative(var0, 0L, 0L);
   }

   // $VF: synthetic method
   private static Location _constant_factory_5663d90cfef2274e_3() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
            )
         ),
         67,
         52,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_71adf25fb93955ef_4() {
      return Pointer.constantCell(
         "thread_local::constant::034ef0584a5784f3",
         _constant_factory_5663d90cfef2274e_3(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_71adf25fb93955ef_5() {
      return (Pointer)Pointer.sharedConstant("thread_local/thread_id#71adf25fb93955ef", "_constant_factory_71adf25fb93955ef_4");
   }

   // $VF: synthetic method
   private static Location _constant_factory_50dc3e7c5661cc84_6() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
            )
         ),
         67,
         22,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_45b9a08a9c5062fa_7() {
      return Pointer.constantCell(
         "thread_local::constant::a65df20b308d5211",
         _constant_factory_50dc3e7c5661cc84_6(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_45b9a08a9c5062fa_8() {
      return (Pointer)Pointer.sharedConstant("thread_local/thread_id#45b9a08a9c5062fa", "_constant_factory_45b9a08a9c5062fa_7");
   }

   // $VF: synthetic method
   private static Location _constant_factory_50dc3e7c5661cc84_9() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
            )
         ),
         67,
         22,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_45b9a08a9c5062fa_10() {
      return Pointer.constantCell(
         "thread_local::constant::a65df20b308d5211",
         _constant_factory_50dc3e7c5661cc84_9(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_45b9a08a9c5062fa_11() {
      return (Pointer)Pointer.sharedConstant("thread_local/thread_id#45b9a08a9c5062fa", "_constant_factory_45b9a08a9c5062fa_10");
   }

   // $VF: synthetic method
   private static Location _constant_factory_ebb97e095edddec6_12() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
            )
         ),
         68,
         27,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_4c72da3287cd0521_13() {
      return Pointer.constantCell(
         "thread_local::constant::97e5e97d72647ccb",
         _constant_factory_ebb97e095edddec6_12(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_4c72da3287cd0521_14() {
      return (Pointer)Pointer.sharedConstant("thread_local/thread_id#4c72da3287cd0521", "_constant_factory_4c72da3287cd0521_13");
   }

   // $VF: synthetic method
   private static Location _constant_factory_dbe5a55222e51e36_15() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
            )
         ),
         69,
         26,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_990c57b52013d192_16() {
      return Pointer.constantCell(
         "thread_local::constant::d5ef01fe2e226d7b",
         _constant_factory_dbe5a55222e51e36_15(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_990c57b52013d192_17() {
      return (Pointer)Pointer.sharedConstant("thread_local/thread_id#990c57b52013d192", "_constant_factory_990c57b52013d192_16");
   }

   // $VF: synthetic method
   private static Location _constant_factory_705a83d5f8ac3327_18() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
            )
         ),
         69,
         21,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_c6cc38a8d5a48d2a_19() {
      return Pointer.constantCell(
         "thread_local::constant::73843db4863293a2",
         _constant_factory_705a83d5f8ac3327_18(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_c6cc38a8d5a48d2a_20() {
      return (Pointer)Pointer.sharedConstant("thread_local/thread_id#c6cc38a8d5a48d2a", "_constant_factory_c6cc38a8d5a48d2a_19");
   }

   public static Thread new$8743d761975e57b3(long var0) {
      long var2 = _rj_c_6e756d.from$6d107b138267e945((byte)64);
      Tuple_u64_bool var4 = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var0, 1L);
      int var5 = var4.field1;
      var5 = !var5;
      if (!var5) {
         Pointer var43 = _constant_shared_71adf25fb93955ef_5();
         panic_const.panic_const_add_overflow(var43);
         String var44 = "Diverging Rust panic call returned unexpectedly";
         AssertionError var45 = new AssertionError(var44);
         throw var45;
      } else {
         var4 = var4;
         long var6 = var4.field0;
         var5 = org.rustlang.core._rj_c_6e756d.leading_zeros$bdfebbe2fd712252(var6);
         var6 = var5 & 4294967295L;
         var4 = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var2, var6);
         boolean var48 = var4.field1;
         var48 = !var48;
         if (!var48) {
            Pointer var40 = _constant_shared_45b9a08a9c5062fa_8();
            panic_const.panic_const_sub_overflow(var40);
            String var41 = "Diverging Rust panic call returned unexpectedly";
            AssertionError var42 = new AssertionError(var41);
            throw var42;
         } else {
            var4 = var4;
            var6 = var4.field0;
            var4 = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var6, 1L);
            var48 = var4.field1;
            var48 = !var48;
            if (!var48) {
               Pointer var37 = _constant_shared_45b9a08a9c5062fa_11();
               panic_const.panic_const_sub_overflow(var37);
               String var38 = "Diverging Rust panic call returned unexpectedly";
               AssertionError var39 = new AssertionError(var38);
               throw var39;
            } else {
               var4 = var4;
               var6 = var4.field0;
               var48 = Long.compareUnsigned(var6, 64L) < 0;
               var48 = var48;
               if (!var48) {
                  Pointer var34 = _constant_shared_4c72da3287cd0521_14();
                  panic_const.panic_const_shl_overflow(var34);
                  String var35 = "Diverging Rust panic call returned unexpectedly";
                  AssertionError var36 = new AssertionError(var35);
                  throw var36;
               } else {
                  var2 = 1L << ((int)var6 & 63);
                  var4 = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var2, 1L);
                  var48 = var4.field1;
                  var48 = !var48;
                  if (!var48) {
                     Pointer var31 = _constant_shared_990c57b52013d192_17();
                     panic_const.panic_const_sub_overflow(var31);
                     String var32 = "Diverging Rust panic call returned unexpectedly";
                     AssertionError var33 = new AssertionError(var32);
                     throw var33;
                  } else {
                     var4 = var4;
                     long var8 = var4.field0;
                     var4 = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var0, var8);
                     var48 = var4.field1;
                     var48 = !var48;
                     if (!var48) {
                        Pointer var28 = _constant_shared_c6cc38a8d5a48d2a_20();
                        panic_const.panic_const_sub_overflow(var28);
                        String var29 = "Diverging Rust panic call returned unexpectedly";
                        AssertionError var30 = new AssertionError(var29);
                        throw var30;
                     } else {
                        var4 = var4;
                        var8 = var4.field0;
                        return new Thread(var0, var6, var2, var8);
                     }
                  }
               }
            }
         }
      }
   }

   public static void free$d24d8729bf389442$relative(Pointer var0, long var1, long var3, long var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var0 = var0;
      String var7 = "thread_local/thread_id/ThreadIdManager";
      String var8 = "free_list";
      String var9 = "org/rustlang/core/option/PointerCodec_core_option_Option_of_alloc_collections_binary_heap_BinaryHeap_of_core_cmp_Reverse_of_usize_and_alloc_alloc_Global_24bytes_e0fdb60a23";
      Pointer var16 = var0.projectStructField(var7, var8, 0L, 24L, var9);
      Pointer var17 = Mono_a4d.get_or_insert_with$a4df0bf9782deb96(var16);
      Reverse_usize var15 = new Reverse_usize(var5);
      Pointer var18 = var17;
      Mono_708.push$7088a1eead3233bf(var18, var15);
   }

   public static void free$d24d8729bf389442(Pointer var0, long var1) {
      free$d24d8729bf389442$relative(var0, 0L, 0L, var1);
   }

   // $VF: synthetic method
   private static Location _constant_factory_c6775cab21ed7702_21() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
            )
         ),
         38,
         13,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_49cf2e0074979cf9_22() {
      return Pointer.constantCell(
         "thread_local::constant::b0911a94dd48b367",
         _constant_factory_c6775cab21ed7702_21(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_49cf2e0074979cf9_23() {
      return (Pointer)Pointer.sharedConstant("thread_local/thread_id#49cf2e0074979cf9", "_constant_factory_49cf2e0074979cf9_22");
   }

   public static long alloc$7c3b8a123abc820d$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Pointer var5 = var0;
      String var6 = "thread_local/thread_id/ThreadIdManager";
      String var7 = "free_list";
      String var8 = "org/rustlang/core/option/PointerCodec_core_option_Option_of_alloc_collections_binary_heap_BinaryHeap_of_core_cmp_Reverse_of_usize_and_alloc_alloc_Global_24bytes_e0fdb60a23";
      Pointer var45 = var5.projectStructField(var6, var7, 0L, 24L, var8);
      Option_MutRefalloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global var46 = Mono_6f4.as_mut$6f4a8801a34aded6(var45);
      Option_MutRefalloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global var47 = var46;
      Closure_f293328e47475626 var28 = new Closure_f293328e47475626();
      Option_core_cmp_Reverse_usize var29 = Mono_5a8.and_then$5a8a8811cd1e406f(var47, var28);
      Option_core_cmp_Reverse_usize var48 = var29;
      long var9 = Option_core_cmp_Reverse_usize._unionDiscriminant(var48);
      long var11;
      if (var9 != 1L) {
         if (var9 != 0L) {
            String var26 = "Unreachable code reached";
            RuntimeException var27 = new RuntimeException(var26);
            throw var27;
         }

         Pointer var30 = var0;
         Pointer var31 = var30;
         var8 = "thread_local/thread_id/ThreadIdManager";
         ThreadIdManager var50 = (ThreadIdManager)var31.getObjectAs(var8);
         var50 = var50;
         var9 = var50.free_from;
         Pointer var52 = var0;
         Pointer var53 = var52;
         var7 = "thread_local/thread_id/ThreadIdManager";
         ThreadIdManager var33 = (ThreadIdManager)var53.getObjectAs(var7);
         var33 = var33;
         long var13 = var33.free_from;
         Tuple_u64_bool var35 = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var13, 1L);
         boolean var15 = var35.field1;
         var15 = !var15;
         if (!var15) {
            var0 = _constant_shared_49cf2e0074979cf9_23();
            panic_const.panic_const_add_overflow(var0);
            String var24 = "Diverging Rust panic call returned unexpectedly";
            AssertionError var25 = new AssertionError(var24);
            throw var25;
         }

         Tuple_u64_bool var36 = var35;
         var13 = var36.field0;
         Pointer var37 = var0;
         Pointer var38 = var37;
         String var54 = "thread_local/thread_id/ThreadIdManager";
         var50 = (ThreadIdManager)var38.getObjectAs(var54);
         var50 = var50;
         var50.free_from = var13;
         var0 = var0;
         var0 = var0;
         var0.commitMemoryView();
         var11 = var9;
      } else {
         Option_core_cmp_Reverse_usize var39 = var29;
         org.rustlang.core.option.Option_core_cmp_Reverse_usize.Some var40 = (org.rustlang.core.option.Option_core_cmp_Reverse_usize.Some)var39;
         Reverse_usize var41 = var40.value;
         Reverse_usize var42 = var41;
         Reverse_usize idx = (Reverse_usize)Pointer.copyManagedValue(var42);
         idx = idx;
         var9 = idx._rj_f_30;
         var11 = var9;
      }

      return var11;
   }

   public static long alloc$7c3b8a123abc820d(Pointer var0) {
      return alloc$7c3b8a123abc820d$relative(var0, 0L, 0L);
   }

   // $VF: synthetic method
   private static Location _constant_factory_f88cb785903f29e8_24() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/thread_id.rs"
            )
         ),
         152,
         17,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_164ff77180631e7b_25() {
      return Pointer.constantCell(
         "thread_local::constant::12ed5046dc1cc5d5",
         _constant_factory_f88cb785903f29e8_24(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_164ff77180631e7b_26() {
      return (Pointer)Pointer.sharedConstant("thread_local/thread_id#164ff77180631e7b", "_constant_factory_164ff77180631e7b_25");
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void drop$a66a2d97788e8f25$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      String var5 = "org/rustlang/std/sync/poison/mutex/PointerCodec_std_sync_poison_mutex_MutexGuard_of_thread_local_thread_id_ThreadIdManager_16bytes_1b80ede757";
      Pointer var41 = Pointer.cellAligned(null, 16, var5, 8);
      Pointer var6 = Pointer.constantCell(
         "thread_local::constant::64a9cbaae537b5d2",
         new LocalKey_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread(new ClosureFnPtrImpl_3f7db6a8a3()),
         8L,
         "org/rustlang/std/thread/local/PointerCodec_std_thread_local_LocalKey_of_core_cell_Cell_of_core_option_Option_of_thread_local_thread_id_Thread_8bytes_767e188c76",
         8L
      );
      Closure_63ce051f2942be80 var7 = new Closure_63ce051f2942be80();
      Mono_ac9.try_with$ac99d2e7646ca5f2(var6, var7);
      Pointer var55 = THREAD_ID_MANAGER$Static.THREAD_ID_MANAGER;
      Result_22e160a123 var56 = Mono_62c.lock$62c4ac45e49a5d29(var55);
      Result_22e160a123 var57 = var56;
      var6 = _constant_shared_164ff77180631e7b_26();
      MutexGuard_thread_local_thread_id_ThreadIdManager var46 = Mono_1cd.unwrap$1cd24c667936c569(var57, var6);
      Pointer var58 = var41;
      Pointer var59 = var58;
      MutexGuard_thread_local_thread_id_ThreadIdManager var47 = var46;
      var59.set(var47);
      var6 = var41;

      label131: {
         label135: {
            try {
               var6 = Mono_8f3.deref_mut$8f37c5551df36218(var6);
            } catch (Throwable var33) {
               break label135;
            }

            var0 = var0;
            var0 = var0.projectStructField(
               "thread_local/thread_id/ThreadGuard", "id", 0L, 8L, "org/rustlang/core/cell/PointerCodec_core_cell_Cell_of_usize_8bytes_9b1390268c"
            );

            long var8;
            try {
               var8 = Mono_3f9.get$3f9deba4689970a5(var0);
            } finally {
               break label135;
            }

            try {
               var6 = var6;
            } finally {
               break label135;
            }

            label120:
            try {
               free$d24d8729bf389442(var6, var8);
               break label131;
            } finally {
               break label120;
            }
         }

         Pointer var42 = var41;
         Pointer var43 = var42;
         String var11 = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager";
         MutexGuard_thread_local_thread_id_ThreadIdManager var63 = (MutexGuard_thread_local_thread_id_ThreadIdManager)var43.getObjectAs(var11);
         var63 = var63;
         var5 = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager";
         String var10 = "drop";
         String var60 = "(Lorg/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager;)V";
         String var51 = "_rust_drop_fields";
         var63 = var63;
         Pointer.dropAdtWithCleanup(var63, var5, var10, var60, var51);
         throw var33;
      }

      var6 = var41;
      var6 = var6;
      String var37 = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager";
      MutexGuard_thread_local_thread_id_ThreadIdManager var38 = (MutexGuard_thread_local_thread_id_ThreadIdManager)var6.getObjectAs(var37);
      var38 = var38;
      String var54 = "org/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager";
      String var61 = "drop";
      String var62 = "(Lorg/rustlang/std/sync/poison/mutex/MutexGuard_thread_local_thread_id_ThreadIdManager;)V";
      String var66 = "_rust_drop_fields";
      var38 = var38;
      Pointer.dropAdtWithCleanup(var38, var54, var61, var62, var66);
   }

   public static void drop$a66a2d97788e8f25(Pointer var0) {
      drop$a66a2d97788e8f25$relative(var0, 0L, 0L);
   }

   public static Thread get() {
      Pointer var0 = Pointer.constantCell(
         "threadlocal_jvm_probe::constant::64a9cbaae537b5d2",
         new LocalKey_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread(new ClosureFnPtrImpl_3f7db6a8a3()),
         8L,
         "org/rustlang/std/thread/local/PointerCodec_std_thread_local_LocalKey_of_core_cell_Cell_of_core_option_Option_of_thread_local_thread_id_Thread_8bytes_767e188c76",
         8L
      );
      Closure_483d68dab6e326be var1 = new Closure_483d68dab6e326be();
      return Mono_f79.with$f7970ef2626d49b3(var0, var1);
   }
}
