package thread_local.thread_id;

import org.rustlang.runtime.MemoryBytes;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;

public final class PointerCodec_thread_local_thread_id_Thread_32bytes_68081f0212 implements RustCopy {
   @Override
   public final Object rustCopy() {
      return new PointerCodec_thread_local_thread_id_Thread_32bytes_68081f0212();
   }

   public static Thread decode(byte[] var0) {
      return decodeAt(var0, 0);
   }

   public static byte[] encode(Thread var0) {
      byte[] var1 = new byte[32];
      Pointer.emptyUnionObjectStorage();
      long var2 = var0.id;
      MemoryBytes.write(var1, 0, 8, var2);
      var2 = var0.bucket;
      MemoryBytes.write(var1, 8, 8, var2);
      var2 = var0.bucket_size;
      MemoryBytes.write(var1, 16, 8, var2);
      var2 = var0.index;
      MemoryBytes.write(var1, 24, 8, var2);
      return var1;
   }

   public static Thread decodeAt(byte[] var0, int var1) {
      Pointer.emptyUnionObjectStorage();
      long var2 = MemoryBytes.read(var0, var1, 8);
      int var4 = var1 + 8;
      long var5 = MemoryBytes.read(var0, var4, 8);
      var4 = var1 + 16;
      long var7 = MemoryBytes.read(var0, var4, 8);
      var1 += 24;
      long var9 = MemoryBytes.read(var0, var1, 8);
      return new Thread(var2, var5, var7, var9);
   }
}
