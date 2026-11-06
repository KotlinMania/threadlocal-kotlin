package thread_local;

import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;

public final class ExactTransmute_MutPtrthread_local_Entry_i32Array63_to_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32Array63_f352687edd
   implements RustCopy {
   @Override
   public final Object rustCopy() {
      return new ExactTransmute_MutPtrthread_local_Entry_i32Array63_to_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32Array63_f352687edd();
   }

   public static Atomic_MutPtrthread_local_Entry_i32[] transmute(Pointer[] var0) {
      byte[] var1 = new byte[504];
      Object[] var10000 = new Object[504];
      String var2 = "@raw-pointer\n8\nthread_local/Entry_i32\nthread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a";
      Pointer.encodeArrayMemory(var0, var1, 0, 8, var2);
      Atomic_MutPtrthread_local_Entry_i32[] var5 = new Atomic_MutPtrthread_local_Entry_i32[63];
      String var4 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6";
      Atomic_MutPtrthread_local_Entry_i32[] var3 = var5;
      Pointer.decodeArrayMemory(var1, 0, var3, 8, var4);
      return var5;
   }
}
