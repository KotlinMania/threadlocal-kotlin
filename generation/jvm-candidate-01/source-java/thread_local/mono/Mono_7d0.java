package thread_local.mono;

import org.rustlang.core.Tuple_u64_bool;
import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize;
import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.option.Option_usize;
import org.rustlang.core.option.Option_usize.Some;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.panicking.panic_const;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.Utf8View;
import thread_local.RawIter;

public class Mono_7d0 {
   // $VF: synthetic method
   private static Location _constant_factory_c84c1b29c67bb3b0_0() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         432,
         25,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_72180e74c4432f18_1() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::b095627c5122039d",
         _constant_factory_c84c1b29c67bb3b0_0(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_72180e74c4432f18_2() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_7d0#72180e74c4432f18", "_constant_factory_72180e74c4432f18_1");
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint_frozen$7d03b7d937a08307$relative(
      Pointer var0, long var1, long var3, Pointer var5, long var6, long var8
   ) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var5 = Pointer.materializeRelative(var5, var6, var8);
      var5 = var5.projectStructField(
         "thread_local/ThreadLocal_i32", "values", 504L, 8L, "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_usize_8bytes_e040fd2cd8"
      );
      var5 = var5;
      var5 = var5.retype(8L, null);
      Pointer var10 = var5;
      var10 = var10.retype(0L, null);
      long var11 = Pointer.addr(var10);
      var11 &= 7L;
      boolean var13 = Long.compareUnsigned(var11, 0L) == 0;
      var13 = var13;
      if (!var13) {
         String var42 = "MisalignedPointerDereference (required: const <usize as std::mem::SizedTypeProperties>::ALIGN, found: copy _12)";
         RuntimeException var43 = new RuntimeException(var42);
         throw var43;
      } else {
         var10 = var5;
         var10 = var10;
         var10 = var10.retype(0L, null);
         var11 = Pointer.addr(var10);
         var13 = Long.compareUnsigned(var11, 0L) == 0;
         var13 &= true;
         var13 ^= true;
         var13 = var13;
         if (!var13) {
            String var40 = "NullPointerDereference";
            RuntimeException var41 = new RuntimeException(var40);
            throw var41;
         } else {
            var5 = var5;
            var11 = var5.getI64();
            var11 = var11;
            var11 = var11;
            var0 = var0;
            var0 = var0;
            String var30 = "thread_local/RawIter";
            RawIter var31 = (RawIter)var0.getObjectAs(var30);
            var31 = var31;
            long var14 = var31.yielded;
            Tuple_u64_bool var33 = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var11, var14);
            var13 = var33.field1;
            var13 = !var13;
            if (!var13) {
               Pointer var37 = _constant_shared_72180e74c4432f18_2();
               panic_const.panic_const_sub_overflow(var37);
               String var38 = "Diverging Rust panic call returned unexpectedly";
               AssertionError var39 = new AssertionError(var38);
               throw var39;
            } else {
               Tuple_u64_bool var34 = var33;
               var14 = var34.field0;
               Some var35 = new Some(var14);
               Option_usize var36 = var35;
               return new Tuple_u64_org_rustlang_core_option_Option_usize(var14, var36);
            }
         }
      }
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint_frozen$7d03b7d937a08307(Pointer var0, Pointer var1) {
      return size_hint_frozen$7d03b7d937a08307$relative(var0, 0L, 0L, var1, 0L, 0L);
   }
}
