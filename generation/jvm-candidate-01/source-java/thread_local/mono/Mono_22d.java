package thread_local.mono;

import org.rustlang.core.Tuple_u64_bool;
import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.mono.Mono_527;
import org.rustlang.core.mono.Mono_5d8;
import org.rustlang.core.mono.Mono_a0e;
import org.rustlang.core.mono.Mono_d7d;
import org.rustlang.core.option.Option_Refi32;
import org.rustlang.core.option.Option_Refi32.None;
import org.rustlang.core.option.Option_Refi32.Some;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.panicking.panic_const;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.core.sync._rj_c_61746f6d6963;
import org.rustlang.core.sync.atomic.Ordering;
import org.rustlang.core.sync.atomic.Ordering.Acquire;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.SliceView;
import org.rustlang.runtime.Utf8View;
import thread_local.RawIter;
import thread_local.thread_local;

public class Mono_22d {
   // $VF: synthetic method
   private static Location _constant_factory_1d8191e58eb469ba_0() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         382,
         25,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_101c2e4b4d24a681_1() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::82b76cd01726951f",
         _constant_factory_1d8191e58eb469ba_0(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_101c2e4b4d24a681_2() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_22d#101c2e4b4d24a681", "_constant_factory_101c2e4b4d24a681_1");
   }

   // $VF: synthetic method
   private static Location _constant_factory_c1fafcbfe2190048_3() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         380,
         21,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_1fefc51271964ead_4() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::5c2bbc5da7b141b5",
         _constant_factory_c1fafcbfe2190048_3(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_1fefc51271964ead_5() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_22d#1fefc51271964ead", "_constant_factory_1fefc51271964ead_4");
   }

   // $VF: synthetic method
   private static Location _constant_factory_1a68058a5d2316a0_6() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         374,
         35,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_d9559ff3b01899ad_7() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::5cf49a0c4f627fcd",
         _constant_factory_1a68058a5d2316a0_6(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_d9559ff3b01899ad_8() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_22d#d9559ff3b01899ad", "_constant_factory_d9559ff3b01899ad_7");
   }

   public static Option_Refi32 next$22d8c19d887ff660$relative(Pointer var0, long var1, long var3, Pointer var5, long var6, long var8) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var5 = Pointer.materializeRelative(var5, var6, var8);

