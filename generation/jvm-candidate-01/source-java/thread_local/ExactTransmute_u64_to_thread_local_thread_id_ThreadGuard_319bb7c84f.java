package thread_local;

import org.rustlang.core.cell.Cell_usize;
import org.rustlang.core.cell.UnsafeCell_usize;
import org.rustlang.runtime.MemoryBytes;
import org.rustlang.runtime.RustCopy;
import thread_local.thread_id.ThreadGuard;

public final class ExactTransmute_u64_to_thread_local_thread_id_ThreadGuard_319bb7c84f implements RustCopy {
   @Override
   public final Object rustCopy() {
      return new ExactTransmute_u64_to_thread_local_thread_id_ThreadGuard_319bb7c84f();
   }

   public static ThreadGuard transmute(long var0) {
      byte[] var2 = new byte[8];
      Object[] var10000 = new Object[8];
      var0 = var0;
      MemoryBytes.write(var2, 0, 8, var0);
      var0 = MemoryBytes.read(var2, 0, 8);
      UnsafeCell_usize var5 = new UnsafeCell_usize(var0);
      Cell_usize var6 = new Cell_usize(var5);
      return new ThreadGuard(var6);
   }
}
