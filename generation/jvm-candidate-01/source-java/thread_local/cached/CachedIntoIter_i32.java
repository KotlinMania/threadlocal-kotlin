package thread_local.cached;

import org.rustlang.alloc.vec.Vec_i32_alloc_alloc_Global;
import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize;
import org.rustlang.core.iter.traits.collect.IntoIterator;
import org.rustlang.core.iter.traits.iterator._rj_c_4974657261746f72;
import org.rustlang.core.mono.Mono_4fb;
import org.rustlang.core.mono.Mono_6a7;
import org.rustlang.core.option.Option_i32;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import org.rustlang.runtime.RustDrop;
import thread_local.IntoIter_i32;
import thread_local.ThreadLocal_i32;
import thread_local.mono.Mono_011;
import thread_local.mono.Mono_e69;

public final class CachedIntoIter_i32 implements RustDrop, IntoIterator, _rj_c_4974657261746f72, RustCopy {
   public IntoIter_i32 inner;

   public CachedIntoIter_i32(IntoIter_i32 var1) {
      this.inner = var1;
   }

   @Override
   public final Object rustCopy() {
      return new CachedIntoIter_i32((IntoIter_i32)Pointer.copyManagedValue(this.inner));
   }

   @Override
   public Tuple_u64_org_rustlang_core_option_Option_usize size_hint() {
      return Mono_011.size_hint$01110f0f45978904$relative(
         Pointer.receiverCellAligned(this, 544, "thread_local/cached/PointerCodec_thread_local_cached_CachedIntoIter_of_i32_544bytes_64982065d1", 8), 0L, 0L
      );
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint(CachedIntoIter_i32 var0) {
      return var0.size_hint();
   }

   @Override
   public void rustDrop() {
      ThreadLocal_i32 var5 = this.inner.thread_local;
      String var1 = "thread_local/ThreadLocal_i32";
      String var2 = "drop";
      String var3 = "(Lthread_local/ThreadLocal_i32;)V";
      String var4 = "_rust_drop_fields";
      Pointer.dropAdtWithCleanup(var5, var1, var2, var3, var4);
   }

   public static void rustDrop(CachedIntoIter_i32 var0) {
      var0.rustDrop();
   }

   public Vec_i32_alloc_alloc_Global collect$b635ce6b4b4f1722() {
      return Mono_6a7.collect$6a74964b8618f4d1(this);
   }

   public static Vec_i32_alloc_alloc_Global collect$b635ce6b4b4f1722(CachedIntoIter_i32 var0) {
      return var0.collect$b635ce6b4b4f1722();
   }

   public Option_i32 next() {
      return Mono_e69.next$e69969933e54fd94$relative(
         Pointer.receiverCellAligned(this, 544, "thread_local/cached/PointerCodec_thread_local_cached_CachedIntoIter_of_i32_544bytes_64982065d1", 8), 0L, 0L
      );
   }

   public static Option_i32 next(CachedIntoIter_i32 var0) {
      return var0.next();
   }

   public CachedIntoIter_i32 into_iter() {
      return Mono_4fb.into_iter$4fb17baa2a716e0e(this);
   }

   public static CachedIntoIter_i32 into_iter(CachedIntoIter_i32 var0) {
      return var0.into_iter();
   }

   public final boolean eq(CachedIntoIter_i32 var1) {
      return this.inner.eq(var1.inner);
   }
}
