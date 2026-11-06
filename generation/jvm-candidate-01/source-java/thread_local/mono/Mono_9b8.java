package thread_local.mono;

import org.rustlang.core.Tuple_u64_Ptrorg_rustlang_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32;
import org.rustlang.core.iter.adapters.enumerate.Enumerate_core_slice_iter_IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32;
import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.mono.Mono_1aa;
import org.rustlang.core.mono.Mono_3c4;
import org.rustlang.core.mono.Mono_4d3;
import org.rustlang.core.mono.Mono_620;
import org.rustlang.core.mono.Mono_892;
import org.rustlang.core.option.Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32;
import org.rustlang.core.option.Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32.Some;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.panicking.panic_const;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.core.slice.iter.IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.SliceView;
import org.rustlang.runtime.Utf8View;

public class Mono_9b8 {
   // $VF: synthetic method
   private static Location _constant_factory_ba3eec8c4fd0e13b_0() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         143,
         36,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_33c589c3b0d7c0c6_1() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::09ecd3051cdc4eb6",
         _constant_factory_ba3eec8c4fd0e13b_0(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_33c589c3b0d7c0c6_2() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_9b8#33c589c3b0d7c0c6", "_constant_factory_33c589c3b0d7c0c6_1");
   }

   public static void drop$9b84d6cd92dcc863$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      String var5 = "org/rustlang/core/iter/adapters/enumerate/PointerCodec_271279573f";
      Pointer var45 = Pointer.cellAligned(null, 24, var5, 8);
      var0 = var0.projectStructField(
         "thread_local/ThreadLocal_i32",
         "buckets",
         0L,
         504L,
         "org/rustlang/core/PointerCodec_Array63_of_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_7bcf98f08f"
      );
      String var6 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6";
      Pointer var51 = Pointer.retype(var0, 8L, var6);
      Pointer var52 = var51;
      SliceView var53 = new SliceView(var52, 0, 63L);
      SliceView var54 = var53;
      int var7 = var54.length;
      SliceView var21 = var54;
      SliceView var22 = (SliceView)var21.array;
      SliceView var55 = var54;
      int var8 = var55.offset;
      var22 = new SliceView(var22, var8, var7);
      var22 = var22;
      IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 var25 = Mono_892.iter_mut$892ae537d18b4fc5(var22);
      IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 var26 = var25;
      Enumerate_core_slice_iter_IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 var27 = Mono_1aa.enumerate$1aacd7e3aa326576(var26);
      Enumerate_core_slice_iter_IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 var28 = var27;
      Enumerate_core_slice_iter_IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 var29 = Mono_620.into_iter$6203a9485d89b921(var28);
      Pointer var56 = var45;
      Pointer var57 = var56;
      Enumerate_core_slice_iter_IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 var30 = var29;
      Enumerate_core_slice_iter_IterMut_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 var31 = var30;
      var57.set(var31);

      while (true) {
         Pointer var32 = var45;
         Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 var33 = Mono_4d3.next$4d330684f6be036f(var32);
         Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 var58 = var33;
         long var9 = Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32._unionDiscriminant(var58);
         if (var9 == 0L) {
            return;
         }

         if (var9 != 1L) {
            var5 = "Unreachable code reached";
            RuntimeException var50 = new RuntimeException(var5);
            throw var50;
         }

         Option_Tuple_usize_MutRefcore_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 var34 = var33;
         Some var35 = (Some)var34;
         Tuple_u64_Ptrorg_rustlang_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 var59 = var35.value;
         var9 = var59.field0;
         var var36 = var35;
         Some var37 = var36;
         Tuple_u64_Ptrorg_rustlang_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32 var38 = var37.value;
         Pointer var39 = Pointer.materializeRelative(var38.field1, var38.field1$rcj$elementOffset, var38.field1$rcj$byteOffset);
         Pointer var40 = Mono_3c4.get_mut$3c4274efb5a8a428(var39);
         Pointer var41 = var40;
         Pointer var42 = (Pointer)var41.getObject();
         Pointer var43 = var42;
         boolean var61 = Long.compareUnsigned(var9, 64L) < 0;
         var61 = var61;
         if (!var61) {
            Pointer var46 = _constant_shared_33c589c3b0d7c0c6_2();
            panic_const.panic_const_shl_overflow(var46);
            var5 = "Diverging Rust panic call returned unexpectedly";
            AssertionError var48 = new AssertionError(var5);
            throw var48;
         }

         var9 = 1L << ((int)var9 & 63);
         Pointer var60 = var43;
         var61 = Pointer.is_null(var60);
         if (!var61) {
            Pointer var44 = var43;
            Mono_efe.deallocate_bucket$efe7474d7c64195b(var44, var9);
         }
      }
   }

   public static void drop$9b84d6cd92dcc863(Pointer var0) {
      drop$9b84d6cd92dcc863$relative(var0, 0L, 0L);
   }
}
