package thread_local.thread_id;

import org.rustlang.core.cell.Cell_usize;
import org.rustlang.core.ops.drop.Drop;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import org.rustlang.runtime.RustDrop;
import thread_local._rj_c_7468726561645f6964;

public final class ThreadGuard implements RustDrop, Drop, RustCopy {
   public Cell_usize id;

   public ThreadGuard(Cell_usize var1) {
      this.id = var1;
   }

   @Override
   public final Object rustCopy() {
      return new ThreadGuard((Cell_usize)Pointer.copyManagedValue(this.id));
   }

   @Override
   public void rustDrop() {
      String var1 = "thread_local/thread_id/ThreadGuard";
      String var2 = "drop";
      String var3 = "(Lthread_local/thread_id/ThreadGuard;)V";
      String var4 = "_rust_drop_fields";
      Pointer.dropAdtWithCleanup(this, var1, var2, var3, var4);
   }

   public static void rustDrop(ThreadGuard var0) {
      var0.rustDrop();
   }

   @Override
   public void drop() {
      _rj_c_7468726561645f6964.drop$a66a2d97788e8f25$relative(
         Pointer.receiverCellAligned(this, 8, "thread_local/thread_id/PointerCodec_thread_local_thread_id_ThreadGuard_8bytes_85de592606", 8), 0L, 0L
      );
   }

   public static void drop(ThreadGuard var0) {
      var0.drop();
   }

   public void _rust_drop_fields() {
   }

   public static void _rust_drop_fields(ThreadGuard var0) {
      var0._rust_drop_fields();
   }

   public final boolean eq(ThreadGuard var1) {
      return this.id.eq(var1.id);
   }
}
