package thread_local.cached;

import org.rustlang.core.fmt.Debug;
import org.rustlang.core.iter.traits.collect.IntoIterator;
import org.rustlang.core.option.Option_Refi32;
import org.rustlang.core.result.Result_Refi32_RefStr;
import org.rustlang.core.result.Result_Unit_core_fmt_Error;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import org.rustlang.runtime.RustDrop;
import thread_local.ThreadLocal_i32;
import thread_local.mono.Mono_132;
import thread_local.mono.Mono_27a;
import thread_local.mono.Mono_a22;
import thread_local.mono.Mono_ab3;
import thread_local.mono.Mono_cb9;
import thread_local.mono.Mono_cd6;
import thread_local.mono.Mono_d54;
import thread_local.mono.Mono_e2d;
import thread_local.mono.Mono_f85;
import thread_local.mono.Mono_fea;
import threadlocal_jvm_probe.Closure_f2877ad9a9eebfa3;
import threadlocal_jvm_probe.Closure_fac561dba6447bf5;

public final class CachedThreadLocal_i32 implements RustDrop, Debug, IntoIterator, RustCopy {
   public ThreadLocal_i32 inner;

   public CachedThreadLocal_i32(ThreadLocal_i32 var1) {
      this.inner = var1;
   }

   @Override
   public final Object rustCopy() {
      return new CachedThreadLocal_i32((ThreadLocal_i32)Pointer.copyManagedValue(this.inner));
   }

   public Pointer get_or$8410acef5a5ac5bc() {
      return Mono_a22.get_or$a225181ddc273ad1$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8), 0L, 0L
      );
   }

   public static Pointer get_or$8410acef5a5ac5bc(CachedThreadLocal_i32 var0) {
      return var0.get_or$8410acef5a5ac5bc();
   }

   public void clear() {
      Mono_f85.clear$f8574cee548ed0af$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8), 0L, 0L
      );
   }

   public static void clear(CachedThreadLocal_i32 var0) {
      var0.clear();
   }

   @Override
   public void rustDrop() {
      ThreadLocal_i32 var5 = this.inner;
      String var1 = "thread_local/ThreadLocal_i32";
      String var2 = "drop";
      String var3 = "(Lthread_local/ThreadLocal_i32;)V";
      String var4 = "_rust_drop_fields";
      Pointer.dropAdtWithCleanup(var5, var1, var2, var3, var4);
   }

   public static void rustDrop(CachedThreadLocal_i32 var0) {
      var0.rustDrop();
   }

   public Pointer get_or$8f2daf3bb3f8333d(Closure_f2877ad9a9eebfa3 var1) {
      return Mono_27a.get_or$27a6104b285fbbb9$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8),
         0L,
         0L,
         var1
      );
   }

   public static Pointer get_or$8f2daf3bb3f8333d(CachedThreadLocal_i32 var0, Closure_f2877ad9a9eebfa3 var1) {
      return var0.get_or$8f2daf3bb3f8333d(var1);
   }

   public Result_Refi32_RefStr get_or_try$8c24173d94399f34(Closure_fac561dba6447bf5 var1) {
      return Mono_fea.get_or_try$feafc0e293cbbad6$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8),
         0L,
         0L,
         var1
      );
   }

   public static Result_Refi32_RefStr get_or_try$8c24173d94399f34(CachedThreadLocal_i32 var0, Closure_fac561dba6447bf5 var1) {
      return var0.get_or_try$8c24173d94399f34(var1);
   }

   public final boolean eq(CachedThreadLocal_i32 var1) {
      return this.inner.eq(var1.inner);
   }

   @Override
   public Result_Unit_core_fmt_Error fmt(Pointer var1) {
      return Mono_cb9.fmt$cb90ab1cbccf359b$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8),
         0L,
         0L,
         var1,
         0L,
         0L
      );
   }

   public static Result_Unit_core_fmt_Error fmt(CachedThreadLocal_i32 var0, Pointer var1) {
      return var0.fmt(var1);
   }

   public CachedIterMut_i32 iter_mut() {
      return Mono_cd6.iter_mut$cd6f40a8479f17b4$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8), 0L, 0L
      );
   }

   public static CachedIterMut_i32 iter_mut(CachedThreadLocal_i32 var0) {
      return var0.iter_mut();
   }

   public static CachedThreadLocal_i32 _rj_m_6e6577() {
      return Mono_d54.new$d547bc1a25056af9();
   }

   public Pointer get_or_default() {
      return Mono_ab3.get_or_default$ab34643c012fd504$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8), 0L, 0L
      );
   }

   public static Pointer get_or_default(CachedThreadLocal_i32 var0) {
      return var0.get_or_default();
   }

   public CachedIntoIter_i32 into_iter() {
      return Mono_e2d.into_iter$e2d8492cac267d2d(this);
   }

   public static CachedIntoIter_i32 into_iter(CachedThreadLocal_i32 var0) {
      return var0.into_iter();
   }

   public Option_Refi32 get() {
      return Mono_132.get$132510163cb0f5fd$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8), 0L, 0L
      );
   }

   public static Option_Refi32 get(CachedThreadLocal_i32 var0) {
      return var0.get();
   }
}
