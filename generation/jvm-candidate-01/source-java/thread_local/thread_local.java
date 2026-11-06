package thread_local;

import org.rustlang.core.Tuple_u64_bool;
import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.panicking.panic_const;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.Utf8View;

public class thread_local {
   // $VF: synthetic method
   private static Location _constant_factory_bf54bb0597387c9f_0() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         421,
         9,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_2880a8e2d5b92bb2_1() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::b1e92860caf09e7a",
         _constant_factory_bf54bb0597387c9f_0(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_2880a8e2d5b92bb2_2() {
      return (Pointer)Pointer.sharedConstant("thread_local/thread_local#2880a8e2d5b92bb2", "_constant_factory_2880a8e2d5b92bb2_1");
   }

   // $VF: synthetic method
   private static Location _constant_factory_de9f64b196ed4df2_3() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         422,
         9,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_3e23d53445ce960d_4() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::eacaafb81a8bd497",
         _constant_factory_de9f64b196ed4df2_3(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_3e23d53445ce960d_5() {
      return (Pointer)Pointer.sharedConstant("thread_local/thread_local#3e23d53445ce960d", "_constant_factory_3e23d53445ce960d_4");
   }

   public static void next_bucket$15cee23e2554cd31$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Pointer var5 = var0;
      var5 = var5;
      String var6 = "thread_local/RawIter";
      RawIter var32 = (RawIter)var5.getObjectAs(var6);
      var32 = var32;
      long var7 = var32.bucket_size;
      var7 <<= 1 & 63;
      Pointer var34 = var0;
      Pointer var35 = var34;
      String var18 = "thread_local/RawIter";
      RawIter var19 = (RawIter)var35.getObjectAs(var18);
      var19 = var19;
      var19.bucket_size = var7;
      Pointer var21 = var0;
      Pointer var22 = var21;
      var22.commitMemoryView();
      Pointer var23 = var0;
      Pointer var24 = var23;
      String var36 = "thread_local/RawIter";
      var32 = (RawIter)var24.getObjectAs(var36);
      var32 = var32;
      var7 = var32.bucket;
      Tuple_u64_bool var39 = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var7, 1L);
      boolean var9 = var39.field1;
      var9 = !var9;
      if (!var9) {
         var0 = _constant_shared_3e23d53445ce960d_5();
         panic_const.panic_const_add_overflow(var0);
         String var15 = "Diverging Rust panic call returned unexpectedly";
         AssertionError var16 = new AssertionError(var15);
         throw var16;
      }

      Tuple_u64_bool var40 = var39;
      var7 = var40.field0;
      Pointer var41 = var0;
      Pointer var42 = var41;
      String var25 = "thread_local/RawIter";
      var19 = (RawIter)var42.getObjectAs(var25);
      var19 = var19;
      var19.bucket = var7;
      Pointer var28 = var0;
      Pointer var29 = var28;
      var29.commitMemoryView();
      Pointer var30 = var0;
      Pointer var31 = var30;
      String var43 = "thread_local/RawIter";
      var32 = (RawIter)var31.getObjectAs(var43);
      var32 = var32;
      var32.index = 0L;
      var0 = var0;
      var0 = var0;
      var0.commitMemoryView();
   }

   public static void next_bucket$15cee23e2554cd31(Pointer var0) {
      next_bucket$15cee23e2554cd31$relative(var0, 0L, 0L);
   }

   public static RawIter new$76da5e3022d0afa1() {
      return new RawIter(0L, 0L, 1L, 0L);
   }
}
