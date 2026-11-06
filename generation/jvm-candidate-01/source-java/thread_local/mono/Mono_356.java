package thread_local.mono;

import org.rustlang.core.Tuple_u64;
import org.rustlang.core.Tuple_u64_bool;
import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize;
import org.rustlang.core.cell.UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32;
import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.mem.maybe_uninit.MaybeUninit_i32;
import org.rustlang.core.mono.Mono_b6a;
import org.rustlang.core.mono.Mono_ea4;
import org.rustlang.core.option.Option_usize;
import org.rustlang.core.option.Option_usize.None;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.panicking.panic_const;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.core.sync._rj_c_61746f6d6963;
import org.rustlang.core.sync.atomic.Atomic_bool;
import org.rustlang.core.sync.atomic.Ordering;
import org.rustlang.core.sync.atomic.Ordering.Acquire;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.Utf8View;
import thread_local.Entry_i32;
import thread_local.RawIter;

public class Mono_356 {
   // $VF: synthetic method
   private static Location _constant_factory_b5fec59f3ac5bc15_0() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         428,
         10,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_de82226aaf028705_1() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::0b4c8dda8bb34cf8",
         _constant_factory_b5fec59f3ac5bc15_0(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_de82226aaf028705_2() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_356#de82226aaf028705", "_constant_factory_de82226aaf028705_1");
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint$35660d1c100e3ec9$relative(
      Pointer var0, long var1, long var3, Pointer var5, long var6, long var8
   ) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var5 = Pointer.materializeRelative(var5, var6, var8);
      var5 = var5.projectStructField(
         "thread_local/ThreadLocal_i32", "values", 504L, 8L, "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_usize_8bytes_e040fd2cd8"
      );
      Ordering var10 = new Acquire();
      var10 = var10;
      long var11 = _rj_c_61746f6d6963.load$aea8bf5ee1419748(var5, var10);
      var0 = var0;
      var0 = var0;
      String var26 = "thread_local/RawIter";
      RawIter var27 = (RawIter)var0.getObjectAs(var26);
      var27 = var27;
      long var13 = var27.yielded;
      Tuple_u64_bool var29 = RustcCodegenJVMIntrinsics._oomir_checked_sub_u64_org_rustlang_core_Tuple_u64_bool(var11, var13);
      boolean var15 = var29.field1;
      var15 = !var15;
      if (!var15) {
         Pointer var33 = _constant_shared_de82226aaf028705_2();
         panic_const.panic_const_sub_overflow(var33);
         String var34 = "Diverging Rust panic call returned unexpectedly";
         AssertionError var35 = new AssertionError(var34);
         throw var35;
      } else {
         Tuple_u64_bool var30 = var29;
         var13 = var30.field0;
         None var31 = new None();
         Option_usize var32 = var31;
         return new Tuple_u64_org_rustlang_core_option_Option_usize(var13, var32);
      }
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint$35660d1c100e3ec9(Pointer var0, Pointer var1) {
      return size_hint$35660d1c100e3ec9$relative(var0, 0L, 0L, var1, 0L, 0L);
   }

   public static Entry_i32 Closure_6c7f5cac53b0af1e(Tuple_u64 var0) {
      Atomic_bool var3 = _rj_c_61746f6d6963.new$27525842a0f3be47(false);
      MaybeUninit_i32 var1 = Mono_ea4.uninit$ea4195ee9043af34();
      var1 = var1;
      UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32 var6 = Mono_b6a.new$b6a994d954c8b392(var1);
      Atomic_bool var4 = var3;
      UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32 var7 = var6;
      return new Entry_i32(var4, var7);
   }
}