      while (true) {
         Pointer var10 = var0;
         var10 = var10;
         String var11 = "thread_local/RawIter";
         RawIter var51 = (RawIter)var10.getObjectAs(var11);
         var51 = var51;
         long var12 = var51.bucket;
         int var14 = Long.compareUnsigned(var12, 63L) < 0;
         if (!var14) {
            None var84 = new None();
            Option_Refi32 var85 = var84;
            Option_Refi32 var86 = var85;
            Option_Refi32 var202 = var86;
            return var202;
         }

         Pointer var53 = var5;
         Pointer var54 = var53.projectStructField(
            "thread_local/ThreadLocal_i32",
            "buckets",
            0L,
            504L,
            "org/rustlang/core/PointerCodec_Array63_of_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_7bcf98f08f"
         );
         String var15 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6";
         Pointer var90 = Pointer.retype(var54, 8L, var15);
         Pointer var91 = var90;
         SliceView var92 = new SliceView(var91, 0, 63L);
         SliceView var93 = var92;
         var14 = var93.length;
         SliceView var55 = var93;
         RawIter var56 = (RawIter)var55.array;
         SliceView var94 = var93;
         int var16 = var94.offset;
         var56 = new SliceView(var56, var16, var14);
         var56 = var56;
         Pointer var95 = var0;
         Pointer var96 = var95;
         String var17 = "thread_local/RawIter";
         RawIter var135 = (RawIter)var96.getObjectAs(var17);
         var135 = var135;
         var12 = var135.bucket;
         Pointer var137 = _constant_shared_d9559ff3b01899ad_8();
         Pointer var138 = Mono_a0e.get_unchecked$a0ef3c9948713653(var56, var12, var137);
         Acquire var59 = new Acquire();
         Ordering var60 = var59;
         Pointer var139 = var138;
         Pointer var140 = Mono_527.load$52790acf7ab5121f(var139, var60);
         Pointer var61 = var140;
         boolean var110 = Pointer.is_null(var61);
         if (!var110) {
            while (true) {
               Pointer var62 = var0;
               Pointer var63 = var62;
               var15 = "thread_local/RawIter";
               RawIter var98 = (RawIter)var63.getObjectAs(var15);
               var98 = var98;
               var12 = var98.index;
               Pointer var100 = var0;
               Pointer var101 = var100;
               String var64 = "thread_local/RawIter";
               var56 = (RawIter)var101.getObjectAs(var64);
               var56 = var56;
               long var18 = var56.bucket_size;
               var110 = Long.compareUnsigned(var12, var18) < 0;
               if (!var110) {
                  break;
               }

               Pointer var67 = var0;
               Pointer var68 = var67;
               String var102 = "thread_local/RawIter";
               var98 = (RawIter)var68.getObjectAs(var102);
               var98 = var98;
               var18 = var98.index;
               Pointer var105 = var140;
               Pointer var106 = Pointer.add(var105, var18);
               Pointer var69 = var106;
               Pointer var70 = var69;
               Pointer var71 = var70.retype(0L, null);
               var18 = Pointer.addr(var71);
               var18 &= 3L;
               var110 = Long.compareUnsigned(var18, 0L) == 0;
               var110 = var110;
               if (!var110) {
                  String var48 = "MisalignedPointerDereference (required: const <thread_local::Entry<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _40)";
                  RuntimeException var49 = new RuntimeException(var48);
                  throw var49;
               }

               Pointer var72 = var106;
               Pointer var73 = var72;
               Pointer var74 = var73.retype(0L, null);
               var18 = Pointer.addr(var74);
               var110 = Long.compareUnsigned(var18, 0L) == 0;
               var110 &= true;
               var110 ^= true;
               var110 = var110;
               if (!var110) {
                  String var46 = "NullReferenceConstructed";
                  RuntimeException var47 = new RuntimeException(var46);
                  throw var47;
               }

               Pointer entryx = var106;
               Pointer var75 = var0;
               Pointer var76 = var75;
               String var20 = "thread_local/RawIter";
               RawIter var163 = (RawIter)var76.getObjectAs(var20);
               var163 = var163;
               var18 = var163.index;
               Tuple_u64_bool var165 = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var18, 1L);
               var110 = var165.field1;
               var110 = !var110;
               if (!var110) {
                  var10 = _constant_shared_1fefc51271964ead_5();
                  panic_const.panic_const_add_overflow(var10);
                  String var44 = "Diverging Rust panic call returned unexpectedly";
                  AssertionError var45 = new AssertionError(var44);
                  throw var45;
               }

               Tuple_u64_bool var166 = var165;
               var18 = var166.field0;
               Pointer var167 = var0;
               Pointer var168 = var167;
               String var77 = "thread_local/RawIter";
               var56 = (RawIter)var168.getObjectAs(var77);
               var56 = var56;
               var56.index = var18;
               Pointer var80 = var0;
               Pointer var81 = var80;
               var81.commitMemoryView();
               Pointer var82 = entryx;
               Pointer var83 = var82;
               String var169 = "thread_local/Entry_i32";
               String var21 = "present";
               String var22 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1";
               Pointer var192 = var83.projectStructField(var169, var21, 4L, 1L, var22);
               Acquire var170 = new Acquire();
               Ordering var171 = var170;
               var110 = _rj_c_61746f6d6963.load$08fdb5e1d00f4180(var192, var171);
               if (var110) {
                  Pointer var141 = var0;
                  Pointer var142 = var141;
                  var21 = "thread_local/RawIter";
                  RawIter var173 = (RawIter)var142.getObjectAs(var21);
                  var173 = var173;
                  var18 = var173.yielded;
                  Tuple_u64_bool var175 = RustcCodegenJVMIntrinsics._oomir_checked_add_u64_org_rustlang_core_Tuple_u64_bool(var18, 1L);
                  var110 = var175.field1;
                  var110 = !var110;
                  if (!var110) {
                     var10 = _constant_shared_101c2e4b4d24a681_2();
                     panic_const.panic_const_add_overflow(var10);
                     String var41 = "Diverging Rust panic call returned unexpectedly";
                     AssertionError var42 = new AssertionError(var41);
                     throw var42;
                  }

                  Tuple_u64_bool var176 = var175;
                  var18 = var176.field0;
                  Pointer var177 = var0;
                  Pointer var178 = var177;
                  String var143 = "thread_local/RawIter";
                  var135 = (RawIter)var178.getObjectAs(var143);
                  var135 = var135;
                  var135.yielded = var18;
                  Pointer var146 = var0;
                  Pointer var147 = var146;
                  var147.commitMemoryView();
                  Pointer var108 = entryx;
                  Pointer var109 = var108;
                  String var148 = "thread_local/Entry_i32";
                  String var179 = "value";
                  var22 = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014";
                  Pointer var194 = var109.projectStructField(var148, var179, 0L, 4L, var22);
                  Pointer var195 = Mono_5d8.get$5d807bea8679399c(var194);
                  Pointer var180 = var195;
                  Pointer var181 = var180;
                  Pointer var182 = var181.retype(0L, null);
                  var18 = Pointer.addr(var182);
                  var18 &= 3L;
                  var110 = Long.compareUnsigned(var18, 0L) == 0;
                  var110 = var110;
                  if (!var110) {
                     String var38 = "MisalignedPointerDereference (required: const <std::mem::MaybeUninit<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _35)";
                     RuntimeException var39 = new RuntimeException(var38);
                     throw var39;
                  }

                  Pointer var183 = var195;
                  Pointer var184 = var183;
                  Pointer var185 = var184.retype(0L, null);
                  var18 = Pointer.addr(var185);
                  var110 = Long.compareUnsigned(var18, 0L) == 0;
                  var110 &= true;
                  var110 ^= true;
                  var110 = var110;
                  if (!var110) {
                     String var36 = "NullReferenceConstructed";
                     RuntimeException var37 = new RuntimeException(var36);
                     throw var37;
                  }

                  Pointer var196 = var195;
                  Pointer var197 = Mono_d7d.as_ptr$d7d94733bfac9df3(var196);
                  Pointer var186 = var197;
                  Pointer var187 = var186;
                  Pointer var188 = var187.retype(0L, null);
                  var18 = Pointer.addr(var188);
                  var18 &= 3L;
                  var110 = Long.compareUnsigned(var18, 0L) == 0;
                  var110 = var110;
                  if (!var110) {
                     String var34 = "MisalignedPointerDereference (required: const <T as std::mem::SizedTypeProperties>::ALIGN, found: copy _30)";
                     RuntimeException var35 = new RuntimeException(var34);
                     throw var35;
                  }

                  Pointer var189 = var197;
                  Pointer var190 = var189;
                  Pointer var191 = var190.retype(0L, null);
                  var18 = Pointer.addr(var191);
                  var110 = Long.compareUnsigned(var18, 0L) == 0;
                  var110 &= true;
                  var110 ^= true;
                  var110 = var110;
                  if (!var110) {
                     String var32 = "NullReferenceConstructed";
                     RuntimeException var33 = new RuntimeException(var32);
                     throw var33;
                  }

                  Pointer var198 = var197;
                  Some var199 = new Some(var198);
                  Option_Refi32 var200 = var199;
                  Option_Refi32 var201 = var200;
                  Option_Refi32 var31 = var201;
                  return var31;
               }
            }
         }

         var10 = var0;
         thread_local.next_bucket$15cee23e2554cd31(var10);
      }
   }

   public static Option_Refi32 next$22d8c19d887ff660(Pointer var0, Pointer var1) {
      return next$22d8c19d887ff660$relative(var0, 0L, 0L, var1, 0L, 0L);
   }
}
