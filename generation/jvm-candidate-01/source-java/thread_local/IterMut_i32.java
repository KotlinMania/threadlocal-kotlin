package thread_local;

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize;
import org.rustlang.core.iter.traits.exact_size.ExactSizeIterator;
import org.rustlang.core.iter.traits.iterator._rj_c_4974657261746f72;
import org.rustlang.core.mono.Mono_7ad;
import org.rustlang.core.option.Option_MutRefi32;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.mono.Mono_611;
import thread_local.mono.Mono_683;

public final class IterMut_i32 implements ExactSizeIterator, _rj_c_4974657261746f72, RustCopy {
   public Pointer thread_local;
   // $VF: synthetic field
   public long thread_local$rcj$elementOffset;
   // $VF: synthetic field
   public long thread_local$rcj$byteOffset;
   public RawIter raw;

   public IterMut_i32(Pointer var1, RawIter var2) {
      this.thread_local = var1;
      this.raw = var2;
   }

   // $VF: synthetic method
   public IterMut_i32(Pointer var1, long var2, long var4, RawIter var6) {
      this.thread_local = var1;
      this.thread_local$rcj$elementOffset = var2;
      this.thread_local$rcj$byteOffset = var4;
      this.raw = var6;
   }

   @Override
   public final Object rustCopy() {
      return new IterMut_i32(
         Pointer.materializeRelative(this.thread_local, this.thread_local$rcj$elementOffset, this.thread_local$rcj$byteOffset),
         (RawIter)Pointer.copyManagedValue(this.raw)
      );
   }

   @Override
   public Tuple_u64_org_rustlang_core_option_Option_usize size_hint() {
      return Mono_683.size_hint$683931d8c61c6d6e$relative(
         Pointer.receiverCellAligned(this, 40, "thread_local/PointerCodec_thread_local_IterMut_of_i32_40bytes_8373888953", 8), 0L, 0L
      );
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint(IterMut_i32 var0) {
      return var0.size_hint();
   }

   @Override
   public long len() {
      return Mono_7ad.len$7ad9264dca675a8f$relative(
         Pointer.receiverCellAligned(this, 40, "thread_local/PointerCodec_thread_local_IterMut_of_i32_40bytes_8373888953", 8), 0L, 0L
      );
   }

   public static long len(IterMut_i32 var0) {
      return var0.len();
   }

   public Option_MutRefi32 next() {
      return Mono_611.next$6115c36bbed499d1$relative(
         Pointer.receiverCellAligned(this, 40, "thread_local/PointerCodec_thread_local_IterMut_of_i32_40bytes_8373888953", 8), 0L, 0L
      );
   }

   public static Option_MutRefi32 next(IterMut_i32 var0) {
      return var0.next();
   }

   public final boolean eq(IterMut_i32 var1) {
      return this.thread_local.sameAddress(var1.thread_local) && this.raw.eq(var1.raw);
   }
}
