package thread_local;

import org.rustlang.alloc.vec.Vec_i32_alloc_alloc_Global;
import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize;
import org.rustlang.core.iter.traits.collect.IntoIterator;
import org.rustlang.core.iter.traits.iterator._rj_c_4974657261746f72;
import org.rustlang.core.mono.Mono_b5e;
import org.rustlang.core.mono.Mono_b98;
import org.rustlang.core.option.Option_i32;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import org.rustlang.runtime.RustDrop;
import thread_local.mono.Mono_177;
import thread_local.mono.Mono_660;

public final class IntoIter_i32 implements RustDrop, _rj_c_4974657261746f72, IntoIterator, RustCopy {
   public ThreadLocal_i32 thread_local;
   public RawIter raw;

   public IntoIter_i32(ThreadLocal_i32 var1, RawIter var2) {
      this.thread_local = var1;
      this.raw = var2;
   }

   @Override
   public final Object rustCopy() {
      return new IntoIter_i32((ThreadLocal_i32)Pointer.copyManagedValue(this.thread_local), (RawIter)Pointer.copyManagedValue(this.raw));
   }

   @Override
   public Tuple_u64_org_rustlang_core_option_Option_usize size_hint() {
      return Mono_177.size_hint$177f3976fa4daa09$relative(
         Pointer.receiverCellAligned(this, 544, "thread_local/PointerCodec_thread_local_IntoIter_of_i32_544bytes_956ff529f9", 8), 0L, 0L
      );
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint(IntoIter_i32 var0) {
      return var0.size_hint();
   }

   @Override
   public void rustDrop() {
      ThreadLocal_i32 var5 = this.thread_local;
      String var1 = "thread_local/ThreadLocal_i32";
      String var2 = "drop";
      String var3 = "(Lthread_local/ThreadLocal_i32;)V";
      String var4 = "_rust_drop_fields";
      Pointer.dropAdtWithCleanup(var5, var1, var2, var3, var4);
   }

   public static void rustDrop(IntoIter_i32 var0) {
      var0.rustDrop();
   }

   public Vec_i32_alloc_alloc_Global collect$b635ce6b4b4f1722() {
      return Mono_b5e.collect$b5e6e272b0032c9d(this);
   }

   public static Vec_i32_alloc_alloc_Global collect$b635ce6b4b4f1722(IntoIter_i32 var0) {
      return var0.collect$b635ce6b4b4f1722();
   }

   public Option_i32 next() {
      return Mono_660.next$660cd2a81887648d$relative(
         Pointer.receiverCellAligned(this, 544, "thread_local/PointerCodec_thread_local_IntoIter_of_i32_544bytes_956ff529f9", 8), 0L, 0L
      );
   }

   public static Option_i32 next(IntoIter_i32 var0) {
      return var0.next();
   }

   public IntoIter_i32 into_iter() {
      return Mono_b98.into_iter$b98b46827d4f5262(this);
   }

   public static IntoIter_i32 into_iter(IntoIter_i32 var0) {
      return var0.into_iter();
   }

   public final boolean eq(IntoIter_i32 var1) {
      return this.thread_local.eq(var1.thread_local) && this.raw.eq(var1.raw);
   }
}
