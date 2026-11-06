package thread_local;

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize;
import org.rustlang.core.option.Option_MutRefthread_local_Entry_i32;
import org.rustlang.core.option.Option_Refi32;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.mono.Mono_22d;
import thread_local.mono.Mono_356;
import thread_local.mono.Mono_7c6;
import thread_local.mono.Mono_7d0;

public final class RawIter implements RustCopy {
   public long yielded;
   public long bucket;
   public long bucket_size;
   public long index;

   public RawIter(long var1, long var3, long var5, long var7) {
      this.yielded = var1;
      this.bucket = var3;
      this.bucket_size = var5;
      this.index = var7;
   }

   @Override
   public final Object rustCopy() {
      return new RawIter(this.yielded, this.bucket, this.bucket_size, this.index);
   }

   public Tuple_u64_org_rustlang_core_option_Option_usize size_hint$35660d1c100e3ec9(Pointer var1) {
      return Mono_356.size_hint$35660d1c100e3ec9$relative(
         Pointer.receiverCellAligned(this, 32, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6", 8), 0L, 0L, var1, 0L, 0L
      );
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint$35660d1c100e3ec9(RawIter var0, Pointer var1) {
      return var0.size_hint$35660d1c100e3ec9(var1);
   }

   public Option_Refi32 next$22d8c19d887ff660(Pointer var1) {
      return Mono_22d.next$22d8c19d887ff660$relative(
         Pointer.receiverCellAligned(this, 32, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6", 8), 0L, 0L, var1, 0L, 0L
      );
   }

   public static Option_Refi32 next$22d8c19d887ff660(RawIter var0, Pointer var1) {
      return var0.next$22d8c19d887ff660(var1);
   }

   public Option_MutRefthread_local_Entry_i32 next_mut$7c6fe8fa3b86e509(Pointer var1) {
      return Mono_7c6.next_mut$7c6fe8fa3b86e509$relative(
         Pointer.receiverCellAligned(this, 32, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6", 8), 0L, 0L, var1, 0L, 0L
      );
   }

   public static Option_MutRefthread_local_Entry_i32 next_mut$7c6fe8fa3b86e509(RawIter var0, Pointer var1) {
      return var0.next_mut$7c6fe8fa3b86e509(var1);
   }

   public static RawIter _rj_m_6e6577() {
      return thread_local.new$76da5e3022d0afa1();
   }

   public Tuple_u64_org_rustlang_core_option_Option_usize size_hint_frozen$7d03b7d937a08307(Pointer var1) {
      return Mono_7d0.size_hint_frozen$7d03b7d937a08307$relative(
         Pointer.receiverCellAligned(this, 32, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6", 8), 0L, 0L, var1, 0L, 0L
      );
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint_frozen$7d03b7d937a08307(RawIter var0, Pointer var1) {
      return var0.size_hint_frozen$7d03b7d937a08307(var1);
   }

   public void next_bucket() {
      thread_local.next_bucket$15cee23e2554cd31$relative(
         Pointer.receiverCellAligned(this, 32, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6", 8), 0L, 0L
      );
   }

   public static void next_bucket(RawIter var0) {
      var0.next_bucket();
   }

   public final boolean eq(RawIter var1) {
      return this.yielded == var1.yielded && this.bucket == var1.bucket && this.bucket_size == var1.bucket_size && this.index == var1.index;
   }
}
