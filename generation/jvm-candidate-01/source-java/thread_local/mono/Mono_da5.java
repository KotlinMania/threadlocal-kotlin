package thread_local.mono;

import org.rustlang.runtime.Pointer;
import thread_local.IntoIter_i32;
import thread_local.RawIter;
import thread_local.ThreadLocal_i32;
import thread_local.thread_local;

public class Mono_da5 {
   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static IntoIter_i32 into_iter$da59ff0fd065c41b(ThreadLocal_i32 var0) {
      RawIter var1;
      try {
         var1 = thread_local.new$76da5e3022d0afa1();
      } catch (Throwable var9) {
         var0 = var0;
         String var2 = "thread_local/ThreadLocal_i32";
         String var3 = "drop";
         String var4 = "(Lthread_local/ThreadLocal_i32;)V";
         String var5 = "_rust_drop_fields";
         var0 = var0;
         Pointer.dropAdtWithCleanup(var0, var2, var3, var4, var5);
         throw var9;
      }

      ThreadLocal_i32 var13 = var0;
      var1 = var1;
      return new IntoIter_i32(var13, var1);
   }
}
