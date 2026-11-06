package thread_local.mono;

import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.mono.Mono_527;
import org.rustlang.core.mono.Mono_5d8;
import org.rustlang.core.mono.Mono_a0e;
import org.rustlang.core.mono.Mono_d7d;
import org.rustlang.core.option.Option_Refi32;
import org.rustlang.core.option.Option_Refi32.None;
import org.rustlang.core.option.Option_Refi32.Some;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.core.sync._rj_c_61746f6d6963;
import org.rustlang.core.sync.atomic.Ordering;
import org.rustlang.core.sync.atomic.Ordering.Acquire;
import org.rustlang.core.sync.atomic.Ordering.Relaxed;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.SliceView;
import org.rustlang.runtime.Utf8View;
import thread_local.thread_id.Thread;

public class Mono_dee {
   // $VF: synthetic method
   private static Location _constant_factory_ac0a89cb49853937_0() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         217,
         22,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_34050324b413337e_1() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::cd387f5f4f5d5632",
         _constant_factory_ac0a89cb49853937_0(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_34050324b413337e_2() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_dee#34050324b413337e", "_constant_factory_34050324b413337e_1");
   }

   public static Option_Refi32 get_inner$deee656b5ea6e8b5$relative(Pointer var0, long var1, long var3, Thread var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var0 = var0.projectStructField(
         "thread_local/ThreadLocal_i32",
         "buckets",
         0L,
         504L,
         "org/rustlang/core/PointerCodec_Array63_of_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_7bcf98f08f"
      );
      String var6 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6";
      Pointer var72 = Pointer.retype(var0, 8L, var6);
      Pointer var73 = var72;
      SliceView var74 = new SliceView(var73, 0, 63L);
      SliceView var75 = var74;
      int var7 = var75.length;
      SliceView var19 = var75;
      SliceView var20 = (SliceView)var19.array;
      SliceView var76 = var75;
      int var8 = var76.offset;
      var20 = new SliceView(var20, var8, var7);
      var20 = var20;
      long var9 = var5.bucket;
      Pointer var77 = _constant_shared_34050324b413337e_2();
      Pointer var78 = Mono_a0e.get_unchecked$a0ef3c9948713653(var20, var9, var77);
      Acquire var23 = new Acquire();
      Ordering var24 = var23;
      Pointer var79 = var78;
      Pointer var80 = Mono_527.load$52790acf7ab5121f(var79, var24);
      Pointer var25 = var80;
      boolean var86 = Pointer.is_null(var25);
      Option_Refi32 var12;
      if (var86) {
         None var40 = new None();
         Option_Refi32 var41 = var40;
         Option_Refi32 var42 = var41;
         var12 = var42;
      } else {
         var5 = var5;
         var9 = var5.index;
         Pointer var81 = var80;
         Pointer var82 = Pointer.add(var81, var9);
         Pointer var44 = var82;
         Pointer var45 = var44;
         Pointer var46 = var45.retype(0L, null);
         var9 = Pointer.addr(var46);
         var9 &= 3L;
         var86 = Long.compareUnsigned(var9, 0L) == 0;
         var86 = var86;
         if (!var86) {
            String var70 = "MisalignedPointerDereference (required: const <thread_local::Entry<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _32)";
            RuntimeException var71 = new RuntimeException(var70);
            throw var71;
         }

         Pointer var47 = var82;
         Pointer var48 = var47;
         Pointer var49 = var48.retype(0L, null);
         var9 = Pointer.addr(var49);
         var86 = Long.compareUnsigned(var9, 0L) == 0;
         var86 &= true;
         var86 ^= true;
         var86 = var86;
         if (!var86) {
            String var68 = "NullReferenceConstructed";
            RuntimeException var69 = new RuntimeException(var68);
            throw var69;
         }

         Pointer entryx = var82;
         Pointer var50 = entryx;
         String var26 = "thread_local/Entry_i32";
         String var11 = "present";
         String var122 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1";
         Pointer var123 = var50.projectStructField(var26, var11, 4L, 1L, var122);
         Relaxed var116 = new Relaxed();
         Ordering var117 = var116;
         var86 = _rj_c_61746f6d6963.load$08fdb5e1d00f4180(var123, var117);
         if (var86) {
            Pointer var84 = entryx;
            Pointer var85 = var84;
            var11 = "thread_local/Entry_i32";
            String var27 = "value";
            String var51 = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014";
            Pointer var52 = var85.projectStructField(var11, var27, 0L, 4L, var51);
            Pointer var53 = Mono_5d8.get$5d807bea8679399c(var52);
            Pointer var28 = var53;
            Pointer var29 = var28;
            Pointer var30 = var29.retype(0L, null);
            var9 = Pointer.addr(var30);
            var9 &= 3L;
            var86 = Long.compareUnsigned(var9, 0L) == 0;
            var86 = var86;
            if (!var86) {
               String var66 = "MisalignedPointerDereference (required: const <std::mem::MaybeUninit<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _27)";
               RuntimeException var67 = new RuntimeException(var66);
               throw var67;
            }

            Pointer var31 = var53;
            Pointer var32 = var31;
            Pointer var33 = var32.retype(0L, null);
            var9 = Pointer.addr(var33);
            var86 = Long.compareUnsigned(var9, 0L) == 0;
            var86 &= true;
            var86 ^= true;
            var86 = var86;
            if (!var86) {
               String var64 = "NullReferenceConstructed";
               RuntimeException var65 = new RuntimeException(var64);
               throw var65;
            }

            Pointer var54 = var53;
            Pointer var55 = Mono_d7d.as_ptr$d7d94733bfac9df3(var54);
            Pointer var34 = var55;
            Pointer var35 = var34;
            Pointer var36 = var35.retype(0L, null);
            var9 = Pointer.addr(var36);
            var9 &= 3L;
            var86 = Long.compareUnsigned(var9, 0L) == 0;
            var86 = var86;
            if (!var86) {
               String var62 = "MisalignedPointerDereference (required: const <T as std::mem::SizedTypeProperties>::ALIGN, found: copy _22)";
               RuntimeException var63 = new RuntimeException(var62);
               throw var63;
            }

            Pointer var37 = var55;
            Pointer var38 = var37;
            Pointer var39 = var38.retype(0L, null);
            var9 = Pointer.addr(var39);
            var86 = Long.compareUnsigned(var9, 0L) == 0;
            var86 &= true;
            var86 ^= true;
            var86 = var86;
            if (!var86) {
               String var60 = "NullReferenceConstructed";
               RuntimeException var61 = new RuntimeException(var60);
               throw var61;
            }

            Pointer var56 = var55;
            Some var57 = new Some(var56);
            Option_Refi32 var58 = var57;
            Option_Refi32 var59 = var58;
            var12 = var59;
         } else {
            None var119 = new None();
            Option_Refi32 var120 = var119;
            Option_Refi32 var121 = var120;
            var12 = var121;
         }
      }

      return var12;
   }

   public static Option_Refi32 get_inner$deee656b5ea6e8b5(Pointer var0, Thread var1) {
      return get_inner$deee656b5ea6e8b5$relative(var0, 0L, 0L, var1);
   }
}
