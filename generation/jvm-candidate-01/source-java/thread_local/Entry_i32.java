package thread_local;

import org.rustlang.core.cell.UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32;
import org.rustlang.core.ops.drop.Drop;
import org.rustlang.core.sync.atomic.Atomic_bool;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import org.rustlang.runtime.RustDrop;
import thread_local.mono.Mono_397;

public final class Entry_i32 implements RustDrop, Drop, RustCopy {
   public Atomic_bool present;
   public UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32 value;

   public Entry_i32(Atomic_bool var1, UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32 var2) {
      this.present = var1;
      this.value = var2;
   }

   @Override
   public final Object rustCopy() {
      return new Entry_i32(
         (Atomic_bool)Pointer.copyManagedValue(this.present), (UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32)Pointer.copyManagedValue(this.value)
      );
   }

   @Override
   public void rustDrop() {
      String var1 = "thread_local/Entry_i32";
      String var2 = "drop";
      String var3 = "(Lthread_local/Entry_i32;)V";
      String var4 = "_rust_drop_fields";
      Pointer.dropAdtWithCleanup(this, var1, var2, var3, var4);
   }

   public static void rustDrop(Entry_i32 var0) {
      var0.rustDrop();
   }

   @Override
   public void drop() {
      Mono_397.drop$3971486a5e41e0b1$relative(
         Pointer.receiverCellAligned(this, 8, "thread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a", 4), 0L, 0L
      );
   }

   public static void drop(Entry_i32 var0) {
      var0.drop();
   }

   public void _rust_drop_fields() {
   }

   public static void _rust_drop_fields(Entry_i32 var0) {
      var0._rust_drop_fields();
   }

   public final boolean eq(Entry_i32 var1) {
      return this.present.eq(var1.present) && this.value.eq(var1.value);
   }
}
