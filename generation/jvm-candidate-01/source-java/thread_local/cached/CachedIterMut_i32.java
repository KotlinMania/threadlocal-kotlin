package thread_local.cached;

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize;
import org.rustlang.core.iter.traits.exact_size.ExactSizeIterator;
import org.rustlang.core.iter.traits.iterator._rj_c_4974657261746f72;
import org.rustlang.core.mono.Mono_be7;
import org.rustlang.core.option.Option_MutRefi32;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.IterMut_i32;
import thread_local.mono.Mono_10e;
import thread_local.mono.Mono_d94;

public final class CachedIterMut_i32 implements ExactSizeIterator, _rj_c_4974657261746f72, RustCopy {
   public IterMut_i32 inner;

   public CachedIterMut_i32(IterMut_i32 var1) {
      this.inner = var1;
   }

   @Override
   public final Object rustCopy() {
      return new CachedIterMut_i32((IterMut_i32)Pointer.copyManagedValue(this.inner));
   }

   @Override
   public Tuple_u64_org_rustlang_core_option_Option_usize size_hint() {
      return Mono_10e.size_hint$10e2be5a525af971$relative(
         Pointer.receiverCellAligned(this, 40, "thread_local/cached/PointerCodec_thread_local_cached_CachedIterMut_of_i32_40bytes_da0a9c094e", 8), 0L, 0L
      );
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint(CachedIterMut_i32 var0) {
      return var0.size_hint();
   }

   @Override
   public long len() {
      return Mono_be7.len$be7a74484fbc7beb$relative(
         Pointer.receiverCellAligned(this, 40, "thread_local/cached/PointerCodec_thread_local_cached_CachedIterMut_of_i32_40bytes_da0a9c094e", 8), 0L, 0L
      );
   }

   public static long len(CachedIterMut_i32 var0) {
      return var0.len();
   }

   public Option_MutRefi32 next() {
      return Mono_d94.next$d94f880a067a2500$relative(
         Pointer.receiverCellAligned(this, 40, "thread_local/cached/PointerCodec_thread_local_cached_CachedIterMut_of_i32_40bytes_da0a9c094e", 8), 0L, 0L
      );
   }

   public static Option_MutRefi32 next(CachedIterMut_i32 var0) {
      return var0.next();
   }

   public final boolean eq(CachedIterMut_i32 var1) {
      return this.inner.eq(var1.inner);
   }
}
