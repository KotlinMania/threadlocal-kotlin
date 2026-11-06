package thread_local.cached;

import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align8_usize;
import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32;
import org.rustlang.core.sync.atomic.Atomic_usize;
import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align8_usize;
import org.rustlang.runtime.MemoryBytes;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.ThreadLocal_i32;

public final class PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2 implements RustCopy {
   @Override
   public final Object rustCopy() {
      return new PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2();
   }

   public static CachedThreadLocal_i32 decode(byte[] var0) {
      Object[] var10000 = new Object[512];
      Atomic_MutPtrthread_local_Entry_i32[] var1 = new Atomic_MutPtrthread_local_Entry_i32[63];
      String var2 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6";
      Atomic_MutPtrthread_local_Entry_i32[] var3 = var1;
      Pointer.decodeArrayMemory(var0, 0, var3, 8, var2);
      long var4 = MemoryBytes.read(var0, 504, 8);
      Align8_usize var6 = new Align8_usize(var4);
      UnsafeCell_core_sync_atomic_private_Align8_usize var7 = new UnsafeCell_core_sync_atomic_private_Align8_usize(var6);
      Atomic_usize var8 = new Atomic_usize(var7);
      ThreadLocal_i32 var9 = new ThreadLocal_i32(var1, var8);
      return new CachedThreadLocal_i32(var9);
   }

   public static byte[] encode(CachedThreadLocal_i32 var0) {
      byte[] var1 = new byte[512];
      Object[] var10000 = new Object[512];
      ThreadLocal_i32 var6 = var0.inner;
      Atomic_MutPtrthread_local_Entry_i32[] var2 = var6.buckets;
      String var3 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6";
      Pointer.encodeArrayMemory(var2, var1, 0, 8, var3);
      long var4 = var6.values.v.value._rj_f_30;
      MemoryBytes.write(var1, 504, 8, var4);
      return var1;
   }

   public static void bind$relative(Pointer var0, long var1, long var3, CachedThreadLocal_i32 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      ThreadLocal_i32 var9 = var5.inner;
      var0 = var0;
      String var6 = "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc";
      ThreadLocal_i32 var10 = var9;
      var0.bindNestedMemoryView(var10, 0L, 512L, var6);
   }

   public static void bind(Pointer var0, CachedThreadLocal_i32 var1) {
      bind$relative(var0, 0L, 0L, var1);
   }
}
