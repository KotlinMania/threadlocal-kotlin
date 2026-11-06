package thread_local.mono;

import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.mem.maybe_uninit.MaybeUninit_i32;
import org.rustlang.core.mono.Mono_527;
import org.rustlang.core.mono.Mono_5d8;
import org.rustlang.core.mono.Mono_a0e;
import org.rustlang.core.mono.Mono_d7d;
import org.rustlang.core.mono.Mono_dd5;
import org.rustlang.core.mono.Mono_e09;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.core.result.Result_MutPtrthread_local_Entry_i32_MutPtrthread_local_Entry_i32;
import org.rustlang.core.result.Result_MutPtrthread_local_Entry_i32_MutPtrthread_local_Entry_i32.Err;
import org.rustlang.core.sync._rj_c_61746f6d6963;
import org.rustlang.core.sync.atomic.Ordering;
import org.rustlang.core.sync.atomic.Ordering.AcqRel;
import org.rustlang.core.sync.atomic.Ordering.Acquire;
import org.rustlang.core.sync.atomic.Ordering.Release;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.SliceView;
import org.rustlang.runtime.Utf8View;
import thread_local.thread_id.Thread;

public class Mono_d8d {
   // $VF: synthetic method
   private static Location _constant_factory_eef146f5ee6ba683_0() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         233,
         42,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_9d9341fc5b0c2137_1() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::56456f8eb070717e",
         _constant_factory_eef146f5ee6ba683_0(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_9d9341fc5b0c2137_2() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_d8d#9d9341fc5b0c2137", "_constant_factory_9d9341fc5b0c2137_1");
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static Pointer insert$d8d61639eb4ad4ba$relative(Pointer var0, long var1, long var3, Thread var5, int var6) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Pointer var7 = var0.projectStructField(
         "thread_local/ThreadLocal_i32",
         "buckets",
         0L,
         504L,
         "org/rustlang/core/PointerCodec_Array63_of_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_7bcf98f08f"
      );
      String var8 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6";
      Pointer var735 = Pointer.retype(var7, 8L, var8);
      Pointer var736 = var735;
      SliceView var737 = new SliceView(var736, 0, 63L);
      SliceView var738 = var737;
      int var9 = var738.length;
      SliceView var719 = var738;
      MaybeUninit_i32 var720 = (MaybeUninit_i32)var719.array;
      SliceView var739 = var738;
      int var10 = var739.offset;
      var720 = new SliceView(var720, var10, var9);
      var720 = var720;
      long var11 = var5.bucket;
      boolean var771 = true;

      label3884: {
         try {
            var740 = _constant_shared_9d9341fc5b0c2137_2();
         } catch (Throwable var681) {
            break label3884;
         }

         var771 = true;

         try {
            var741 = Mono_a0e.get_unchecked$a0ef3c9948713653(var720, var11, var740);
         } finally {
            break label3884;
         }

         var720 = new Acquire();
         var720 = var720;
         var771 = true;

         Pointer var13;
         try {
            var13 = var741;
         } finally {
            break label3884;
         }

         var771 = true;

         try {
            var720 = var720;
         } finally {
            break label3884;
         }

         var771 = true;

         try {
            var720 = Mono_527.load$52790acf7ab5121f(var13, var720);
         } finally {
            break label3884;
         }

         var720 = var720;
         var720 = var720;
         String var785 = "thread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a";
         var13 = var720.retype(8L, var785);
         var771 = true;

         try {
            var764 = Pointer.is_null(var13);
         } finally {
            break label3884;
         }

         Thread var729 = var5;
         Pointer var16;
         Thread var17;
         Pointer var18;
         if (var764) {
            Thread var15 = var5;
            var11 = var15.bucket_size;
            var771 = true;

            try {
               var800 = Mono_ca0.allocate_bucket$ca00b263774e031f(var11);
            } finally {
               break label3884;
            }

            var771 = true;

            Pointer var14;
            try {
               var14 = Pointer.nullPointer(8L);
            } finally {
               break label3884;
            }

            AcqRel var787 = new AcqRel();
            Ordering var788 = var787;
            Ordering var19 = new Acquire();
            var19 = var19;
            var771 = true;

            try {
               var742 = var741;
            } finally {
               break label3884;
            }

            var771 = true;

            try {
               var14 = var14;
            } finally {
               break label3884;
            }

            var771 = true;

            Pointer var20;
            try {
               var20 = var800;
            } finally {
               break label3884;
            }

            var771 = true;

            try {
               var789 = var788;
            } finally {
               break label3884;
            }

            var771 = true;

            try {
               var19 = var19;
            } finally {
               break label3884;
            }

            var771 = true;

            try {
               var824 = Mono_e09.compare_exchange$e0961e9b061f68a9(var742, var14, var20, var789, var19);
            } finally {
               break label3884;
            }

            Result_MutPtrthread_local_Entry_i32_MutPtrthread_local_Entry_i32 var790 = var824;
            var11 = Result_MutPtrthread_local_Entry_i32_MutPtrthread_local_Entry_i32._unionDiscriminant(var790);
            Pointer var743;
            if (var11 != 0L) {
               if (var11 != 1L) {
                  String var684 = "Unreachable code reached";
                  RuntimeException var685 = new RuntimeException(var684);
                  throw var685;
               }

               Result_MutPtrthread_local_Entry_i32_MutPtrthread_local_Entry_i32 var825 = var824;
               Err var826 = (Err)var825;
               Pointer bucket_ptrx = Pointer.materializeRelative(var826.value, var826.value$rcj$elementOffset, var826.value$rcj$byteOffset);
               var5 = var5;
               var11 = var5.bucket_size;
               var771 = true;

               try {
                  var801 = var800;
               } finally {
                  break label3884;
               }

               var771 = true;

               try {
                  Mono_efe.deallocate_bucket$efe7474d7c64195b(var801, var11);
               } finally {
                  break label3884;
               }

               Pointer var828 = bucket_ptrx;
               Pointer var829 = var828;
               var0 = var0;
               var14 = var829;
               var743 = var0;
            } else {
               var13 = var800;
               var13 = var13;
               var20 = var0;
               var14 = var13;
               var743 = var20;
            }

            var14 = var14;
            var14 = var14;
            String var686 = "thread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a";
            var0 = var14.retype(8L, var686);
            var0 = var0;
            var16 = var0;
            var18 = var743;
            var17 = var729;
         } else {
            var13 = var13;
            var13 = var13;
            Thread var799 = var5;
            Pointer var802 = var0;
            var16 = var13;
            var18 = var802;
            var17 = var799;
         }

         var16 = var16;
         var17 = var17;
         var11 = var17.index;
         var771 = true;

         try {
            var16 = Pointer.add(var16, var11);
         } finally {
            break label3884;
         }

         Pointer var809 = var16;
         Pointer var810 = var809;
         Pointer var811 = var810.retype(0L, null);
         var11 = Pointer.addr(var811);
         var11 &= 3L;
         boolean var765 = Long.compareUnsigned(var11, 0L) == 0;
         var765 = var765;
         if (!var765) {
            String var704 = "MisalignedPointerDereference (required: const <thread_local::Entry<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _53)";
            RuntimeException var705 = new RuntimeException(var704);
            throw var705;
         }

         Pointer var812 = var16;
         Pointer var813 = var812;
         Pointer var814 = var813.retype(0L, null);
         var11 = Pointer.addr(var814);
         var765 = Long.compareUnsigned(var11, 0L) == 0;
         var765 &= true;
         var765 ^= true;
         var765 = var765;
         if (!var765) {
            String var702 = "NullReferenceConstructed";
            RuntimeException var703 = new RuntimeException(var702);
            throw var703;
         }

         var16 = var16;
         Pointer var815 = var16;
         var8 = "thread_local/Entry_i32";
         String var730 = "value";
         String var689 = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014";
         var0 = var815.projectStructField(var8, var730, 0L, 4L, var689);
         var771 = true;

         try {
            var0 = Mono_5d8.get$5d807bea8679399c(var0);
         } finally {
            break label3884;
         }

         var771 = false;

         try {
            var720 = Mono_dd5.new$dd50d1059ee8d7e4(var6);
         } finally {
            break label3884;
         }

         var771 = false;

         try {
            var745 = var0;
         } finally {
            break label3884;
         }

         Pointer var746 = var745;
         var771 = false;

         try {
            var720 = var720;
         } finally {
            break label3884;
         }

         var720 = var720;
         var771 = false;

         try {
            var746.set(var720);
         } finally {
            break label3884;
         }

         var16 = var16;
         var16 = var16;
         String var734 = "thread_local/Entry_i32";
         var8 = "present";
         String var816 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1";
         Pointer var817 = var16.projectStructField(var734, var8, 4L, 1L, var816);
         Release var748 = new Release();
         Ordering var749 = var748;
         var771 = false;

         try {
            _rj_c_61746f6d6963.store$386714e2e6cd1183(var817, true, var749);
         } finally {
            break label3884;
         }

         var18 = var18;
         var18 = var18.projectStructField(
            "thread_local/ThreadLocal_i32", "values", 504L, 8L, "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_usize_8bytes_e040fd2cd8"
         );
         Release var750 = new Release();
         Ordering var751 = var750;
         var771 = false;

         try {
            _rj_c_61746f6d6963.fetch_add$28b19f0d7993dbc4(var18, 1L, var751);
         } finally {
            break label3884;
         }

         Pointer var752 = var0;
         Pointer var753 = var752;
         Pointer var754 = var753.retype(0L, null);
         var11 = Pointer.addr(var754);
         var11 &= 3L;
         boolean var707 = Long.compareUnsigned(var11, 0L) == 0;
         var707 = var707;
         if (!var707) {
            String var700 = "MisalignedPointerDereference (required: const <std::mem::MaybeUninit<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _48)";
            RuntimeException var701 = new RuntimeException(var700);
            throw var701;
         }

         Pointer var755 = var0;
         Pointer var756 = var755;
         Pointer var757 = var756.retype(0L, null);
         var11 = Pointer.addr(var757);
         var707 = Long.compareUnsigned(var11, 0L) == 0;
         var707 &= true;
         var707 ^= true;
         var707 = var707;
         if (!var707) {
            String var698 = "NullReferenceConstructed";
            RuntimeException var699 = new RuntimeException(var698);
            throw var699;
         }

         var0 = var0;
         var771 = false;

         try {
            var0 = Mono_d7d.as_ptr$d7d94733bfac9df3(var0);
         } finally {
            break label3884;
         }

         Pointer var758 = var0;
         Pointer var759 = var758;
         Pointer var760 = var759.retype(0L, null);
         var11 = Pointer.addr(var760);
         var11 &= 3L;
         var707 = Long.compareUnsigned(var11, 0L) == 0;
         var707 = var707;
         if (!var707) {
            String var696 = "MisalignedPointerDereference (required: const <T as std::mem::SizedTypeProperties>::ALIGN, found: copy _43)";
            RuntimeException var697 = new RuntimeException(var696);
            throw var697;
         }

         Pointer var761 = var0;
         Pointer var762 = var761;
         Pointer var763 = var762.retype(0L, null);
         var11 = Pointer.addr(var763);
         var707 = Long.compareUnsigned(var11, 0L) == 0;
         var707 &= true;
         var707 ^= true;
         var707 = var707;
         if (!var707) {
            String var694 = "NullReferenceConstructed";
            RuntimeException var695 = new RuntimeException(var694);
            throw var695;
         }

         return var0;
      }

      Throwable var820;
      if (var771) {
         var820 = var681;
      } else {
         var820 = var681;
      }

      var820 = var820;
      throw var820;
   }

   public static Pointer insert$d8d61639eb4ad4ba(Pointer var0, Thread var1, int var2) {
      return insert$d8d61639eb4ad4ba$relative(var0, 0L, 0L, var1, var2);
   }
}
