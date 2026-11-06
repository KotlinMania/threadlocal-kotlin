package thread_local.mono;

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize;
import org.rustlang.runtime.Pointer;

public class Mono_10e {
   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint$10e2be5a525af971$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var0 = var0.projectStructField(
         "thread_local/cached/CachedIterMut_i32", "inner", 0L, 40L, "thread_local/PointerCodec_thread_local_IterMut_of_i32_40bytes_8373888953"
      );
      return Mono_683.size_hint$683931d8c61c6d6e(var0);
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint$10e2be5a525af971(Pointer var0) {
      return size_hint$10e2be5a525af971$relative(var0, 0L, 0L);
   }
}
