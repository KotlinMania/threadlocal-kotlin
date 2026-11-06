package thread_local.mono;

import org.rustlang.core.Tuple_Ptrthread_local_Entry_i32;
import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.mem.maybe_uninit.MaybeUninit_i32;
import org.rustlang.core.mono.Mono_5d8;
import org.rustlang.core.mono.Mono_cd1;
import org.rustlang.core.mono.Mono_d10;
import org.rustlang.core.mono.Mono_ea4;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.core.sync._rj_c_61746f6d6963;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.Utf8View;

public class Mono_0b7 {
   // $VF: synthetic method
   private static Location _constant_factory_51213bb39d16eadb_0() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         497,
         17,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_798e0eaa5a1ef07b_1() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::209cb010ce929ad6",
         _constant_factory_51213bb39d16eadb_0(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_798e0eaa5a1ef07b_2() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_0b7#798e0eaa5a1ef07b", "_constant_factory_798e0eaa5a1ef07b_1");
   }

   public static int Closure_2743e0ba66dc2141(Tuple_Ptrthread_local_Entry_i32 var0) {
      Pointer var10 = Pointer.materializeRelative(var0.field0, var0.field0$rcj$elementOffset, var0.field0$rcj$byteOffset);
      Pointer var1 = var10;
      String var2 = "thread_local/Entry_i32";
      String var3 = "present";
      String var4 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1";
      Pointer var34 = var1.projectStructField(var2, var3, 4L, 1L, var4);
      Pointer var35 = _rj_c_61746f6d6963.get_mut$1fae68cc10e00c77(var34);
      Pointer var36 = var35;
      var36.set(false);
      Pointer var11 = var10;
      Pointer var12 = var11;
      var4 = "thread_local/Entry_i32";
      var3 = "value";
      var2 = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014";
      Pointer var14 = var12.projectStructField(var4, var3, 0L, 4L, var2);
      Pointer var15 = Mono_5d8.get$5d807bea8679399c(var14);
      Pointer var24 = var15;
      Pointer var25 = var24;
      Pointer var26 = var25.retype(0L, null);
      long var5 = Pointer.addr(var26);
      var5 &= 3L;
      boolean var7 = Long.compareUnsigned(var5, 0L) == 0;
      var7 = var7;
      if (!var7) {
         var2 = "MisalignedPointerDereference (required: const <std::mem::MaybeUninit<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _11)";
         RuntimeException var22 = new RuntimeException(var2);
         throw var22;
      } else {
         Pointer var27 = var15;
         Pointer var28 = var27;
         Pointer var29 = var28.retype(0L, null);
         var5 = Pointer.addr(var29);
         var7 = Long.compareUnsigned(var5, 0L) == 0;
         var7 &= true;
         var7 ^= true;
         var7 = var7;
         if (!var7) {
            var2 = "NullReferenceConstructed";
            RuntimeException var20 = new RuntimeException(var2);
            throw var20;
         } else {
            Pointer var16 = var15;
            MaybeUninit_i32 var30 = Mono_ea4.uninit$ea4195ee9043af34();
            Pointer var17 = var16;
            MaybeUninit_i32 var31 = var30;
            MaybeUninit_i32 var32 = Mono_cd1.replace$cd1b8fe2e050a5b4(var17, var31);
            MaybeUninit_i32 var33 = var32;
            Pointer var18 = _constant_shared_798e0eaa5a1ef07b_2();
            return Mono_d10.assume_init$d1012087e6374782(var33, var18);
         }
      }
   }
}
