package thread_local.cached;

import org.rustlang.runtime.MemoryBytes;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.IterMut_i32;
import thread_local.RawIter;

public final class PointerCodec_thread_local_cached_CachedIterMut_of_i32_40bytes_da0a9c094e implements RustCopy {
   @Override
   public final Object rustCopy() {
      return new PointerCodec_thread_local_cached_CachedIterMut_of_i32_40bytes_da0a9c094e();
   }

   public static CachedIterMut_i32 decode(byte[] var0) {
      Object[] var10000 = new Object[40];
      long var1 = MemoryBytes.read(var0, 0, 8);
      String var3 = "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc";
      String var4 = "@raw-pointer\n512\nthread_local/ThreadLocal_i32\nthread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc";
      Pointer var14 = Pointer.fromEncodedAddress(var1, 512L, var3, var4);
      var1 = MemoryBytes.read(var0, 8, 8);
      long var5 = MemoryBytes.read(var0, 16, 8);
      long var7 = MemoryBytes.read(var0, 24, 8);
      long var9 = MemoryBytes.read(var0, 32, 8);
      RawIter var11 = new RawIter(var1, var5, var7, var9);
      IterMut_i32 var12 = new IterMut_i32(var14, var11);
      return new CachedIterMut_i32(var12);
   }

   public static byte[] encode(CachedIterMut_i32 var0) {
      byte[] var1 = new byte[40];
      Object[] var10000 = new Object[40];
      IterMut_i32 var7 = var0.inner;
      Pointer var2 = Pointer.materializeRelative(var7.thread_local, var7.thread_local$rcj$elementOffset, var7.thread_local$rcj$byteOffset);
      String var3 = "@raw-pointer\n512\nthread_local/ThreadLocal_i32\nthread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc";
      byte[] var4 = var1;
      long var5 = Pointer.encodedAddress(var2, var4, 0, 8, var3);
      MemoryBytes.write(var1, 0, 8, var5);
      RawIter var8 = var7.raw;
      var5 = var8.yielded;
      MemoryBytes.write(var1, 8, 8, var5);
      var5 = var8.bucket;
      MemoryBytes.write(var1, 16, 8, var5);
      var5 = var8.bucket_size;
      MemoryBytes.write(var1, 24, 8, var5);
      var5 = var8.index;
      MemoryBytes.write(var1, 32, 8, var5);
      return var1;
   }

   public static void bind$relative(Pointer var0, long var1, long var3, CachedIterMut_i32 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      IterMut_i32 var9 = var5.inner;
      var0 = var0;
      String var6 = "thread_local/PointerCodec_thread_local_IterMut_of_i32_40bytes_8373888953";
      IterMut_i32 var10 = var9;
      var0.bindNestedMemoryView(var10, 0L, 40L, var6);
   }

   public static void bind(Pointer var0, CachedIterMut_i32 var1) {
      bind$relative(var0, 0L, 0L, var1);
   }
}
