package thread_local.mono;

import org.rustlang.core.Tuple_u64_PtrPtrthread_local_Entry_i32;
import org.rustlang.core.Tuple_u64_bool;
import org.rustlang.core.convert._rj_c_6e756d;
import org.rustlang.core.iter.adapters.enumerate.Enumerate_core_slice_iter_IterMut_MutPtrthread_local_Entry_i32;
import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.mono.Mono_01e;
import org.rustlang.core.mono.Mono_165;
import org.rustlang.core.mono.Mono_58d;
import org.rustlang.core.mono.Mono_aec;
import org.rustlang.core.mono.Mono_caa;
import org.rustlang.core.ops.range.RangeTo_usize;
import org.rustlang.core.option.Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32;
import org.rustlang.core.option.Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32.Some;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.panicking.panic_const;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.core.slice.iter.IterMut_MutPtrthread_local_Entry_i32;
import org.rustlang.core.sync._rj_c_61746f6d6963;
import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32;
import org.rustlang.core.sync.atomic.Atomic_usize;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.SliceView;
import org.rustlang.runtime.Utf8View;
import thread_local.ExactTransmute_MutPtrthread_local_Entry_i32Array63_to_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32Array63_f352687edd;
import thread_local.ThreadLocal_i32;

public class Mono_de1 {
   // $VF: synthetic method
   private static Location _constant_factory_aa3036c0fcc5b416_0() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         172,
         44,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_12335daa73f81b52_1() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::335d4f624f3929db",
         _constant_factory_aa3036c0fcc5b416_0(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_12335daa73f81b52_2() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_de1#12335daa73f81b52", "_constant_factory_12335daa73f81b52_1");
   }

   // $VF: synthetic method
   private static Location _constant_factory_ffc17c7249975ef5_3() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         168,
         33,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_0a4b83d322923f9a_4() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::6e095647fccabdd8",
         _constant_factory_ffc17c7249975ef5_3(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_0a4b83d322923f9a_5() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_de1#0a4b83d322923f9a", "_constant_factory_0a4b83d322923f9a_4");
   }

   // $VF: synthetic method
   private static Location _constant_factory_a935dbc83eac10fe_6() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         171,
         35,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_30f39a99b59e98d9_7() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::2e199264f0ae2d63",
         _constant_factory_a935dbc83eac10fe_6(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_30f39a99b59e98d9_8() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_de1#30f39a99b59e98d9", "_constant_factory_30f39a99b59e98d9_7");
   }

   public static ThreadLocal_i32 with_capacity$de1b5fda7a6c5347(long var0) {
      String var2 = "org/rustlang/core/PointerCodec_Array63_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_456396c474";
      Pointer var24 = Pointer.cellAligned(null, 504, var2, 8);
      String var3 = "org/rustlang/core/iter/adapters/enumerate/PointerCodec_core_iter_adapters_enumerate_Enumerate_of_core_slice_iter_IterMut_of_MutPtr_to_thread_local_Entry_of_i32_24bytes_c92b827171";
      Pointer var25 = Pointer.cellAligned(null, 24, var3, 8);
      long var4 = _rj_c_6e756d.from$6d107b138267e945((byte)64);
      int var6 = org.rustlang.core._rj_c_6e756d.leading_zeros$bdfebbe2fd712252(var0);
      var0 = var6 & 4294967295L;
      Tuple_u64_bool var7 = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var4, var0);
      int var34 = var7.field1;
      var34 = !var34;
      if (!var34) {
         Pointer var31 = _constant_shared_0a4b83d322923f9a_5();
         panic_const.panic_const_sub_overflow(var31);
         var3 = "Diverging Rust panic call returned unexpectedly";
         AssertionError var33 = new AssertionError(var3);
         throw var33;
      }

