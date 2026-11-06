package thread_local.mono;

import org.rustlang.core.sync._rj_c_61746f6d6963;
import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32;
import org.rustlang.core.sync.atomic.Atomic_usize;
import org.rustlang.runtime.Pointer;
import thread_local.ExactTransmute_MutPtrthread_local_Entry_i32Array63_to_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32Array63_f352687edd;
import thread_local.ThreadLocal_i32;

public class Mono_a23 {
   public static ThreadLocal_i32 new$a23c7d19b8e6075f() {
      Pointer var0 = Pointer.nullPointer(8L);
      Pointer[] var1 = new Pointer[63];
      var0 = var0;
      Pointer[] var2 = var1;
      var0 = var0;
      Pointer.fillArray(var2, var0, true);
      var1 = var1;
      Pointer[] var9 = (Pointer[])Pointer.copyManagedValue(var1);
      var9 = (Pointer[])Pointer.arrayCarrier(var9, "[Lorg/rustlang/runtime/Pointer;");
      Atomic_MutPtrthread_local_Entry_i32[] var11 = ExactTransmute_MutPtrthread_local_Entry_i32Array63_to_core_sync_atomic_Atomic_MutPtrthread_local_Entry_i32Array63_f352687edd.transmute(
         var9
      );
      Atomic_usize var6 = _rj_c_61746f6d6963.new$b08dfdcb259a35a0(0L);
      Atomic_MutPtrthread_local_Entry_i32[] var12 = var11;
      Atomic_usize var7 = var6;
      return new ThreadLocal_i32(var12, var7);
   }
}
