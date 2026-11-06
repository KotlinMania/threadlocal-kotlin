package thread_local.mono;

import org.rustlang.core.Tuple_u64_bool;
import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.mono.Mono_3c4;
import org.rustlang.core.mono.Mono_591;
import org.rustlang.core.option.Option_MutRefthread_local_Entry_i32;
import org.rustlang.core.option.Option_MutRefthread_local_Entry_i32.None;
import org.rustlang.core.option.Option_MutRefthread_local_Entry_i32.Some;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.panicking.panic_const;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.core.sync._rj_c_61746f6d6963;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.SliceView;
import org.rustlang.runtime.Utf8View;
import thread_local.RawIter;
import thread_local.thread_local;

public class Mono_7c6 {
   // $VF: synthetic method
   private static Location _constant_factory_e3750fd358db464b_0() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         409,
         25,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_3959e57c080ec5b1_1() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::f665d320d60e99c6",
         _constant_factory_e3750fd358db464b_0(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_3959e57c080ec5b1_2() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_7c6#3959e57c080ec5b1", "_constant_factory_3959e57c080ec5b1_1");
   }

   // $VF: synthetic method
   private static Location _constant_factory_79404a70821bc639_3() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         407,
         21,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_bbdba35e9d058b62_4() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::70b6dbd7a81830cc",
         _constant_factory_79404a70821bc639_3(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_bbdba35e9d058b62_5() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_7c6#bbdba35e9d058b62", "_constant_factory_bbdba35e9d058b62_4");
   }

   // $VF: synthetic method
   private static Location _constant_factory_407850fb09f64b75_6() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         401,
         35,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_75920c67f44ebf21_7() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::eedd98a83aa0b258",
         _constant_factory_407850fb09f64b75_6(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_75920c67f44ebf21_8() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_7c6#75920c67f44ebf21", "_constant_factory_75920c67f44ebf21_7");
   }

   public static Option_MutRefthread_local_Entry_i32 next_mut$7c6fe8fa3b86e509$relative(Pointer var0, long var1, long var3, Pointer var5, long var6, long var8) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var5 = Pointer.materializeRelative(var5, var6, var8);
      Pointer var10 = var5.projectStructField(
         "thread_local/ThreadLocal_i32", "values", 504L, 8L, "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_usize_8bytes_e040fd2cd8"
      );
      var10 = _rj_c_61746f6d6963.get_mut$65ebb7cb44b2afbc(var10);
      var10 = var10;
      long var11 = var10.getI64();
      var11 = var11;
      var11 = var11;
      var10 = var0;
      var10 = var10;
      String var13 = "thread_local/RawIter";
      RawIter var81 = (RawIter)var10.getObjectAs(var13);
      var81 = var81;
      long var14 = var81.yielded;
      int var16 = Long.compareUnsigned(var11, var14) == 0;
      if (var16) {
         None var29 = new None();
         Option_MutRefthread_local_Entry_i32 var30 = var29;
         Option_MutRefthread_local_Entry_i32 var31 = var30;
         Option_MutRefthread_local_Entry_i32 var161 = var31;
         return var161;
      }