      var7 = var7;
      var0 = var7.field0;
      Pointer var40 = Pointer.nullPointer(8L);
      Pointer[] var8 = new Pointer[63];
      Pointer var41 = var40;
      Pointer[] var9 = var8;
      Pointer var42 = var41;
      Pointer.fillArray(var9, var42, true);
      Pointer var43 = var24;
      Pointer var44 = var43;
      var8 = var8;
      var44.set(var8);
      Pointer var59 = var24;
      Pointer var60 = var59;
      Pointer[] var61 = (Pointer[])var60.getObject();
      var61 = (Pointer[])Pointer.arrayCarrier(var61, "[Lorg/rustlang/runtime/Pointer;");
      var34 = var61.length;
      var61 = var61;
      SliceView var64 = new SliceView(var61, 0, var34);
      SliceView var65 = var64;
      RangeTo_usize var45 = new RangeTo_usize(var0);
      Pointer var71 = _constant_shared_30f39a99b59e98d9_8();
      SliceView var72 = Mono_58d.index_mut$58dd8c8e094763e0(var65, var45, var71);
      SliceView var73 = var72;
      IterMut_MutPtrthread_local_Entry_i32 var74 = Mono_01e.iter_mut$01eebb07b7f6082f(var73);
      IterMut_MutPtrthread_local_Entry_i32 var75 = var74;
      Enumerate_core_slice_iter_IterMut_MutPtrthread_local_Entry_i32 var76 = Mono_aec.enumerate$aec1919660a94276(var75);
      Enumerate_core_slice_iter_IterMut_MutPtrthread_local_Entry_i32 var77 = var76;
      Enumerate_core_slice_iter_IterMut_MutPtrthread_local_Entry_i32 var78 = Mono_165.into_iter$16543f0d70d8a803(var77);
      Pointer var46 = var25;
      Pointer var47 = var46;
      Enumerate_core_slice_iter_IterMut_MutPtrthread_local_Entry_i32 var79 = var78;
      Enumerate_core_slice_iter_IterMut_MutPtrthread_local_Entry_i32 var80 = var79;
      var47.set(var80);

      while (true) {
         Pointer var81 = var25;
         Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32 var82 = Mono_caa.next$caaaf5eb47215aae(var81);
         Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32 var48 = var82;
         var0 = Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32._unionDiscriminant(var48);
         if (var0 == 0L) {
            Pointer var49 = var24;
            Pointer var50 = var49;
            Pointer[] var51 = (Pointer[])var50.getObject();
            var51 = (Pointer[])Pointer.arrayCarrier(var51, "[Lorg/rustlang/runtime/Pointer;");
            var51 = var51;
            var51 = Pointer.copyManagedValue(var51);
            var51 = (Pointer[])Pointer.arrayCarrier(var51, "[Lorg/rustlang/runtime/Pointer;");
            Atomic_MutPtrthread_local_Entry_i32[] var56 = ExactTransmute_MutPtrthread_local_Entry_i32Array63_to_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32Array63_f352687edd.transmute(
               var51
            );
            Atomic_usize var69 = _rj_c_61746f6d6963.new$b08dfdcb259a35a0(0L);
            Atomic_MutPtrthread_local_Entry_i32[] var57 = var56;
            Atomic_usize var70 = var69;
            return new ThreadLocal_i32(var57, var70);
         }

         if (var0 != 1L) {
            var3 = "Unreachable code reached";
            RuntimeException var30 = new RuntimeException(var3);
            throw var30;
         }

         Option_Tuple_usize_MutRefMutPtrthread_local_Entry_i32 var83 = var82;
         Some var84 = (Some)var83;
         Tuple_u64_PtrPtrthread_local_Entry_i32 var66 = var84.value;
         var0 = var66.field0;
         var var85 = var84;
         Some var86 = var85;
         Tuple_u64_PtrPtrthread_local_Entry_i32 var87 = var86.value;
         Pointer var88 = Pointer.materializeRelative(var87.field1, var87.field1$rcj$elementOffset, var87.field1$rcj$byteOffset);
         boolean var37 = Long.compareUnsigned(var0, 64L) < 0;
         var37 = var37;
         if (!var37) {
            Pointer var26 = _constant_shared_12335daa73f81b52_2();
            panic_const.panic_const_shl_overflow(var26);
            var3 = "Diverging Rust panic call returned unexpectedly";
            AssertionError var28 = new AssertionError(var3);
            throw var28;
         }

         var0 = 1L << ((int)var0 & 63);
         Pointer var67 = Mono_ca0.allocate_bucket$ca00b263774e031f(var0);
         Pointer var89 = var88;
         Pointer var68 = var67;
         var89.set(var68);
      }
   }
}
