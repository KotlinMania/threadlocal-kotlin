package thread_local.mono;

import org.rustlang.runtime.Pointer;

public class Mono_a22 {
   public static Pointer get_or$a225181ddc273ad1$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var0 = var0.projectStructField(
         "thread_local/cached/CachedThreadLocal_i32", "inner", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
      );
      return Mono_5ef.get_or$5ef977f5c7fc3cbb(var0);
   }

   public static Pointer get_or$a225181ddc273ad1(Pointer var0) {
      return get_or$a225181ddc273ad1$relative(var0, 0L, 0L);
   }
}
