package thread_local;

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize;
import org.rustlang.core.iter.adapters.copied.Copied_thread_local_Iter_i32;
import org.rustlang.core.iter.traits.iterator._rj_c_4974657261746f72;
import org.rustlang.core.mono.Mono_fdc;
import org.rustlang.core.option.Option_Refi32;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.mono.Mono_2b6;
import thread_local.mono.Mono_bb2;

public final class Iter_i32 implements _rj_c_4974657261746f72, RustCopy {
   public Pointer thread_local;
   // $VF: synthetic field
   public long thread_local$rcj$elementOffset;
   // $VF: synthetic field
   public long thread_local$rcj$byteOffset;
   public RawIter raw;

   public Iter_i32(Pointer var1, RawIter var2) {
      this.thread_local = var1;
      this.raw = var2;
   }

   // $VF: synthetic method
   public Iter_i32(Pointer var1, long var2, long var4, RawIter var6) {
      this.thread_local = var1;
      this.thread_local$rcj$elementOffset = var2;
      this.thread_local$rcj$byteOffset = var4;
      this.raw = var6;
   }

   @Override
   public final Object rustCopy() {
      return new Iter_i32(
         Pointer.materializeRelative(this.thread_local, this.thread_local$rcj$elementOffset, this.thread_local$rcj$byteOffset),
         (RawIter)Pointer.copyManagedValue(this.raw)
      );
   }

   public Copied_thread_local_Iter_i32 copied$2e98fff80120fc30() {
      return Mono_fdc.copied$fdc4940db0aa4c85(this);
   }

   public static Copied_thread_local_Iter_i32 copied$2e98fff80120fc30(Iter_i32 var0) {
      return var0.copied$2e98fff80120fc30();
   }

   @Override
   public Tuple_u64_org_rustlang_core_option_Option_usize size_hint() {
      return Mono_2b6.size_hint$2b642d6f7b847324$relative(
         Pointer.receiverCellAligned(this, 40, "thread_local/PointerCodec_thread_local_Iter_of_i32_40bytes_e9d323f860", 8), 0L, 0L
      );
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint(Iter_i32 var0) {
      return var0.size_hint();
   }

   public Option_Refi32 next() {
      return Mono_bb2.next$bb2d5cedd3a3adca$relative(
         Pointer.receiverCellAligned(this, 40, "thread_local/PointerCodec_thread_local_Iter_of_i32_40bytes_e9d323f860", 8), 0L, 0L
      );
   }

   public static Option_Refi32 next(Iter_i32 var0) {
      return var0.next();
   }

   public final boolean eq(Iter_i32 var1) {
      return this.thread_local.sameAddress(var1.thread_local) && this.raw.eq(var1.raw);
   }
}
