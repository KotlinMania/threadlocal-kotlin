package thread_local.mono;

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize;
import org.rustlang.runtime.Pointer;
import thread_local.IterMut_i32;

public class Mono_683 {
   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint$683931d8c61c6d6e$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Pointer var5 = var0.projectStructField("thread_local/IterMut_i32", "raw", 8L, 32L, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6");
      var0 = var0;
      String var6 = "thread_local/IterMut_i32";
      IterMut_i32 var10 = (IterMut_i32)var0.getObjectAs(var6);
      var10 = var10;
      Pointer var12 = Pointer.materializeRelative(var10.thread_local, var10.thread_local$rcj$elementOffset, var10.thread_local$rcj$byteOffset);
      return Mono_7d0.size_hint_frozen$7d03b7d937a08307(var5, var12);
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint$683931d8c61c6d6e(Pointer var0) {
      return size_hint$683931d8c61c6d6e$relative(var0, 0L, 0L);
   }
}
