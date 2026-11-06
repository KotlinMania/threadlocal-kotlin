package thread_local;

import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align8_usize;
import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32;
import org.rustlang.core.sync.atomic.Atomic_usize;
import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align8_usize;
import org.rustlang.runtime.MemoryBytes;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;

public final class PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc implements RustCopy {
   @Override
   public final Object rustCopy() {
      return new PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc();
   }

   public static ThreadLocal_i32 decode(byte[] var0) {
      Object[] var10000 = new Object[512];
      Atomic_MutPtrthread_local_Entry_i32[] var1 = new Atomic_MutPtrthread_local_Entry_i32[63];
      String var2 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6";
      Atomic_MutPtrthread_local_Entry_i32[] var3 = var1;
      Pointer.decodeArrayMemory(var0, 0, var3, 8, var2);
      long var4 = MemoryBytes.read(var0, 504, 8);
      Align8_usize var6 = new Align8_usize(var4);
      UnsafeCell_core_sync_atomic_private_Align8_usize var7 = new UnsafeCell_core_sync_atomic_private_Align8_usize(var6);
      Atomic_usize var8 = new Atomic_usize(var7);
      return new ThreadLocal_i32(var1, var8);
   }

   public static byte[] encode(ThreadLocal_i32 var0) {
      byte[] var1 = new byte[512];
      Object[] var10000 = new Object[512];
      Atomic_MutPtrthread_local_Entry_i32[] var2 = var0.buckets;
      String var3 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6";
      Pointer.encodeArrayMemory(var2, var1, 0, 8, var3);
      long var4 = var0.values.v.value._rj_f_30;
      MemoryBytes.write(var1, 504, 8, var4);
      return var1;
   }

   public static void bind$relative(Pointer var0, long var1, long var3, ThreadLocal_i32 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Atomic_MutPtrthread_local_Entry_i32[] var6 = var5.buckets;
      Pointer var7 = var0;
      String var8 = "org/rustlang/core/PointerCodec_Array63_of_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_7bcf98f08f";
      var6 = var6;
      var7.bindNestedMemoryView(var6, 0L, 504L, var8);
      Atomic_usize var11 = var5.values;
      var0 = var0;
      String var14 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_usize_8bytes_e040fd2cd8";
      Atomic_usize var12 = var11;
      var0.bindNestedMemoryView(var12, 504L, 8L, var14);
   }

   public static void bind(Pointer var0, ThreadLocal_i32 var1) {
      bind$relative(var0, 0L, 0L, var1);
   }
}
