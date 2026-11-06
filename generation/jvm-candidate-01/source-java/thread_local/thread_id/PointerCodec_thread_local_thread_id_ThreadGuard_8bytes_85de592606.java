package thread_local.thread_id;

import org.rustlang.core.cell.Cell_usize;
import org.rustlang.core.cell.UnsafeCell_usize;
import org.rustlang.runtime.MemoryBytes;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;

public final class PointerCodec_thread_local_thread_id_ThreadGuard_8bytes_85de592606 implements RustCopy {
   @Override
   public final Object rustCopy() {
      return new PointerCodec_thread_local_thread_id_ThreadGuard_8bytes_85de592606();
   }

   public static ThreadGuard decode(byte[] var0) {
      return decodeAt(var0, 0);
   }

   public static byte[] encode(ThreadGuard var0) {
      byte[] var1 = new byte[8];
      Pointer.emptyUnionObjectStorage();
      long var2 = var0.id.value.value;
      MemoryBytes.write(var1, 0, 8, var2);
      return var1;
   }

   public static ThreadGuard decodeAt(byte[] var0, int var1) {
      Pointer.emptyUnionObjectStorage();
      long var2 = MemoryBytes.read(var0, var1, 8);
      UnsafeCell_usize var4 = new UnsafeCell_usize(var2);
      Cell_usize var5 = new Cell_usize(var4);
      return new ThreadGuard(var5);
   }

   public static void bind$relative(Pointer var0, long var1, long var3, ThreadGuard var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Cell_usize var9 = var5.id;
      var0 = var0;
      String var6 = "org/rustlang/core/cell/PointerCodec_core_cell_Cell_of_usize_8bytes_9b1390268c";
      Cell_usize var10 = var9;
      var0.bindNestedMemoryView(var10, 0L, 8L, var6);
   }

   public static void bind(Pointer var0, ThreadGuard var1) {
      bind$relative(var0, 0L, 0L, var1);
   }
}