      while (true) {
         Pointer var83 = var5;
         Pointer var84 = var83.projectStructField(
            "thread_local/ThreadLocal_i32",
            "buckets",
            0L,
            504L,
            "org/rustlang/core/PointerCodec_Array63_of_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_7bcf98f08f"
         );
         String var36 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6";
         var10 = Pointer.retype(var84, 8L, var36);
         var10 = var10;
         SliceView var39 = new SliceView(var10, 0, 63L);
         SliceView var40 = var39;
         var16 = var40.length;
         SliceView var85 = var40;
         RawIter var86 = (RawIter)var85.array;
         SliceView var41 = var40;
         int var17 = var41.offset;
         var86 = new SliceView(var86, var17, var16);
         var86 = var86;
         var10 = var0;
         var10 = var10;
         String var18 = "thread_local/RawIter";
         RawIter var127 = (RawIter)var10.getObjectAs(var18);
         var127 = var127;
         var14 = var127.bucket;
         Pointer var129 = _constant_shared_75920c67f44ebf21_8();
         Pointer var130 = Mono_591.get_unchecked_mut$5913d6da93d1d047(var86, var14, var129);
         Pointer var131 = var130;
         Pointer var132 = Mono_3c4.get_mut$3c4274efb5a8a428(var131);
         Pointer var133 = var132;
         Pointer var134 = (Pointer)var133.getObject();
         Pointer var135 = var134;
         boolean var114 = Pointer.is_null(var135);
         if (!var114) {
            while (true) {
               Pointer var89 = var0;
               Pointer var90 = var89;
               String var44 = "thread_local/RawIter";
               RawIter var45 = (RawIter)var90.getObjectAs(var44);
               var45 = var45;
               var14 = var45.index;
               Pointer var47 = var0;
               Pointer var48 = var47;
               String var91 = "thread_local/RawIter";
               var86 = (RawIter)var48.getObjectAs(var91);
               var86 = var86;
               var11 = var86.bucket_size;
               var114 = Long.compareUnsigned(var14, var11) < 0;
               if (!var114) {
                  break;
               }

               Pointer var94 = var0;
               Pointer var95 = var94;
               String var49 = "thread_local/RawIter";
               var45 = (RawIter)var95.getObjectAs(var49);
               var45 = var45;
               var11 = var45.index;
               Pointer var52 = var135;
               Pointer var53 = Pointer.add(var52, var11);
               Pointer var96 = var53;
               Pointer var97 = var96;
               Pointer var98 = var97.retype(0L, null);
               var11 = Pointer.addr(var98);
               var11 &= 3L;
               var114 = Long.compareUnsigned(var11, 0L) == 0;
               var114 = var114;
               if (!var114) {
                  String var67 = "MisalignedPointerDereference (required: const <thread_local::Entry<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _28)";
                  RuntimeException var68 = new RuntimeException(var67);
                  throw var68;
               }

               Pointer var99 = var53;
               Pointer var100 = var99;
               Pointer var101 = var100.retype(0L, null);
               var11 = Pointer.addr(var101);
               var114 = Long.compareUnsigned(var11, 0L) == 0;
               var114 &= true;
               var114 ^= true;
               var114 = var114;
               if (!var114) {
                  String var65 = "NullReferenceConstructed";
                  RuntimeException var66 = new RuntimeException(var65);
                  throw var66;
               }

               Pointer entryx = var53;
               Pointer var102 = var0;
               Pointer var103 = var102;
               String var19 = "thread_local/RawIter";
               RawIter var144 = (RawIter)var103.getObjectAs(var19);
               var144 = var144;
               var11 = var144.index;
               Tuple_u64_bool var146 = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var11, 1L);
               var114 = var146.field1;
               var114 = !var114;
               if (!var114) {
                  Pointer var62 = _constant_shared_bbdba35e9d058b62_5();
                  panic_const.panic_const_add_overflow(var62);
                  String var63 = "Diverging Rust panic call returned unexpectedly";
                  AssertionError var64 = new AssertionError(var63);
                  throw var64;
               }

               Tuple_u64_bool var147 = var146;
               var11 = var147.field0;
               Pointer var148 = var0;
               Pointer var149 = var148;
               String var104 = "thread_local/RawIter";
               var86 = (RawIter)var149.getObjectAs(var104);
               var86 = var86;
               var86.index = var11;
               Pointer var107 = var0;
               Pointer var108 = var107;
               var108.commitMemoryView();
               Pointer var109 = entryx;
               Pointer var110 = var109;
               String var150 = "thread_local/Entry_i32";
               String var20 = "present";
               String var21 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1";
               Pointer var151 = var110.projectStructField(var150, var20, 4L, 1L, var21);
               Pointer var152 = _rj_c_61746f6d6963.get_mut$1fae68cc10e00c77(var151);
               Pointer var153 = var152;
               var114 = var153.getBoolean();
               if (var114) {
                  Pointer var136 = var0;
                  Pointer var137 = var136;
                  var21 = "thread_local/RawIter";
                  RawIter var155 = (RawIter)var137.getObjectAs(var21);
                  var155 = var155;
                  var11 = var155.yielded;
                  Tuple_u64_bool var157 = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var11, 1L);
                  var114 = var157.field1;
                  var114 = !var114;
                  if (!var114) {
                     Pointer var59 = _constant_shared_3959e57c080ec5b1_2();
                     panic_const.panic_const_add_overflow(var59);
                     String var60 = "Diverging Rust panic call returned unexpectedly";
                     AssertionError var61 = new AssertionError(var60);
                     throw var61;
                  }

                  Tuple_u64_bool var158 = var157;
                  var11 = var158.field0;
                  Pointer var159 = var0;
                  Pointer var160 = var159;
                  String var138 = "thread_local/RawIter";
                  var127 = (RawIter)var160.getObjectAs(var138);
                  var127 = var127;
                  var127.yielded = var11;
                  Pointer var141 = var0;
                  Pointer var142 = var141;
                  var142.commitMemoryView();
                  Pointer var55 = entryx;
                  Some var56 = new Some(var55);
                  Option_MutRefthread_local_Entry_i32 var57 = var56;
                  Option_MutRefthread_local_Entry_i32 var58 = var57;
                  Option_MutRefthread_local_Entry_i32 var143 = var58;
                  return var143;
               }
            }
         }

         var10 = var0;
         thread_local.next_bucket$15cee23e2554cd31(var10);
      }
   }

   public static Option_MutRefthread_local_Entry_i32 next_mut$7c6fe8fa3b86e509(Pointer var0, Pointer var1) {
      return next_mut$7c6fe8fa3b86e509$relative(var0, 0L, 0L, var1, 0L, 0L);
   }
}
