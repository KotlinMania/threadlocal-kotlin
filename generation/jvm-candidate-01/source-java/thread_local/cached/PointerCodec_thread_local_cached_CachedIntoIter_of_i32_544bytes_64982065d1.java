package thread_local.cached;

import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align8_usize;
import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32;
import org.rustlang.core.sync.atomic.Atomic_usize;
import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align8_usize;
import org.rustlang.runtime.MemoryBytes;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.IntoIter_i32;
import thread_local.RawIter;
import thread_local.ThreadLocal_i32;

public final class PointerCodec_thread_local_cached_CachedIntoIter_of_i32_544bytes_64982065d1 implements RustCopy {
   @Override
   public final Object rustCopy() {
      return new PointerCodec_thread_local_cached_CachedIntoIter_of_i32_544bytes_64982065d1();
   }

   public static CachedIntoIter_i32 decode(byte[] var0) {
      Object[] var10000 = new Object[544];
      Atomic_MutPtrthread_local_Entry_i32[] var1 = new Atomic_MutPtrthread_local_Entry_i32[63];
      String var2 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6";
      Atomic_MutPtrthread_local_Entry_i32[] var3 = var1;
      Pointer.decodeArrayMemory(var0, 0, var3, 8, var2);
      long var4 = MemoryBytes.read(var0, 504, 8);
      Align8_usize var14 = new Align8_usize(var4);
      UnsafeCell_core_sync_atomic_private_Align8_usize var15 = new UnsafeCell_core_sync_atomic_private_Align8_usize(var14);
      Atomic_usize var16 = new Atomic_usize(var15);
      ThreadLocal_i32 var17 = new ThreadLocal_i32(var1, var16);
      var4 = MemoryBytes.read(var0, 512, 8);
      long var6 = MemoryBytes.read(var0, 520, 8);
      long var8 = MemoryBytes.read(var0, 528, 8);
      long var10 = MemoryBytes.read(var0, 536, 8);
      RawIter var12 = new RawIter(var4, var6, var8, var10);
      IntoIter_i32 var13 = new IntoIter_i32(var17, var12);
      return new CachedIntoIter_i32(var13);
   }

   public static byte[] encode(CachedIntoIter_i32 var0) {
      byte[] var1 = new byte[544];
      Object[] var10000 = new Object[544];
      IntoIter_i32 var7 = var0.inner;
      ThreadLocal_i32 var2 = var7.thread_local;
      Atomic_MutPtrthread_local_Entry_i32[] var3 = var2.buckets;
      String var4 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6";
      Pointer.encodeArrayMemory(var3, var1, 0, 8, var4);
      long var5 = var2.values.v.value._rj_f_30;
      MemoryBytes.write(var1, 504, 8, var5);
      RawIter var8 = var7.raw;
      var5 = var8.yielded;
      MemoryBytes.write(var1, 512, 8, var5);
      var5 = var8.bucket;
      MemoryBytes.write(var1, 520, 8, var5);
      var5 = var8.bucket_size;
      MemoryBytes.write(var1, 528, 8, var5);
      var5 = var8.index;
      MemoryBytes.write(var1, 536, 8, var5);
      return var1;
   }

   public static void bind$relative(Pointer var0, long var1, long var3, CachedIntoIter_i32 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      IntoIter_i32 var9 = var5.inner;
      var0 = var0;
      String var6 = "thread_local/PointerCodec_thread_local_IntoIter_of_i32_544bytes_956ff529f9";
      IntoIter_i32 var10 = var9;
      var0.bindNestedMemoryView(var10, 0L, 544L, var6);
   }

   public static void bind(Pointer var0, CachedIntoIter_i32 var1) {
      bind$relative(var0, 0L, 0L, var1);
   }
}
