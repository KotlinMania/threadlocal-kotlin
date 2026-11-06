package thread_local;

import org.rustlang.runtime.MemoryBytes;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;

public final class PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6 implements RustCopy {
   @Override
   public final Object rustCopy() {
      return new PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6();
   }

   public static RawIter decode(byte[] var0) {
      return decodeAt(var0, 0);
   }

   public static byte[] encode(RawIter var0) {
      byte[] var1 = new byte[32];
      Pointer.emptyUnionObjectStorage();
      long var2 = var0.yielded;
      MemoryBytes.write(var1, 0, 8, var2);
      var2 = var0.bucket;
      MemoryBytes.write(var1, 8, 8, var2);
      var2 = var0.bucket_size;
      MemoryBytes.write(var1, 16, 8, var2);
      var2 = var0.index;
      MemoryBytes.write(var1, 24, 8, var2);
      return var1;
   }

   public static RawIter decodeAt(byte[] var0, int var1) {
      Pointer.emptyUnionObjectStorage();
      long var2 = MemoryBytes.read(var0, var1, 8);
      int var4 = var1 + 8;
      long var5 = MemoryBytes.read(var0, var4, 8);
      var4 = var1 + 16;
      long var7 = MemoryBytes.read(var0, var4, 8);
      var1 += 24;
      long var9 = MemoryBytes.read(var0, var1, 8);
      return new RawIter(var2, var5, var7, var9);
   }
}
